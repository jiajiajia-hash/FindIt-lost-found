#!/usr/bin/env bash
# Creates disposable test users/items against a running demo backend. Run only against a non-production database.
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
BASE="${FINDIT_API_URL:-http://127.0.0.1:8080}"
API="$BASE/api"
TMP=".tmp/api-smoke"
PASS=0
FAIL=0
mkdir -p "$TMP"

pass() { PASS=$((PASS+1)); printf 'PASS  %s\n' "$1"; }
fail() { FAIL=$((FAIL+1)); printf 'FAIL  %s\n' "$1"; }
check() { if [ "$2" = "$3" ]; then pass "$1"; else fail "$1 (expected=$3 actual=$2)"; fi; }
status() { curl -s -o /dev/null -w '%{http_code}' "$@"; }

STAMP=$(date +%s)
USER1="smoke_lost_$STAMP"
USER2="smoke_found_$STAMP"
USER1_EMAIL="$USER1@findit.edu.cn"
USER2_EMAIL="$USER2@findit.edu.cn"
PASSWORD="Smoke123456"

for NAME in "$USER1" "$USER2"; do
  EMAIL="$NAME@findit.edu.cn"
  curl -s -X POST "$API/auth/register" -H 'Content-Type: application/json' \
    -d "{\"username\":\"$NAME\",\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\",\"confirmPassword\":\"$PASSWORD\",\"nickname\":\"$NAME\"}" > "$TMP/register-$NAME.json"
done
[ "$(jq -r '.code' "$TMP/register-$USER1.json")" = "200" ] && pass "新用户注册" || fail "新用户注册: $(cat "$TMP/register-$USER1.json")"

login() {
  curl -s -X POST "$API/auth/login" -H 'Content-Type: application/json' \
    -d "{\"identifier\":\"$1\",\"password\":\"$2\"}" | jq -r '.data.token // empty'
}

USER_TOKEN=$(login "$USER1_EMAIL" "$PASSWORD")
OWNER_TOKEN=$(login "$USER2_EMAIL" "$PASSWORD")
OTHER_TOKEN=$(login "suqing@findit.edu.cn" "123456")
ADMIN_TOKEN=$(login "admin@findit.edu.cn" "123456")

[ -n "$USER_TOKEN" ] && pass "失物方登录" || fail "失物方登录"
[ -n "$OWNER_TOKEN" ] && pass "招领方登录" || fail "招领方登录"
[ -n "$ADMIN_TOKEN" ] && pass "管理员登录" || fail "管理员登录"

AUTH_USER="Authorization: Bearer $USER_TOKEN"
AUTH_OWNER="Authorization: Bearer $OWNER_TOKEN"
AUTH_OTHER="Authorization: Bearer $OTHER_TOKEN"
AUTH_ADMIN="Authorization: Bearer $ADMIN_TOKEN"

# Upload test file with a relative ASCII path to avoid Windows argv encoding issues.
printf 'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=' | base64 -d > "$TMP/test-upload.png"
UPLOAD_JSON=$(curl -s -X POST "$API/upload" -H "$AUTH_USER" -F "file=@$TMP/test-upload.png;type=image/png")
IMAGE_ID=$(echo "$UPLOAD_JSON" | jq -r '.data.id // empty')
IMAGE_URL=$(echo "$UPLOAD_JSON" | jq -r '.data.url // empty')
[ -n "$IMAGE_ID" ] && pass "图片上传成功 (id=$IMAGE_ID)" || fail "图片上传成功: $UPLOAD_JSON"
[ -n "$IMAGE_URL" ] && check "上传图片可访问" "$(status "$BASE$IMAGE_URL")" "200" || fail "上传图片可访问"

cat > "$TMP/lost.json" <<EOF
{
  "name": "测试黑色自动伞",
  "categoryId": 6,
  "color": "黑色",
  "lostTime": "2026-11-19T09:00:00",
  "lostLocation": "测试图书馆一楼门口",
  "description": "接口测试用失物记录",
  "features": "测试用木质伞柄",
  "contact": "test-contact",
  "imageIds": [$IMAGE_ID]
}
EOF
LOST_JSON=$(curl -s -X POST "$API/lost" -H "$AUTH_USER" -H 'Content-Type: application/json; charset=utf-8' --data-binary "@$TMP/lost.json")
LOST_ID=$(echo "$LOST_JSON" | jq -r '.data.id // empty')
[ -n "$LOST_ID" ] && pass "发布失物成功 (id=$LOST_ID)" || fail "发布失物成功: $LOST_JSON"

cat > "$TMP/found.json" <<'EOF'
{
  "name": "测试黑色折叠雨伞",
  "categoryId": 6,
  "color": "黑色",
  "foundTime": "2026-11-19T10:00:00",
  "foundLocation": "测试图书馆一楼门口",
  "publicDescription": "接口测试用招领记录",
  "publicFeatures": "黑色自动伞，木质伞柄",
  "privateFeatures": "仅失主知道的测试私密特征-蓝色伞扣",
  "contact": "test-owner-contact"
}
EOF
FOUND_JSON=$(curl -s -X POST "$API/found" -H "$AUTH_OWNER" -H 'Content-Type: application/json; charset=utf-8' --data-binary "@$TMP/found.json")
FOUND_ID=$(echo "$FOUND_JSON" | jq -r '.data.id // empty')
[ -n "$FOUND_ID" ] && pass "发布招领成功 (id=$FOUND_ID)" || fail "发布招领成功: $FOUND_JSON"

if [ -n "$FOUND_ID" ]; then
  PUBLIC_FOUND=$(curl -s "$API/found/$FOUND_ID")
  OTHER_FOUND=$(curl -s "$API/found/$FOUND_ID" -H "$AUTH_OTHER")
  OWNER_FOUND=$(curl -s "$API/found/$FOUND_ID" -H "$AUTH_OWNER")
  check "公开详情不泄露私密特征" "$(echo "$PUBLIC_FOUND" | jq '(.data | has("privateFeatures"))')" "false"
  check "其他登录用户也看不到私密特征" "$(echo "$OTHER_FOUND" | jq '(.data | has("privateFeatures"))')" "false"
  check "发布者本人可以看到私密特征" "$(echo "$OWNER_FOUND" | jq -r '.data.privateFeatures')" "仅失主知道的测试私密特征-蓝色伞扣"
  check "公开详情不泄露联系方式" "$(echo "$PUBLIC_FOUND" | jq '(.data | has("contact"))')" "false"
  check "上传图片已绑定到详情" "$(curl -s "$API/lost/$LOST_ID" -H "$AUTH_USER" | jq '.data.images | length')" "1"
fi

if [ -n "$LOST_ID" ]; then
  MATCHES=$(curl -s "$API/matches/item/LOST/$LOST_ID" -H "$AUTH_USER")
  MATCH_TOTAL=$(echo "$MATCHES" | jq '.data | length')
  [ "$MATCH_TOTAL" -ge 1 ] && pass "失物自动生成匹配线索" || fail "失物自动生成匹配线索"
  check "匹配响应不泄露私密特征" "$(echo "$MATCHES" | jq '(.data | tostring | contains("蓝色伞扣"))')" "false"
  check "非发布者不能查看匹配线索" "$(status "$API/matches/item/LOST/$LOST_ID" -H "$AUTH_OTHER")" "403"
  check "其他用户不能编辑他人物品" "$(status -X PUT "$API/lost/$LOST_ID" -H "$AUTH_OWNER" -H 'Content-Type: application/json' -d '{"name":"Forbidden","categoryId":6,"color":"Black","lostTime":"2026-11-19T09:00:00","lostLocation":"x","contact":"x"}')" "403"
fi

if [ -n "$FOUND_ID" ]; then
  FAV=$(curl -s -X POST "$API/favorites" -H "$AUTH_USER" -H 'Content-Type: application/json' -d "{\"itemType\":\"FOUND\",\"itemId\":$FOUND_ID}")
  FAV_ID=$(echo "$FAV" | jq -r '.data.id // empty')
  [ -n "$FAV_ID" ] && pass "收藏成功" || fail "收藏成功"
  FAV_DUP=$(curl -s -X POST "$API/favorites" -H "$AUTH_USER" -H 'Content-Type: application/json' -d "{\"itemType\":\"FOUND\",\"itemId\":$FOUND_ID}")
  check "重复收藏是幂等的" "$(echo "$FAV_DUP" | jq -r '.data.id')" "$FAV_ID"
  check "收藏列表可查询" "$(curl -s "$API/favorites" -H "$AUTH_USER" | jq '.data.records | length')" "1"
  check "取消收藏成功" "$(status -X DELETE "$API/favorites/$FAV_ID" -H "$AUTH_USER")" "200"
fi

CLAIM_ID=""
if [ -n "$FOUND_ID" ] && [ -n "$LOST_ID" ]; then
  cat > "$TMP/claim.json" <<EOF
{
  "foundItemId": $FOUND_ID,
  "lostItemId": $LOST_ID,
  "statement": "接口测试：这把伞是我丢失的",
  "proof": "伞柄上缠绕透明胶带"
}
EOF
  CLAIM_JSON=$(curl -s -X POST "$API/claims" -H "$AUTH_USER" -H 'Content-Type: application/json; charset=utf-8' --data-binary "@$TMP/claim.json")
  CLAIM_ID=$(echo "$CLAIM_JSON" | jq -r '.data.id // empty')
  [ -n "$CLAIM_ID" ] && pass "提交认领申请 (id=$CLAIM_ID)" || fail "提交认领申请: $CLAIM_JSON"
  check "重复认领被拒绝" "$(status -X POST "$API/claims" -H "$AUTH_USER" -H 'Content-Type: application/json; charset=utf-8' --data-binary "@$TMP/claim.json")" "409"
  check "发布者收到认领通知" "$(curl -s "$API/notifications?page=1&size=30" -H "$AUTH_OWNER" | jq '[.data.records[] | select(.type=="CLAIM")] | length > 0')" "true"

  REVIEW_JSON=$(curl -s -X PUT "$API/claims/$CLAIM_ID/review" -H "$AUTH_OWNER" -H 'Content-Type: application/json' --data-binary '{"action":"APPROVE","note":"API test approved"}')
  check "发布者审核通过认领" "$(echo "$REVIEW_JSON" | jq -r '.data.status')" "APPROVED"
  check "审核通过后物品进入等待交接" "$(curl -s "$API/found/$FOUND_ID" | jq -r '.data.status')" "PENDING_HANDOVER"
  check "非所有者不能确认完成" "$(status -X PUT "$API/claims/$CLAIM_ID/complete" -H "$AUTH_USER")" "403"

  COMPLETE_JSON=$(curl -s -X PUT "$API/claims/$CLAIM_ID/complete" -H "$AUTH_OWNER")
  check "完成线下交接" "$(echo "$COMPLETE_JSON" | jq -r '.data.status')" "COMPLETED"
  check "招领状态更新为已归还" "$(curl -s "$API/found/$FOUND_ID" | jq -r '.data.status')" "RETURNED"
  check "关联失物状态更新为已找回" "$(curl -s "$API/lost/$LOST_ID" | jq -r '.data.status')" "FOUND"
  check "认领人收到结果通知" "$(curl -s "$API/notifications?page=1&size=30" -H "$AUTH_USER" | jq '[.data.records[] | select(.type=="CLAIM" or .type=="ITEM")] | length > 0')" "true"
fi

NOTIF_ID=$(curl -s "$API/notifications?page=1&size=10" -H "$AUTH_USER" | jq -r '.data.records[0].id // empty')
if [ -n "$NOTIF_ID" ]; then
  check "标记单条消息已读" "$(status -X PUT "$API/notifications/$NOTIF_ID/read" -H "$AUTH_USER")" "200"
fi
check "全部标记已读" "$(status -X PUT "$API/notifications/read-all" -H "$AUTH_USER")" "200"

REPORT_JSON=""
REPORT_ID=""
if [ -n "$FOUND_ID" ]; then
  cat > "$TMP/report.json" <<EOF
{
  "itemType": "FOUND",
  "itemId": $FOUND_ID,
  "reason": "接口测试举报",
  "description": "验证举报处理流程"
}
EOF
  REPORT_JSON=$(curl -s -X POST "$API/reports" -H "$AUTH_USER" -H 'Content-Type: application/json; charset=utf-8' --data-binary "@$TMP/report.json")
  REPORT_ID=$(echo "$REPORT_JSON" | jq -r '.data.id // empty')
  [ -n "$REPORT_ID" ] && pass "提交举报" || fail "提交举报: $REPORT_JSON"
fi

check "普通用户不能访问管理员接口" "$(status "$API/admin/dashboard" -H "$AUTH_USER")" "403"
check "管理员可访问统计接口" "$(status "$API/admin/dashboard" -H "$AUTH_ADMIN")" "200"
if [ -n "$REPORT_ID" ]; then
  check "管理员可处理举报" "$(status -X PUT "$API/admin/reports/$REPORT_ID/handle" -H "$AUTH_ADMIN" -H 'Content-Type: application/json' -d '{"status":"HANDLED","handleNote":"API test verified"}')" "200"
fi

check "失物搜索可命中" "$(curl -s "$API/lost?keyword=%E6%B5%8B%E8%AF%95%E9%BB%91%E8%89%B2&page=1&size=10" | jq '.data.total >= 1')" "true"
check "招领分类筛选可用" "$(curl -s "$API/found?categoryId=6&page=1&size=10" | jq '.data.total >= 1')" "true"
check "分页结构正确" "$(curl -s "$API/lost?page=1&size=5" | jq '(.data.records | length) <= 5')" "true"

echo "-------------------------------------------"
echo "PASS=$PASS FAIL=$FAIL"
if [ "$FAIL" -gt 0 ]; then exit 1; fi
