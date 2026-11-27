# FindIt · 校园智能失物招领平台

> 让每一份遗失，都有重逢的机会。

FindIt 是一个面向校园师生的前后端分离失物招领平台。它将失物信息、招领信息、可解释的多特征智能匹配、认领审核、线下交接、站内通知与管理后台串联成一条完整业务链路。

 

![FindIt 首页](docs/screenshots/01-home-desktop.png)

## 功能概览

| 模块 | 已实现能力 |
| --- | --- |
| 用户认证 | 注册、登录、JWT 身份认证、刷新后保持登录、禁用账号拦截、路由权限守卫 |
| 物品广场 | 失物/招领分页、关键词搜索、分类、颜色、地点、日期筛选、多种时间排序 |
| 物品管理 | 发布、详情、编辑、删除自己的信息、图片真实上传与展示、状态展示 |
| 智能匹配 | 五维加权评分、可解释理由、等级阈值、匹配记录持久化、编辑后重算、手动重算 |
| 认领流程 | 提交申请、关联自己的失物、发布者审核、取消申请、线下核验、确认交接、状态自动更新 |
| 收藏与通知 | 收藏/取消收藏、重复收藏幂等、站内通知、未读数、单条/全部已读、通知跳转 |
| 个人中心 | 头像/昵称/联系方式、修改密码、我的失物、招领、申请、收到的申请、收藏 |
| 举报与公告 | 用户举报、管理员处理、公告发布/下架、公告站内通知 |
| 管理后台 | 数据概览、ECharts 趋势与分类统计、用户/失物/招领/认领/举报/分类/公告管理 |
| 安全与隐私 | BCrypt、角色鉴权、越权校验、私密验证特征隔离、上传类型/大小校验、事务与并发锁 |

## 页面预览

| 智能匹配 | 管理后台 |
| --- | --- |
| ![智能匹配](docs/screenshots/05-matching.png) | ![管理后台](docs/screenshots/09-admin-dashboard.png) |

更多桌面与移动端截图见 [`docs/screenshots/`](docs/screenshots/)。

## 技术栈

**前端**：Vue 3（Composition API）、Vite、Vue Router、Pinia、Element Plus、Tailwind CSS、Axios、ECharts、Lucide、Day.js。

**后端**：Java 17、Spring Boot 3.3.5、Spring Security、JWT（JJWT）、MyBatis-Plus 3.5.7、Maven、MySQL 8.0。

**测试与工具**：JUnit 5、Spring Security BCrypt、Playwright Core（驱动本机 Edge）、Git Bash / PowerShell、Vite 构建。

## 目录结构

```text
期末项目/
├── backend/
│   ├── src/main/java/com/findit/
│   │   ├── common/          # 统一响应、分页、异常与业务常量
│   │   ├── config/          # 安全、MyBatis-Plus、JWT、匹配配置、管理员初始化
│   │   ├── controller/      # 前台、认证、后台 REST API
│   │   ├── dto/             # 请求对象与参数校验
│   │   ├── entity/          # 12 张表实体
│   │   ├── mapper/          # MyBatis-Plus Mapper
│   │   ├── security/        # JWT 过滤器、登录用户、安全工具
│   │   ├── service/         # 业务服务与 matching 算法
│   │   └── vo/              # 脱敏后的响应对象
│   ├── src/main/resources/
│   │   ├── sql/             # 建表、分类、演示数据
│   │   ├── static/demo/     # 本地演示插画
│   │   └── application.yml
│   ├── src/test/            # 算法与演示密码单元测试
│   ├── mvnw / mvnw.cmd      # Maven Wrapper
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── api/             # Axios 接口封装
│   │   ├── components/      # 设计系统组件与卡片、上传、图表等
│   │   ├── layouts/         # 前台与后台布局
│   │   ├── router/          # 懒加载路由与权限守卫
│   │   ├── stores/          # Pinia 用户与通知状态
│   │   ├── styles/          # 统一设计系统
│   │   ├── utils/           # 请求、存储、格式化
│   │   └── views/           # 首页、认证、广场、匹配、个人中心、后台
│   ├── tests/               # Playwright UI 冒烟与业务流测试
│   ├── package.json
│   └── vite.config.js
├── scripts/                 # API 冒烟/后台管理联调脚本
├── docs/                    # 需求、数据库、API
├── .env.example
└── README.md
```

## 环境要求

- JDK **17 或以上**（项目目标为 Java 17）
- Maven 3.9+（也可使用仓库内 Maven Wrapper）
- Node.js 18+ 与 npm
- MySQL 8.0+
- 现代浏览器（推荐 Chrome/Edge）

本项目实测环境：JDK 17.0.21、Maven 3.9.9、Node.js 24.20.0、npm 11.19.0、MySQL 8.0.45、Microsoft Edge。

> 本机默认 `java` 曾是 JDK 11，低于 Spring Boot 3 的要求。请先确认 `java -version` 与 `JAVA_HOME` 指向 JDK 17+。

## 快速启动

### 1. 初始化 MySQL

> `01-schema.sql` 会删除 `findit_db` 中的同名表，用于课程演示/开发环境，请勿在已有生产数据上执行。

```bash
mysql -u root -p --default-character-set=utf8mb4 < backend/src/main/resources/sql/01-schema.sql
mysql -u root -p --default-character-set=utf8mb4 < backend/src/main/resources/sql/02-categories.sql
mysql -u root -p --default-character-set=utf8mb4 < backend/src/main/resources/sql/03-demo-data.sql
```

数据库连接通过环境变量覆盖，不把真实密码写入仓库：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/findit_db?...` | 可切换端口/主机 |
| `DB_USERNAME` | `root` | 数据库用户 |
| `DB_PASSWORD` | 空 | 必须按本机设置 |
| `JWT_SECRET` | 仅供本地开发的占位串 | 生产必须替换，至少 32 字节 |
| `JWT_EXPIRATION_HOURS` | `168` | JWT 有效期（小时） |
| `UPLOAD_DIR` | `./uploads` | 图片本地存储目录 |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,...` | 允许的前端来源 |

参考示例见 [`.env.example`](.env.example)。`.env` 不会被 Spring Boot 自动加载，请在终端或 IDE 运行配置中设置环境变量。

### 2. 启动后端（推荐打包后运行）

Git Bash：

```bash
cd backend
export DB_USERNAME=root
export DB_PASSWORD='你的数据库密码'
export JWT_SECRET='请替换为至少32字符的随机密钥'
./mvnw clean package -DskipTests
java -jar target/findit-backend-1.0.0.jar
```

PowerShell：

```powershell
cd backend
$env:DB_USERNAME="root"
$env:DB_PASSWORD="你的数据库密码"
$env:JWT_SECRET="请替换为至少32字符的随机密钥"
.\mvnw.cmd clean package -DskipTests
java -jar target\findit-backend-1.0.0.jar
```

后端默认启动于 `http://localhost:8080`，健康检查可访问 `GET /api/home/stats`。也可以直接在 IDE 中运行 `com.findit.FindItApplication`。

> 在含中文的 Windows 工作区中，`mvn spring-boot:run` 的 fork 类路径可能受终端编码影响；打包后 `java -jar` 是更稳定的启动方式。构建、测试和现有 jar 均已实测通过。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

打开 `http://localhost:5173`。Vite 已将 `/api`、`/uploads`、`/demo` 代理到 `http://localhost:8080`。

生产构建：

```bash
npm run build
```

生成 `frontend/dist`。生产环境需要将静态文件与 `/api`、`/uploads`、`/demo` 反向代理到同一域名（或调整部署配置）。

## 演示账号

执行 `03-demo-data.sql` 后可用以下账号。**所有演示账号密码均为 `123456`**，仅用于课程本地演示，部署前必须修改。

| 角色 | 用户名 | 邮箱 | 昵称 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `admin@findit.edu.cn` | 平台管理员 |
| 用户 | `xiaoman` | `xiaoman@findit.edu.cn` | 林小满 |
| 用户 | `chenyu` | `chenyu@findit.edu.cn` | 陈屿 |
| 用户 | `suqing` | `suqing@findit.edu.cn` | 苏晴 |
| 用户 | `zhouyuan` | `zhouyuan@findit.edu.cn` | 周予安 |
| 用户 | `xuzhixia` | `xuzhixia@findit.edu.cn` | 许知夏 |
| 用户 | `shenxingye` | `shenxingye@findit.edu.cn` | 沈星野 |
| 用户 | `tangke` | `tangke@findit.edu.cn` | 唐可 |

普通注册接口始终创建 `USER`，不存在由前端注册管理员的途径。

### 多标签页演示不同账号

前端现在按浏览器标签页保存独立登录会话，因此可以在同一浏览器的多个标签页中分别登录普通用户和管理员。

首次启用该机制或重新登录时，建议：

1. 打开需要的标签页；如果某个新标签页自动继承了上一次登录的账号，先在该标签页点击“退出登录”；
2. 再分别登录目标账号；
3. 刷新页面后，各标签页会继续使用自己的 Token。

> `localStorage` 中仍会保留“最近一次勾选保持登录”的账号，作为新标签页的兜底；但它不会再覆盖已经打开的标签页的会话。若需要完全隔离的环境，也可以使用不同的浏览器配置文件、普通窗口与 InPrivate 窗口组合。

### 受控创建管理员

系统支持通过环境变量在**账号不存在时**创建管理员（不会把已有普通账号自动提权）：

```bash
export ADMIN_USERNAME=admin
export ADMIN_EMAIL=admin@findit.edu.cn
export ADMIN_PASSWORD='一个足够强的密码'
```

若使用演示 SQL，管理员已存在，初始化器会安全跳过。请登录后前往「个人中心 → 账号安全」修改演示管理员密码。

## 智能匹配算法

综合评分：

```text
S = 0.30N + 0.25L + 0.20T + 0.15C + 0.10D
N 名称与分类   L 地点   T 时间   C 颜色   D 公开描述/特征
```

- **名称与分类**：文本规范化、同义词、领域关键词、字符二元组相似度与分类一致性综合计算，不依赖完全相等。
- **地点**：相同/包含/同建筑区域/文本相似度分级；随机地点不会因字词偶然重合被判高分。
- **时间**：拾获早于丢失会显著降权；按 1 小时、6 小时、1 天、3 天、7 天、15 天、30 天分档。
- **颜色**：常见颜色别名归一化，并支持黑色/灰色、红色/粉色等同色系近似映射。
- **公开特征**：仅比较失物描述/特征与招领公开描述/公开特征。**招领私密验证特征绝不参与算法或进入公开响应。**

等级：85–100 高度匹配；70–84 较高匹配；50–69 可能匹配；低于 50 不保存、不展示。

匹配结果保存在 `match_record`，组合唯一索引去重；发布/编辑会重算，删除/关闭会清理；同用户自身发布的失物与招领不互相匹配。权重和阈值集中在 `application.yml` 的 `findit.match` 中。

## 安全与隐私要点

- BCrypt 存储密码，JWT 校验签名与有效期；后台接口由 Spring Security 强制要求 `ROLE_ADMIN`。
- 用户只能修改/删除自己的信息；认领审核只允许招领发布者；普通用户访问 `/api/admin/**` 返回 403。
- 招领私密验证特征只对发布者本人与管理员返回，公开列表、公开详情、匹配理由和申请人接口均不包含该字段。
- 联系方式只对登录用户展示，访客获取公开详情时不返回。
- 图片上传使用 UUID 文件名、白名单 MIME 与 5MB 限制，文件不写入数据库；上传者可删除自己的图片。
- 认领审核使用数据库行锁并在事务中完成；并发审核时只会有一条申请通过，其他申请自动拒绝。已通过线下并发审核验证。
- 关键后台操作写入 `operation_log`，错误响应不返回内部堆栈。
- 生产环境必须更换 JWT 密钥、数据库密码和演示管理员密码，并关闭演示数据。

## 自动化测试

### 后端单元测试

```bash
cd backend
./mvnw test
```

结果：**22/22 通过**（21 项匹配算法/边界用例 + 1 项演示 BCrypt 密码校验）。

### API 联调脚本

需要在后端运行、且数据库已导入演示数据的前提下执行。脚本会创建临时测试用户和信息，请只对开发/验收数据库运行：

```bash
bash scripts/api-smoke.sh
bash scripts/api-admin-tests.sh
```

实测：`api-smoke.sh` **40/40 通过**，`api-admin-tests.sh` **32/32 通过**。

### 浏览器 UI 测试

需要安装 Edge，且 `frontend` 与后端均启动：

```bash
cd frontend
npm run test:ui
npm run test:ui:flows
```

- `test:ui`：首页、登录刷新、搜索、详情、匹配、个人中心、消息、后台、404、移动端筛选展开、移动端详情顺序、登录态 Footer、平板等 **33 项检查通过**，并生成截图。
- `test:ui:flows`：真实注册 → 发布招领（含图片）→ 另一用户认领 → 发布者审核 → 确认交接，**13 项检查通过**。
- 两轮 UI 测试均无浏览器控制台错误、无 5xx 响应。
- 如 Edge 安装路径不同，设置 `EDGE_PATH`；UI 测试地址可通过 `FINDIT_WEB_URL` 覆盖。
- 额外只读检查可运行 `node tests/final-audit.mjs`，覆盖移动端横向溢出、图片加载、普通用户后台拦截、认领弹窗和宽屏分类布局。
- `test:ui:flows` 与 API 脚本会创建临时数据，运行后请用建表/分类/演示数据 SQL 恢复干净演示状态。

## 已知限制与后续方向

1. 未实现图像识别/以图搜物（按需求第一版可解释算法优先），后续可加入视觉特征向量。
2. 未实现 WebSocket 实时聊天；当前使用数据库持久化站内通知和未读轮询。
3. 图片使用本地目录存储，适合校园课程演示；生产可迁移到 MinIO/OSS，并保留数据库仅存路径。
4. 未实现邮箱验证、找回密码、登录限流；正式部署建议补充。
5. 演示数据中管理员密码为公开的课程演示密码，部署前务必修改；生产环境应移除演示账号。
6. 浏览器自动化覆盖 Chromium/Edge；未在 Safari/Firefox 上单独执行。
7. 头像上传会创建未绑定物品的图片记录，当前不作为业务问题处理，可在后续增加专用头像资源表或清理任务。

## 文档索引

- [需求规格说明](docs/requirements.md)
- [数据库设计](docs/database.md)
- [API 接口文档](docs/api.md)
- [页面截图](docs/screenshots/)

## 说明

本项目为课程项目实现，所有页面数据来自后端 API 与 MySQL，不使用前端硬编码的演示数据。演示图片为本地静态资源，不依赖第三方图床。
