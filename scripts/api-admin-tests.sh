#!/usr/bin/env bash
# Creates disposable test users/items against a running demo backend. Run only against a non-production database.
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
BASE="${FINDIT_API_URL:-http://127.0.0.1:8080}"
API="$BASE/api"
TMP=".tmp/api-admin"
PASS=0
FAIL=0
mkdir -p "$TMP"

pass() { PASS=$((PASS+1)); printf 'PASS  %s\n' "$1"; }
fail() { FAIL=$((FAIL+1)); printf 'FAIL  %s\n' "$1"; }
check() { if [ "$2" = "$3" ]; then pass "$1"; else fail "$1 (expected=$3 actual=$2)"; fi; }
status() { curl -s -o /dev/null -w '%{http_code}' "$@"; }

login() {
  curl -s -X POST "$API/auth/login" -H 'Content-Type: application/json' \
    -d "{\"identifier\":\"$1\",\"password\":\"$2\"}"
}

ADMIN_TOKEN=$(login "admin@findit.edu.cn" "123456" | jq -r '.data.token')
XIAOMAN_TOKEN=$(login "xiaoman@findit.edu.cn" "123456" | jq -r '.data.token')
AUTH_ADMIN="Authorization: Bearer $ADMIN_TOKEN"
AUTH_XIAOMAN="Authorization: Bearer $XIAOMAN_TOKEN"

STAMP=$(date +%s)
NAME="admincheck_$STAMP"
EMAIL="$NAME@findit.edu.cn"
ORIGINAL_PASSWORD="Smoke123456"
NEW_PASSWORD="NewSmoke123456"

REG=$(curl -s -X POST "$API/auth/register" -H 'Content-Type: application/json' \
  -d "{\"username\":\"$NAME\",\"email\":\"$EMAIL\",\"password\":\"$ORIGINAL_PASSWORD\",\"confirmPassword\":\"$ORIGINAL_PASSWORD\",\"nickname\":\"后台测试用户\"}" 2>/dev/null || true)
# Nickname above includes Chinese; retry with ASCII if argv encoding failed.
if [ "$(echo "$REG" | jq -r '.code' 2>/dev/null)" != "200" ]; then
  REG=$(curl -s -X POST "$API/auth/register" -H 'Content-Type: application/json' \
    -d "{\"username\":\"$NAME\",\"email\":\"$EMAIL\",\"password\":\"$ORIGINAL_PASSWORD\",\"confirmPassword\":\"$ORIGINAL_PASSWORD\",\"nickname\":\"Admin Test\"}")
fi
USER_ID=$(echo "$REG" | jq -r '.data.id // empty')
USER_TOKEN=$(login "$EMAIL" "$ORIGINAL_PASSWORD" | jq -r '.data.token')
AUTH_USER="Authorization: Bearer $USER_TOKEN"
[ -n "$USER_TOKEN" ] && pass "后台测试用户注册并登录" || fail "后台测试用户注册并登录: $REG"

cat > "$TMP/profile.json" <<'EOF'
{
  "nickname": "测试昵称更新",
  "contact": "微信：smoke_test",
  "avatar": null
}
EOF
PROFILE=$(curl -s -X PUT "$API/users/me" -H "$AUTH_USER" -H 'Content-Type: application/json' --data-binary "@$TMP/profile.json")
check "修改个人资料" "$(echo "$PROFILE" | jq -r '.data.nickname')" "测试昵称更新"

cat > "$TMP/password.json" <<EOF
{
  "oldPassword": "$ORIGINAL_PASSWORD",
  "newPassword": "$NEW_PASSWORD",
  "confirmPassword": "$NEW_PASSWORD"
}
EOF
check "修改密码" "$(status -X PUT "$API/users/me/password" -H "$AUTH_USER" -H 'Content-Type: application/json' --data-binary "@$TMP/password.json")" "200"
check "旧密码不能再登录" "$(status -X POST "$API/auth/login" -H 'Content-Type: application/json' -d "{\"identifier\":\"$EMAIL\",\"password\":\"$ORIGINAL_PASSWORD\"}")" "401"
NEW_LOGIN=$(login "$EMAIL" "$NEW_PASSWORD")
check "新密码可登录" "$(echo "$NEW_LOGIN" | jq -r '.code')" "200"
USER_TOKEN=$(echo "$NEW_LOGIN" | jq -r '.data.token')
AUTH_USER="Authorization: Bearer $USER_TOKEN"

check "管理员禁用用户" "$(status -X PUT "$API/admin/users/$USER_ID/status" -H "$AUTH_ADMIN" -H 'Content-Type: application/json' -d '{"status":0}')" "200"
check "被禁用用户不能登录" "$(status -X POST "$API/auth/login" -H 'Content-Type: application/json' -d "{\"identifier\":\"$EMAIL\",\"password\":\"$NEW_PASSWORD\"}")" "403"
check "管理员重新启用用户" "$(status -X PUT "$API/admin/users/$USER_ID/status" -H "$AUTH_ADMIN" -H 'Content-Type: application/json' -d '{"status":1}')" "200"
check "用户恢复后可登录" "$(status -X POST "$API/auth/login" -H 'Content-Type: application/json' -d "{\"identifier\":\"$EMAIL\",\"password\":\"$NEW_PASSWORD\"}")" "200"

CATEGORY_JSON=$(curl -s -X POST "$API/admin/categories" -H "$AUTH_ADMIN" -H 'Content-Type: application/json' -d "{\"name\":\"Test Category $STAMP\",\"icon\":\"Package\",\"color\":\"#7568E8\",\"sortOrder\":999,\"status\":1}")
CATEGORY_ID=$(echo "$CATEGORY_JSON" | jq -r '.data.id // empty')
[ -n "$CATEGORY_ID" ] && pass "新增分类" || fail "新增分类: $CATEGORY_JSON"
check "公开分类列表包含新增分类" "$(curl -s "$API/categories" | jq --argjson id "$CATEGORY_ID" '[.data[] | select(.id == $id)] | length')" "1"
check "修改分类并停用" "$(curl -s -X PUT "$API/admin/categories/$CATEGORY_ID" -H "$AUTH_ADMIN" -H 'Content-Type: application/json' -d "{\"name\":\"Test Category $STAMP Updated\",\"icon\":\"Package\",\"color\":\"#6254D1\",\"sortOrder\":998,\"status\":0}" | jq -r '.data.status')" "0"
check "停用分类不再出现在公开列表" "$(curl -s "$API/categories" | jq --argjson id "$CATEGORY_ID" '[.data[] | select(.id == $id)] | length')" "0"

cat > "$TMP/announcement.json" <<'EOF'
{
  "title": "接口测试公告",
  "content": "这是一条用于验证公告管理与站内通知的测试公告。",
  "status": "OFFLINE"
}
EOF
ANN_JSON=$(curl -s -X POST "$API/admin/announcements" -H "$AUTH_ADMIN" -H 'Content-Type: application/json' --data-binary "@$TMP/announcement.json")
ANN_ID=$(echo "$ANN_JSON" | jq -r '.data.id // empty')
[ -n "$ANN_ID" ] && pass "新增下架状态公告" || fail "新增公告: $ANN_JSON"
check "下架公告不出现在公开列表" "$(curl -s "$API/announcements?limit=20" | jq --argjson id "$ANN_ID" '[.data[] | select(.id == $id)] | length')" "0"
check "管理员上架公告" "$(status -X PUT "$API/admin/announcements/$ANN_ID/status?status=PUBLISHED" -H "$AUTH_ADMIN")" "200"
check "上架公告出现在公开列表" "$(curl -s "$API/announcements?limit=20" | jq --argjson id "$ANN_ID" '[.data[] | select(.id == $id)] | length')" "1"
check "下架公告" "$(status -X PUT "$API/admin/announcements/$ANN_ID/status?status=OFFLINE" -H "$AUTH_ADMIN")" "200"
check "删除公告" "$(status -X DELETE "$API/admin/announcements/$ANN_ID" -H "$AUTH_ADMIN")" "200"

check "管理员修改失物状态" "$(status -X PUT "$API/admin/lost/7/status" -H "$AUTH_ADMIN" -H 'Content-Type: application/json' -d '{"status":"CLOSED"}')" "200"
check "失物状态读取正确" "$(curl -s "$API/lost/7" | jq -r '.data.status')" "CLOSED"
check "恢复失物状态" "$(status -X PUT "$API/admin/lost/7/status" -H "$AUTH_ADMIN" -H 'Content-Type: application/json' -d '{"status":"ACTIVE"}')" "200"

# User-initiated claim, then cancellation before review.
cat > "$TMP/claim-cancel.json" <<'EOF'
{
  "foundItemId": 2,
  "statement": "用于测试取消的认领申请",
  "proof": "测试取消流程的所有权证明"
}
EOF
CANCEL_CLAIM=$(curl -s -X POST "$API/claims" -H "$AUTH_XIAOMAN" -H 'Content-Type: application/json' --data-binary "@$TMP/claim-cancel.json")
CANCEL_CLAIM_ID=$(echo "$CANCEL_CLAIM" | jq -r '.data.id // empty')
[ -n "$CANCEL_CLAIM_ID" ] && pass "创建可取消的认领申请" || fail "创建可取消的认领申请: $CANCEL_CLAIM"
if [ -n "$CANCEL_CLAIM_ID" ]; then
  check "申请人取消认领" "$(curl -s -X PUT "$API/claims/$CANCEL_CLAIM_ID/cancel" -H "$AUTH_XIAOMAN" | jq -r '.data.status')" "CANCELLED"
fi

check "管理员取消待审核认领" "$(curl -s -X PUT "$API/admin/claims/1/resolve" -H "$AUTH_ADMIN" -H 'Content-Type: application/json' -d '{"action":"CANCEL","note":"API test admin cancellation"}' | jq -r '.data.status')" "CANCELLED"
check "管理员用户搜索" "$(curl -s "$API/admin/users?keyword=$NAME&page=1&size=10" -H "$AUTH_ADMIN" | jq '.data.total >= 1')" "true"
check "管理员举报列表" "$(curl -s "$API/admin/reports?page=1&size=10" -H "$AUTH_ADMIN" | jq '.code')" "200"
check "管理员操作日志已生成" "$(curl -s "$API/admin/logs?page=1&size=50" -H "$AUTH_ADMIN" | jq '.data.total >= 1')" "true"
check "普通用户不能管理分类" "$(status -X POST "$API/admin/categories" -H "$AUTH_USER" -H 'Content-Type: application/json' -d '{"name":"HackCategory","icon":"Package","color":"#000000","sortOrder":1,"status":1}')" "403"

check "用户触发匹配重算" "$(status -X POST "$API/matches/recalculate" -H "$AUTH_XIAOMAN")" "200"
check "匹配结果仍可查询" "$(curl -s "$API/matches?page=1&size=10" -H "$AUTH_XIAOMAN" | jq '.code')" "200"
check "管理员可以查看操作日志" "$(curl -s "$API/admin/logs?page=1&size=10" -H "$AUTH_ADMIN" | jq '.code')" "200"

echo "-------------------------------------------"
echo "PASS=$PASS FAIL=$FAIL"
if [ "$FAIL" -gt 0 ]; then exit 1; fi
