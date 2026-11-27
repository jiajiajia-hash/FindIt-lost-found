# FindIt 数据库设计说明

## 1. 基本信息

- 数据库：MySQL 8.0
- 库名：`findit_db`
- 字符集：`utf8mb4` / `utf8mb4_unicode_ci`
- 引擎：InnoDB
- 主键：统一 `BIGINT AUTO_INCREMENT`
- 时间字段：`created_at`、`updated_at`，统一 `DATETIME`
- 时区：应用连接设置 `Asia/Shanghai`
- 逻辑删除：用户、分类、失物、招领、公告使用 `deleted TINYINT`
- 图片仅保存访问路径，不保存二进制

初始化文件：

| 文件 | 用途 |
| --- | --- |
| `backend/src/main/resources/sql/01-schema.sql` | 建库、建表、索引、外键 |
| `backend/src/main/resources/sql/02-categories.sql` | 9 个默认分类 |
| `backend/src/main/resources/sql/03-demo-data.sql` | 用户、物品、认领、收藏、通知、举报、公告演示数据 |

> `01-schema.sql` 会先删除同名表，仅供本地初始化和演示重置使用。

## 2. 实体关系

```mermaid
erDiagram
    SYS_USER ||--o{ LOST_ITEM : publishes
    SYS_USER ||--o{ FOUND_ITEM : publishes
    SYS_USER ||--o{ CLAIM_RECORD : submits
    SYS_USER ||--o{ FAVORITE : owns
    SYS_USER ||--o{ NOTIFICATION : receives
    SYS_USER ||--o{ REPORT_RECORD : reports
    SYS_USER ||--o{ OPERATION_LOG : performs
    SYS_USER ||--o{ ANNOUNCEMENT : authors

    ITEM_CATEGORY ||--o{ LOST_ITEM : classifies
    ITEM_CATEGORY ||--o{ FOUND_ITEM : classifies

    LOST_ITEM ||--o{ MATCH_RECORD : matched
    FOUND_ITEM ||--o{ MATCH_RECORD : matched
    LOST_ITEM ||--o{ CLAIM_RECORD : evidence
    FOUND_ITEM ||--o{ CLAIM_RECORD : claimed

    ITEM_IMAGE }o--|| SYS_USER : uploaded_by
    ITEM_IMAGE }o--o| LOST_ITEM : binds_to
    ITEM_IMAGE }o--o| FOUND_ITEM : binds_to

    CLAIM_RECORD }o--|| SYS_USER : claimant
    CLAIM_RECORD }o--|| SYS_USER : owner
    REPORT_RECORD }o--o| SYS_USER : handled_by
```

`item_image` 使用 `item_type + item_id` 多态关联，不设置指向两类物品表的外键；图片必须先由上传者上传，再绑定到物品。

## 3. 表结构

### 3.1 sys_user 用户表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK, AUTO_INCREMENT |
| username | VARCHAR(50) | NOT NULL, 唯一索引 |
| email | VARCHAR(120) | NOT NULL, 唯一索引 |
| password_hash | VARCHAR(100) | NOT NULL, BCrypt |
| nickname | VARCHAR(50) | NOT NULL |
| avatar | VARCHAR(255) | 头像访问路径 |
| contact | VARCHAR(100) | 公开联系方式 |
| role | VARCHAR(20) | `USER` / `ADMIN` |
| status | TINYINT | 1 启用 / 0 禁用 |
| last_login_at | DATETIME | 最近登录 |
| created_at / updated_at | DATETIME | 时间戳 |
| deleted | TINYINT | 逻辑删除 |

索引：`uk_user_username(username)`、`uk_user_email(email)`、`idx_user_status(status)`、`idx_user_created(created_at)`。

### 3.2 item_category 物品分类表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| name | VARCHAR(50) | NOT NULL, 唯一 |
| icon | VARCHAR(50) | Lucide 图标标识 |
| color | VARCHAR(20) | 主题色 `#RRGGBB` |
| sort_order | INT | 排序 |
| status | TINYINT | 1 启用 / 0 停用 |
| created_at / updated_at | DATETIME | |
| deleted | TINYINT | 逻辑删除 |

索引：`uk_category_name(name)`、`idx_category_status_sort(status, sort_order)`。

### 3.3 lost_item 失物信息表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| user_id | BIGINT | FK → sys_user.id |
| category_id | BIGINT | FK → item_category.id |
| name | VARCHAR(100) | 物品名称 |
| color | VARCHAR(30) | 颜色 |
| lost_time | DATETIME | 丢失时间 |
| lost_location | VARCHAR(150) | 丢失地点 |
| description | TEXT | 详细描述 |
| features | TEXT | 公开特征 |
| contact | VARCHAR(100) | 联系方式 |
| status | VARCHAR(20) | `ACTIVE` / `FOUND` / `CLOSED` |
| created_at / updated_at | DATETIME | |
| deleted | TINYINT | 逻辑删除 |

索引：`idx_lost_user`、`idx_lost_category`、`idx_lost_status`、`idx_lost_time`、`idx_lost_created`。

### 3.4 found_item 招领信息表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| user_id | BIGINT | FK → sys_user.id（拾获者） |
| category_id | BIGINT | FK → item_category.id |
| name | VARCHAR(100) | 物品名称 |
| color | VARCHAR(30) | 颜色 |
| found_time | DATETIME | 拾获时间 |
| found_location | VARCHAR(150) | 拾获地点 |
| public_description | TEXT | 公开描述 |
| public_features | TEXT | 公开特征，参与匹配 |
| private_features | TEXT | NOT NULL，私密验证特征 |
| contact | VARCHAR(100) | 联系方式 |
| status | VARCHAR(20) | `ACTIVE` / `PENDING_HANDOVER` / `RETURNED` / `CLOSED` |
| created_at / updated_at | DATETIME | |
| deleted | TINYINT | 逻辑删除 |

索引：`idx_found_user`、`idx_found_category`、`idx_found_status`、`idx_found_time`、`idx_found_created`。

**隐私设计**：`private_features` 只在招领发布者/管理员调用详情时装配到响应；普通列表、公开详情、匹配 VO 和认领申请人响应均不包含该字段。

### 3.5 item_image 物品图片表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| item_type | VARCHAR(10) | `LOST` / `FOUND`；为空表示尚未绑定 |
| item_id | BIGINT | 绑定物品 ID |
| uploader_id | BIGINT | FK → sys_user.id |
| url | VARCHAR(255) | `/uploads/yyyy/MM/uuid.ext` |
| original_name | VARCHAR(200) | 清理后的原始文件名 |
| size | BIGINT | 字节数 |
| content_type | VARCHAR(100) | 白名单 MIME |
| sort_order | INT | 首图排序 |
| created_at / updated_at | DATETIME | |

索引：`idx_image_item(item_type, item_id)`、`idx_image_uploader(uploader_id)`。

### 3.6 match_record 智能匹配记录表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| lost_item_id | BIGINT | FK → lost_item.id, ON DELETE CASCADE |
| found_item_id | BIGINT | FK → found_item.id, ON DELETE CASCADE |
| name_score | DECIMAL(5,2) | N 名称与分类分 |
| location_score | DECIMAL(5,2) | L 地点分 |
| time_score | DECIMAL(5,2) | T 时间分 |
| color_score | DECIMAL(5,2) | C 颜色分 |
| feature_score | DECIMAL(5,2) | D 公开特征分 |
| total_score | DECIMAL(5,2) | 加权总分，按此排序 |
| level | VARCHAR(20) | `HIGH` / `MEDIUM` / `POSSIBLE` |
| reasons | TEXT | JSON 数组形式的可解释理由 |
| created_at / updated_at | DATETIME | |

索引/约束：**`uk_match_pair(lost_item_id, found_item_id)` 组合唯一，防止重复匹配**；`idx_match_score(total_score)`，`idx_match_created`。

### 3.7 claim_record 认领申请表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| found_item_id | BIGINT | FK → found_item.id |
| lost_item_id | BIGINT | 可选，FK → lost_item.id, ON DELETE SET NULL |
| claimant_id | BIGINT | FK → sys_user.id |
| owner_id | BIGINT | FK → sys_user.id（招领发布者） |
| statement | TEXT | 认领说明 |
| proof | TEXT | 所有权证明 |
| status | VARCHAR(20) | `PENDING/APPROVED/REJECTED/CANCELLED/COMPLETED` |
| review_note | VARCHAR(500) | 审核备注 |
| reviewed_at | DATETIME | 审核时间 |
| completed_at | DATETIME | 交接完成时间 |
| created_at / updated_at | DATETIME | |

索引：唯一 `uk_claim_found_claimant(found_item_id, claimant_id)` 防止同一用户重复认领同一招领；`idx_claim_found`、`idx_claim_claimant`、`idx_claim_owner`、`idx_claim_status`、`idx_claim_created`。

### 3.8 favorite 收藏表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| user_id | BIGINT | FK → sys_user.id |
| item_type | VARCHAR(10) | `LOST` / `FOUND` |
| item_id | BIGINT | 多态物品 ID |
| created_at / updated_at | DATETIME | |

索引：**`uk_favorite_user_item(user_id, item_type, item_id)` 防止重复收藏**；`idx_favorite_item`。

### 3.9 notification 站内通知表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| user_id | BIGINT | FK → sys_user.id |
| type | VARCHAR(30) | `MATCH/CLAIM/ITEM/ANNOUNCEMENT/REPORT` |
| title | VARCHAR(120) | 标题 |
| content | VARCHAR(1000) | 内容 |
| link | VARCHAR(255) | 站内跳转路径 |
| is_read | TINYINT | 0 未读 / 1 已读 |
| created_at / updated_at | DATETIME | |

索引：`idx_notification_user_read(user_id, is_read)`、`idx_notification_created`。

### 3.10 report_record 举报表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| reporter_id | BIGINT | FK → sys_user.id |
| item_type | VARCHAR(10) | `LOST` / `FOUND` |
| item_id | BIGINT | 被举报物品 |
| reason | VARCHAR(100) | 举报原因 |
| description | TEXT | 补充说明 |
| status | VARCHAR(20) | `PENDING/HANDLED/REJECTED` |
| handle_note | VARCHAR(500) | 处理说明 |
| handled_by | BIGINT | FK → sys_user.id |
| handled_at | DATETIME | 处理时间 |
| created_at / updated_at | DATETIME | |

索引：`idx_report_status`、`idx_report_item(item_type, item_id)`、`idx_report_reporter`。

### 3.11 announcement 公告表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| title | VARCHAR(120) | 标题 |
| content | TEXT | 正文 |
| status | VARCHAR(20) | `PUBLISHED/OFFLINE` |
| author_id | BIGINT | FK → sys_user.id |
| created_at / updated_at | DATETIME | |
| deleted | TINYINT | 逻辑删除 |

索引：`idx_announcement_status_created(status, created_at)`。

### 3.12 operation_log 操作日志表

| 字段 | 类型 | 约束/说明 |
| --- | --- | --- |
| id | BIGINT | PK |
| admin_id | BIGINT | FK → sys_user.id |
| action | VARCHAR(60) | 操作动作，如 `USER_STATUS` |
| target_type | VARCHAR(30) | 目标类型 |
| target_id | BIGINT | 目标 ID |
| detail | VARCHAR(1000) | 操作详情 |
| ip | VARCHAR(64) | 客户端 IP / X-Forwarded-For |
| created_at / updated_at | DATETIME | |

索引：`idx_log_admin`、`idx_log_target(target_type, target_id)`、`idx_log_created`。

## 4. 状态机

### 失物状态

```text
ACTIVE（寻找中） → FOUND（已找回）
ACTIVE → CLOSED（已关闭）
```

完成交接时，如果认领关联该失物，则由 `ACTIVE` 更新为 `FOUND`。

### 招领状态

```text
ACTIVE（待认领）
  → PENDING_HANDOVER（审核通过，等待线下交接）
  → RETURNED（交接完成/已归还）

ACTIVE → CLOSED（关闭）
```

审核通过不会直接变为 `RETURNED`，避免把“审核通过”误当作“物品已归还”。

### 认领状态

```text
PENDING ──审核通过──> APPROVED ──线下核验完成──> COMPLETED
   │                         
   ├──拒绝──> REJECTED
   └──申请人取消──> CANCELLED
```

规则：只有招领发布者可以审核与确认完成；管理员可在受限状态处理争议；其他待审核申请在一条通过后自动拒绝。

## 5. 事务、并发与完整性

- 创建/编辑物品、绑定图片、重算匹配在事务中进行。
- 认领审核/完成交接在事务中进行，使用 `SELECT ... FOR UPDATE` 锁定招领记录，防止两个申请同时通过。
- 唯一索引作为最后防线：匹配对、收藏、认领（物品+申请人）、用户名、邮箱。
- 删除招领/失物前检查进行中的认领；管理员删除同样拦截，避免悬空流程。
- 逻辑删除物品不会物理删除历史认领；使用外键保留引用完整性。
- 图片记录删除时同时删除受管上传目录中的文件；`/demo` 静态资源不会被物理删除。
- 演示截图/种子图片存放于 `backend/src/main/resources/static/demo/`，数据库只保存 `/demo/...` 路径。

## 6. 演示数据

执行 `03-demo-data.sql` 后：

- 8 个用户（1 个管理员，7 个普通用户）
- 9 个分类
- 8 条失物、9 条招领（其中 1 件已完成归还）
- 5 条认领记录（3 待审核、1 拒绝、1 完成）
- 5 条收藏、7 条通知、2 条举报、3 条公告
- 演示图片 11 条记录，指向本地 SVG
- 智能匹配记录不在 SQL 中伪造：服务启动时由真实算法在 `match_record` 为空时计算写入（演示数据实测生成 7 条）

演示密码统一为 `123456`，仅限课程环境，使用前请修改管理员密码。

## 7. 迁移与维护建议

- 生产环境需要使用版本化迁移工具（Flyway/Liquibase）替代直接执行 schema。
- 建议增加管理员创建/重置密码的审计流程，并移除演示账号。
- 上传目录应设置持久卷和定期清理策略；头像/未绑定图片可增加清理任务。
- 大流量场景可增加匹配异步队列、全文索引或搜索引擎，以及通知分页查询缓存。
