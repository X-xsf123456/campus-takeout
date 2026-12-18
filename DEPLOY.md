# 校园智慧外卖上线检查清单

## 1. 构建

```bash
cd campus-server
mvn clean package -DskipTests

cd ../campus-admin
npm install
npm run build

cd ../campus-user
npm install
npm run build
```

后端产物：

```text
campus-server/campus-web/target/campus-web-1.0-SNAPSHOT.jar
```

## 2. 数据库

1. 先备份线上数据库。
2. 确认已执行最新版 `sql/01_schema.sql` 中新增字段：
   - `employee.avatar`
   - `order_tracking.acknowledged`
   - `chat_message` 全部字段
3. 全新部署可直接导入：

```bash
mysql -uroot -p --default-character-set=utf8mb4 < sql/campus_takeout.sql
```

> 注意：`campus_takeout.sql` 会先删除并重建 `campus_takeout`，线上已有数据不要直接执行。

## 3. 后端生产配置

使用 `prod` profile：

```bash
set SPRING_PROFILES_ACTIVE=prod
java -jar campus-web/target/campus-web-1.0-SNAPSHOT.jar
```

必须设置的环境变量：

```text
DB_HOST
DB_PORT
DB_NAME
DB_USERNAME
DB_PASSWORD
REDIS_HOST
REDIS_PORT
REDIS_DATABASE
MAIL_USERNAME
MAIL_AUTH_CODE
JWT_ADMIN_SECRET
JWT_USER_SECRET
CORS_ALLOWED_ORIGINS
UPLOAD_PATH
```

生产环境已移除固定验证码逻辑：

```text
手机验证码登录接口已删除
邮箱登录不再接受固定验证码 123456
邮箱发送失败会直接报错，不会降级
```

## 4. 上传目录

头像、菜品图片存放在：

```text
UPLOAD_PATH
```

该目录必须：

- 持久化保存；
- 部署时挂载到宿主机；
- 定期备份；
- 不放在临时目录。

## 5. Nginx 建议

前端和后端建议同域部署，Nginx 代理：

```nginx
server {
    listen 80;
    server_name your-domain.com;

    root /var/www/campus-user/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    location /upload/ {
        proxy_pass http://127.0.0.1:8080/upload/;
    }

    location /images/ {
        proxy_pass http://127.0.0.1:8080/images/;
    }
}
```

管理端 `campus-admin/dist` 可单独部署到另一个域名或子路径。

如果前后端跨域部署，必须设置：

```text
CORS_ALLOWED_ORIGINS=https://你的前端域名
```

## 6. 上线前必须修改

1. 修改所有演示账号密码，尤其是：
   - `admin / 123456`
   - 各商家账号
2. 重新生成 QQ 邮箱 SMTP 授权码，不要使用已经出现在截图或聊天记录里的授权码。
3. 设置高强度 `JWT_ADMIN_SECRET`、`JWT_USER_SECRET`。
4. 不要把 `application-dev.yml` 里的数据库密码、邮箱授权码提交到公开仓库。
5. 修改默认手机验证码 `123456` 逻辑，或关闭手机验证码登录。

## 7. 当前仍属于演示实现的部分

以下内容如果用于真实生产，需要继续升级：

- 用户/员工密码目前为 MD5，建议改为 BCrypt；
- 手机验证码是固定 `123456`，没有真实短信服务；
- 支付是模拟支付，没有接入真实支付渠道；
- 邮箱验证码保存在单机内存，后端多实例部署时需要改为 Redis；
- 订单库存扣减没有高并发锁，正式大流量场景需要加库存事务/锁；
- 管理员和商家默认密码必须在首次上线时修改。

## 8. 健康检查

启动后检查：

```text
GET /user/merchant/list
GET /admin/employee/login
GET /upload/...
```

前端检查：

- 登录页无默认账号密码；
- 用户头像上传后首页/个人中心一致；
- 商家和管理员消息中心未读数正常；
- 用户、商家、骑手、管理员私聊隔离正常；
- 用户不能访问他人地址、订单和聊天。


## 9. 本地开发配置

首次构建前，将 [开发配置模板](campus-server/campus-web/src/main/resources/application-dev.yml.example) 复制到同一目录，命名为 **application-dev.yml**，填写本机 MySQL 连接信息。Redis 使用独立的开发实例，如需密码请配置环境变量 SPRING_REDIS_PASSWORD。
需要发送验证码时，在本机配置文件的 campus.mail 下填写发件邮箱和 SMTP 授权码。该文件和构建产物均不随源码提交。

开发环境未设置 JWT_ADMIN_SECRET 和 JWT_USER_SECRET 时，新安装默认使用随机签名密钥。重启后需重新登录。生产环境请单独配置这两个密钥，避免使用演示账号。
