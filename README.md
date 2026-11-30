# Vue CLI 课程示例

前端按 Vue 讲义使用 Vue CLI 5、Vue 2.7、Vue Router 3、Element UI 2 和 Axios。后端按 SSM 讲义使用 Java 11、Spring Boot 2.7.18、MyBatis-Plus、Druid、MySQL、MapStruct 和 JWT。

## 本地启动

需要 JDK 11、Maven 3.8、MySQL 8、Node.js 和 npm。用 `mvn.cmd -v` 确认 Maven 正在使用 Java 11。已有项目通过 npm 脚本使用本地 Vue CLI。

### 本机课程数据库

本机联调使用项目专用的 MySQL 数据目录 `backend/data/mysql`、端口 `33306` 和数据库 `test`。连接配置保存在项目忽略的 `backend/data/local.properties`。如果项目的 MySQL 已停止，在项目根目录用以下命令把它启动到前台：

```powershell
$courseMysql = Join-Path (Get-Location) 'backend\data\mysql'
mysqld.exe --no-defaults --bind-address=127.0.0.1 --port=33306 --mysqlx=OFF "--datadir=$courseMysql" --console
```

从其他电脑启动时，可以使用讲义的 `127.0.0.1:3306/test`。先创建 `test` 数据库并执行 [建表脚本](backend/src/main/resources/schema.sql)，再为后端设置 `COURSE_DB_URL`、`COURSE_DB_USERNAME`、`COURSE_DB_PASSWORD` 和至少 32 字节的随机 `COURSE_JWT_SECRET`。开发环境也可以将这些值写入 `backend/data/local.properties`。

### 启动前后端

在项目根目录打开第一个 PowerShell 终端，构建并启动 Java 后端：

```powershell
cd backend
$env:COURSE_SEED_PASSWORD = 'course-demo-2026'
mvn.cmd package
java -jar target/course-backend-0.1.0.jar
```

开发环境首次启动时创建 `student`，你也可以通过 `COURSE_SEED_USERNAME` 指定用户名。已有账号保留原密码。后端监听 `127.0.0.1:8888`。

在项目根目录打开第二个 PowerShell 终端，启动 Vue：

```powershell
npm.cmd ci
npm.cmd run serve
```

依赖已安装时可跳过 `npm.cmd ci`。默认打开 [Vue 开发页面](http://127.0.0.1:3000/)。如果系统占用或保留了该端口，以终端打印的地址为准。用课程账号登录，再在「活动管理」上传 JPG。开发服务器将 `/api` 转发到 Java 的 `8888` 端口。

## Java 后端

- Java 源码位于 `backend/src/main/java/course`，入口为 `CourseApplication.java`。
- 登录页的「注册账号」入口可打开 `/#/register`。`POST /api/user/register` 接收 `name` 和 `password`，将用户名和 BCrypt 密码哈希写入 `t_user`。成功时返回 HTTP `201`，重复用户名返回 `409`。注册成功后回到登录页，由登录接口签发 JWT。
- `POST /api/user/login` 接收 JSON 格式的 `name` 和 `password`。服务端通过 MyBatis-Plus 查询 `t_user`，用 BCrypt 校验密码并返回有效期七天的 JWT。退出登录清除浏览器会话中的 token。
- `POST /api/activity/upload` 接收带 Bearer token 的 multipart 请求，文件字段为 `file`。支持最大 10 MB、2400 万像素的 JPEG，按账号 ID 保存在 `backend/data/uploads`。页面预览和移除作用于本次上传列表。
- 用户管理使用 `/api/user/list` 查询 MySQL 账号，支持搜索和分页。普通账号可以查看自己的记录，管理员可以新增、编辑、启用、禁用和删除用户。自助注册默认为学生。禁用或删除账号后，该账号原有的 JWT 也无法访问受保护接口。
- 课程和订单页面为菜单路由示例。

如果从只有账号和密码字段的旧版升级，先在现有课程数据库中执行一次 [用户管理迁移脚本](backend/src/main/resources/migrations/001-user-management.sql)，并给应用数据库账号授予 `test.t_user` 的 `UPDATE`、`DELETE` 权限。新建数据库直接执行建表脚本。

开发环境可以通过 `COURSE_ADMIN_USERNAME` 和 `COURSE_ADMIN_PASSWORD` 创建独立管理员。默认用户名为 `course-admin`，密码至少 12 个字符。配置只用于首次创建账号。已存在的普通账号不会被提升为管理员。

需要离线演示时，在项目根目录的 `.env.development.local` 设置 `VUE_APP_DEMO=true`，然后重启 Vue 开发服务器。演示模式接受任意非空用户名和密码，图片只在本页预览。

## 验证与构建

```powershell
npm.cmd run lint -- --no-fix
npm.cmd run build
```

构建输出在 `dist`。先构建前端，再从 `backend` 目录启动或重启 Java。此时 [Java 提供的页面](http://127.0.0.1:8888/) 和 `/api` 可通过同一个端口访问。
