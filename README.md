# 独立游戏美术素材交易系统

一个面向独立开发者与自由画师的素材交易平台，提供素材展示、授权说明、上传审核、下单支付与授权下载等完整交易流程。

技术栈：`Spring Boot + Vue 3`

## 项目结构

- `backend`：Spring Boot 后端
- `frontend`：Vue 3 前端
- `docs/schema.sql`：MySQL 建表脚本

## 运行说明

### 后端

1. 创建 MySQL 数据库：`asset_hub`
2. 按需设置数据库环境变量：

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/asset_hub?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
$env:DB_USERNAME="your_mysql_user"
$env:DB_PASSWORD="your_mysql_password"
```

3. 开发模式启动：

```bash
cd backend
mvn spring-boot:run
```

4. 重新打包并运行：

```bash
cd backend
mvn clean package -DskipTests
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

默认接口地址：`http://localhost:8080/api`

### 前端

```bash
cd frontend
npm install
npm run dev
```

默认页面地址：`http://localhost:5173`

## 默认账号

- 管理员：`admin / 123456`
- 画师：`artist / 123456`
- 普通用户：`player / 123456`

## 说明

- 支付方式为站内余额支付
- 文件上传默认保存到后端运行目录下的 `uploads/`
- 默认启动不再在仓库中硬编码数据库账号密码，需通过环境变量提供
