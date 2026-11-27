# FindIt API 接口文档

## 1. 通用约定

- Base URL：`http://localhost:8080/api`
- 数据格式：`application/json; charset=utf-8`
- 认证方式：HTTP Header `Authorization: Bearer <JWT>`
- 时间格式：ISO-8601，例如 `2026-11-19T10:00:00`
- 成功响应统一为：

```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

- 分页数据 `data` 结构：

```json
{
  "records": [],
  "total": 8,
  "page": 1,
  "size": 12,
  "pages": 1
}
```

- 错误使用 HTTP 状态码与相同的 `code`：

| HTTP/code | 场景 |
| --- | --- |
| 400 | 参数缺失、JSON 格式错误、业务校验失败 |
| 401 | 未登录、登录失败、JWT 失效 |
| 403 | 角色或资源归属不允许、账号被禁用 |
| 404 | 资源不存在或已删除 |
| 409 | 重复数据、状态冲突、重复认领 |
| 500 | 未处理的服务端异常（不返回堆栈） |

- 权限标记：**公开** = 无需 JWT；**登录** = USER/ADMIN 均可；**管理员** = 必须 `ROLE_ADMIN`。
- 除特别说明外，公开接口在携带有效 JWT 时会额外补充登录用户相关的 `favorited`、`contact` 等信息。

## 2. 认证与用户

### 2.1 注册

`POST /auth/register` · 公开

请求：

```json
{
  "username": "student01",
  "email": "student01@findit.edu.cn",
  "password": "Passw0rd123",
  "confirmPassword": "Passw0rd123",
  "nickname": "小同学"
}
```

校验：用户名为 3–30 位字母/数字/下划线；邮箱合法；密码 8–32 位且包含字母和数字；两次密码一致。角色固定写入 USER。成功返回用户 VO（不含密码哈希）。

### 2.2 登录

`POST /auth/login` · 公开

```json
{
  "identifier": "student01@findit.edu.cn",
  "password": "Passw0rd123"
}
```

成功响应 `data`：

```json
{
  "token": "eyJhbGciOi...",
  "user": {
    "id": 2,
    "username": "xiaoman",
    "email": "xiaoman@findit.edu.cn",
    "nickname": "林小满",
    "avatar": null,
    "contact": "微信：linxm_0421",
    "role": "USER",
    "status": 1,
    "createdAt": "2026-09-20T10:00:00"
  }
}
```

失败：401（账号/密码错误）、403（账号被禁用）。

### 2.3 当前用户

`GET /auth/me` · 登录 → UserVO。

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/users/me` | 登录 | 获取当前用户资料 |
| PUT | `/users/me` | 登录 | 修改 `nickname`、`avatar`、`contact` |
| PUT | `/users/me/password` | 登录 | 请求字段 `oldPassword`、`newPassword`、`confirmPassword` |
| GET | `/users/me/stats` | 登录 | 返回 `lostCount`、`foundCount`、`favoriteCount`、`claimCount`、`receivedPendingCount`、`unreadCount` |

`avatar` 只允许来自本站 `/uploads/` 或 `/demo/` 的路径。修改密码需要旧密码并校验两次新密码一致。

## 3. 首页、分类与公告公开接口

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/home/stats` | 公开 | 返回用户、失物、招领、成功归还、匹配记录、待认领统计 |
| GET | `/home/latest` | 公开 | 返回 `latestLost` 与 `latestFound` 各最多 6 条 |
| GET | `/categories` | 公开 | 启用的物品分类，按排序值返回 |
| GET | `/announcements?limit=5` | 公开 | 已发布公告，limit 1–20 |

`HomeStatsVO`：

```json
{
  "totalUsers": 8,
  "totalLost": 8,
  "totalFound": 9,
  "returnedItems": 1,
  "activeMatches": 7,
  "pendingClaims": 3
}
```

## 4. 失物信息

### 4.1 列表

`GET /lost` · 公开（登录用户会返回收藏状态；不返回未登录联系方式）

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| keyword | string | 名称/描述/地点/特征模糊搜索 |
| categoryId | long | 分类 |
| color | string | 颜色精确筛选 |
| location | string | 地点模糊搜索 |
| status | string | `ACTIVE/FOUND/CLOSED` |
| sort | string | `latest`（默认）、`event_desc`、`event_asc`、`oldest` |
| startTime | ISO datetime | 事件时间下界 |
| endTime | ISO datetime | 事件时间上界 |
| page | int | 从 1 开始，默认 1 |
| size | int | 默认 12，最大 50 |

返回 `PageResult<ItemVO>`（字段见第 12 节）。

### 4.2 其他失物接口

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/lost/my?status&page&size` | 登录 | 当前用户的失物 |
| GET | `/lost/{id}` | 公开 | 详情；登录后返回联系方式，发布者返回可编辑标记 |
| POST | `/lost` | 登录 | 发布失物 |
| PUT | `/lost/{id}` | 登录（仅发布者） | 修改失物并自动重算匹配 |
| DELETE | `/lost/{id}` | 登录（仅发布者） | 逻辑删除；有进行中的关联认领时返回 409 |

发布/修改请求：

```json
{
  "name": "黑色自动折叠伞",
  "categoryId": 6,
  "color": "黑色",
  "lostTime": "2026-11-19T09:00:00",
  "lostLocation": "一食堂正门口",
  "description": "伞面纯黑，木质伞柄",
  "features": "伞柄缠有透明胶带",
  "contact": "微信：example",
  "imageIds": [12, 13]
}
```

`imageIds` 可选，最多 4 个；必须为本账号上传的图片。`lostTime` 不能晚于当前时间。

## 5. 招领信息

### 5.1 列表

`GET /found` · 公开，查询参数与 `/lost` 一致（地点字段对应拾获地点）。返回 `PageResult<ItemVO>`。

### 5.2 其他招领接口

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/found/my?status&page&size` | 登录 | 当前用户的招领 |
| GET | `/found/{id}` | 公开 | 公开详情；私密验证特征只返回给发布者/管理员 |
| POST | `/found` | 登录 | 发布招领 |
| PUT | `/found/{id}` | 登录（仅发布者） | 修改并重算 |
| DELETE | `/found/{id}` | 登录（仅发布者） | 逻辑删除；有进行中的认领时返回 409 |

请求字段：

```json
{
  "name": "白色校园卡",
  "categoryId": 1,
  "color": "白色",
  "foundTime": "2026-11-19T10:00:00",
  "foundLocation": "图书馆一楼借阅台",
  "publicDescription": "公开描述",
  "publicFeatures": "公开特征，用于匹配",
  "privateFeatures": "只有真正失主才知道的核验特征",
  "contact": "请通过站内认领联系",
  "imageIds": []
}
```

`privateFeatures` 必填且不会出现在公开列表/公开详情/匹配理由中。

## 6. 图片上传

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/upload` | 登录 | multipart/form-data，文件字段名 `file` |
| DELETE | `/upload/{id}` | 登录（上传者/管理员） | 删除图片记录与本地文件 |

允许 JPG、PNG、WEBP、GIF，最大 5MB。文件使用 UUID 命名，保存在 `findit.upload-dir` 下，DB 只存 URL。

上传成功：

```json
{
  "id": 12,
  "url": "/uploads/2026/11/9e6e6cd429fa4007b5104cad39c8bbd4.png"
}
```

## 7. 智能匹配

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/matches?page&size` | 登录 | 当前用户发布的失物/招领涉及的匹配，按总分降序 |
| GET | `/matches/config` | 登录 | 当前权重、阈值、公式 |
| GET | `/matches/item/{type}/{itemId}` | 登录（发布者/管理员） | 某条物品的匹配列表，最多 20 条 |
| GET | `/matches/{id}` | 登录（匹配参与方/管理员） | 匹配详情 |
| POST | `/matches/recalculate` | 登录 | 重算当前用户所有发布信息的匹配 |

`MatchVO` 主要字段：`totalScore`、`nameScore`、`locationScore`、`timeScore`、`colorScore`、`featureScore`、`level`、`levelLabel`、`reasons[]`、`lostItem`、`foundItem`、`involvesMyLost`、`involvesMyFound`。

- 等级：`HIGH`（85+）、`MEDIUM`（70–84）、`POSSIBLE`（50–69）；50 分以下不保存。
- 结果只包含公开信息，不包含招领私密特征。
- 匹配仅作辅助线索，不是所有权证明。

## 8. 认领申请

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/claims` | 登录 | 对有效招领提交认领申请 |
| GET | `/claims/my?status&page&size` | 登录 | 我发起的申请 |
| GET | `/claims/received?status&page&size` | 登录 | 我收到的申请（我是招领发布者） |
| GET | `/claims/{id}` | 申请人/发布者/管理员 | 申请详情 |
| PUT | `/claims/{id}/review` | 招领发布者 | 审核 |
| PUT | `/claims/{id}/cancel` | 申请人 | 取消待审核申请 |
| PUT | `/claims/{id}/complete` | 招领发布者 | 确认线下核验与交接完成 |

创建申请：

```json
{
  "foundItemId": 2,
  "lostItemId": 9,
  "statement": "这把伞是我在食堂遗失的。",
  "proof": "伞柄缠有透明胶带，内侧有我的姓名缩写。"
}
```

`lostItemId` 可选，若提供必须属于当前用户。同一用户对同一招领只能有一条申请（`foundItemId + claimantId` 唯一）。

审核：

```json
{
  "action": "APPROVE",
  "note": "已核对物品特征，约在图书馆服务台交接"
}
```

`action` 为 `APPROVE` 或 `REJECT`；拒绝时备注必填。审核通过后招领进入 `PENDING_HANDOVER`，其余待审核申请自动拒绝。只有发布者可调用 `/complete`；完成后招领为 `RETURNED`，关联失物为 `FOUND`。

认领状态：`PENDING`、`APPROVED`、`REJECTED`、`CANCELLED`、`COMPLETED`。

## 9. 收藏

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/favorites` | 登录 | 收藏；重复提交幂等返回原记录 |
| GET | `/favorites?page&size` | 登录 | 收藏分页 |
| DELETE | `/favorites/{id}` | 登录（本人） | 取消收藏 |

请求：`{ "itemType": "LOST", "itemId": 1 }`。唯一索引 `(user_id,item_type,item_id)` 防止重复。

## 10. 通知

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/notifications?page&size&unreadOnly` | 登录 | 通知分页 |
| GET | `/notifications/unread-count` | 登录 | `{ "count": 2 }` |
| PUT | `/notifications/{id}/read` | 登录（本人） | 单条已读 |
| PUT | `/notifications/read-all` | 登录 | 全部已读 |

通知类型：`MATCH`、`CLAIM`、`ITEM`、`ANNOUNCEMENT`、`REPORT`。通知持久化在 MySQL，`link` 为站内路由。

## 11. 举报与公告（前台）

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/reports` | 登录 | 举报物品 |
| GET | `/announcements?limit=5` | 公开 | 已发布公告 |

举报请求：

```json
{
  "itemType": "FOUND",
  "itemId": 8,
  "reason": "信息描述过于模糊",
  "description": "担心有人冒领"
}
```

同一用户对同一物品存在待处理举报时返回 409。提交后通知全部管理员。

## 12. 主要响应 VO

### ItemVO

| 字段 | 说明 |
| --- | --- |
| id / type | 物品 ID；`LOST`/`FOUND` |
| name | 名称 |
| categoryId/categoryName/categoryIcon/categoryColor | 分类 |
| color | 颜色 |
| eventTime | 丢失/拾获时间 |
| location | 地点 |
| description | 公开描述 |
| features | 公开特征 |
| privateFeatures | **仅发布者/管理员在详情中可能获得；否则字段完全省略** |
| contact | **仅登录用户在详情中获得；否则省略** |
| status | 当前状态 |
| createdAt | 发布时间 |
| publisher | `{id,nickname,avatar}` |
| images / coverImage | 图片数组与封面路径 |
| favorited / favoriteId | 当前登录用户是否收藏及收藏记录 ID |
| owner / editable | 当前登录用户是否为发布者 |

### ClaimVO

`id, foundItemId, lostItemId, statement, proof, status, reviewNote, reviewedAt, completedAt, createdAt, claimant, owner, foundItem, lostItem`。

`proof` 只在申请本人、招领发布者和管理员可访问的认领接口中返回。

### NotificationVO / AnnouncementVO / 分类 VO

- `NotificationVO`：`id,type,title,content,link,isRead,createdAt`
- `AnnouncementVO`：`id,title,content,status,authorName,createdAt,updatedAt`
- `CategoryVO`：`id,name,icon,color,sortOrder,status`

## 13. 管理后台接口

所有接口均要求 ADMIN，普通用户即使携带 JWT 也返回 403。

### 13.1 概览与日志

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/admin/dashboard` | 总数、近 7 天趋势、分类统计 |
| GET | `/admin/logs?page&size` | 后台操作日志 |

`dashboard.data` 结构：

```json
{
  "totals": {
    "userCount": 8,
    "lostCount": 8,
    "foundCount": 9,
    "returnedCount": 1,
    "pendingClaimCount": 3,
    "activeMatchCount": 7
  },
  "trend": [{ "date": "11-13", "lostCount": 1, "foundCount": 1 }],
  "categoryStats": [{ "name": "证件卡类", "lostCount": 2, "foundCount": 1 }]
}
```

### 13.2 用户管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/admin/users?keyword&status&page&size` | 搜索用户名/邮箱/昵称、筛选状态 |
| GET | `/admin/users/{id}` | 用户详情与发布计数 |
| PUT | `/admin/users/{id}/status` | 请求 `{ "status": 0 }` 或 `{ "status": 1 }` |

管理员账号状态受保护，不能通过该接口禁用。

### 13.3 失物/招领管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/admin/lost?keyword&categoryId&status&page&size` | 后台失物列表 |
| PUT | `/admin/lost/{id}/status` | `{"status":"ACTIVE"/"FOUND"/"CLOSED"}` |
| DELETE | `/admin/lost/{id}` | 删除失物（有进行中认领时 409） |
| GET | `/admin/found?keyword&categoryId&status&page&size` | 后台招领列表 |
| PUT | `/admin/found/{id}/status` | `ACTIVE/PENDING_HANDOVER/RETURNED/CLOSED` |
| DELETE | `/admin/found/{id}` | 删除招领（有进行中认领时 409） |

管理员修改状态会通知发布者，并记录操作日志。管理员通过公开详情接口可查看招领私密特征。

### 13.4 认领管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/admin/claims?status&page&size` | 认领申请列表 |
| GET | `/admin/claims/{id}` | 申请详情、证明、处理记录 |
| PUT | `/admin/claims/{id}/resolve` | 管理员处理争议 |

请求示例：

```json
{ "action": "CANCEL", "note": "管理员核实后取消" }
```

管理员动作限制：

- `REJECT`、`CANCEL`：仅待审核申请；
- `COMPLETE`：仅审核通过、待交接的申请；完成后同样更新物品和失物状态；
- 处理说明必填，操作会通知用户并写操作日志。

### 13.5 举报管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/admin/reports?status&page&size` | 举报列表 |
| PUT | `/admin/reports/{id}/handle` | 处理举报 |

请求：`{ "status": "HANDLED", "handleNote": "已核实并处理" }`，state 仅 `HANDLED` 或 `REJECTED`，处理说明必填。处理结果通知举报人。

### 13.6 分类管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/admin/categories` | 全部分类（含停用） |
| POST | `/admin/categories` | 新增 |
| PUT | `/admin/categories/{id}` | 编辑名称/图标/颜色/排序/状态 |

请求：

```json
{
  "name": "乐器",
  "icon": "Package",
  "color": "#7568E8",
  "sortOrder": 95,
  "status": 1
}
```

分类名称唯一；颜色必须为 `#RRGGBB`。停用分类不再出现在发布/筛选公共分类中。

### 13.7 公告管理

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/admin/announcements` | 全部公告 |
| POST | `/admin/announcements` | 新增 |
| PUT | `/admin/announcements/{id}` | 编辑标题/内容/状态 |
| PUT | `/admin/announcements/{id}/status?status=PUBLISHED` | 上架/下架 |
| DELETE | `/admin/announcements/{id}` | 逻辑删除 |

请求字段：`title`、`content`、`status`（`PUBLISHED`/`OFFLINE`）。首次发布或从下架重新上架时，向所有启用的普通用户发送站内通知。

## 14. 权限与隐私检查摘要

| 数据/操作 | 访客 | 普通用户 | 发布者/申请人 | 管理员 |
| --- | --- | --- | --- | --- |
| 公开列表/公开详情 | ✅ | ✅ | ✅ | ✅ |
| 联系方式详情 | ❌ | ✅ | ✅ | ✅ |
| 私密验证特征 | ❌ | ❌（非发布者） | 发布者 ✅ | ✅ |
| 编辑/删除物品 | ❌ | ❌ | ✅（本人） | 仅后台管理接口 |
| 匹配详情 | ❌ | 仅参与方 | ✅ | ✅ |
| 认领证明 | ❌ | 仅申请本人/发布者 | ✅ | ✅ |
| 管理员接口 | ❌ | ❌（403） | ❌ | ✅ |

## 15. 健康检查与调试建议

```bash
curl http://localhost:8080/api/home/stats
curl http://localhost:8080/api/lost?page=1&size=5
```

- JWT 过期时间默认 168 小时，可通过 `JWT_EXPIRATION_HOURS` 调整。
- 上传图片通过静态路径 `/uploads/**` 访问；演示插画通过 `/demo/**` 访问。
- 跨域来源由 `CORS_ALLOWED_ORIGINS` 控制。
- 若使用非 3306 的本地 MySQL，设置完整 `DB_URL` 即可。
