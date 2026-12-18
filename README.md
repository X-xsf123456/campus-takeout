# 校园智慧外卖 · Campus Takeout

学生在手机上选餐，食堂窗口在后台接单，骑手到店取餐并确认送达。三方可以围绕同一笔订单沟通，管理员可以查看各商家的营业额、订单量和菜品销量。

项目提供 **6 家商家、35 款菜品、6 份套餐** 和历史演示订单。支付采用模拟流程，不会产生真实扣款。

<p align="center">
  <a href="docs/screenshots/login.png"><img src="docs/screenshots/login.png" width="31%" alt="学生账号登录"></a>
  <a href="docs/screenshots/menu.png"><img src="docs/screenshots/menu.png" width="31%" alt="一食堂商家菜单与点餐"></a>
  <a href="docs/screenshots/coupons.png"><img src="docs/screenshots/coupons.png" width="31%" alt="优惠券领券中心"></a>
</p>

[![管理端数据概览，展示营业额、订单趋势和订单状态分布](docs/screenshots/dashboard.png)](docs/screenshots/README.md)

**[查看全部 14 张项目截图](docs/screenshots/README.md)** · 用户端 6 张 · 管理端 8 张

## 四种角色，两个入口

| 角色 | 本地入口 | 主要功能 |
| --- | --- | --- |
| 学生 | [用户端](http://127.0.0.1:5174/) | 浏览商家和菜单、加购、领券、选择收货地址、下单、催单、查看进度和评价 |
| 商家 | [管理端](http://127.0.0.1:5173/) | 维护菜品与套餐、处理订单、查看库存预警和顾客评价 |
| 骑手 | [管理端](http://127.0.0.1:5173/) | 在配送工作台抢单、查看待配送订单、联系顾客、确认送达 |
| 管理员 | [管理端](http://127.0.0.1:5173/) | 管理商家、员工和用户，创建优惠券、指派骑手、查看统计和导出运营报表 |

## 项目结构

| 目录 | 用途 | 主要技术 |
| --- | --- | --- |
| [campus-user](campus-user/) | 移动端点餐网页 | Vue 3、Vant 4、Pinia、Vite |
| [campus-admin](campus-admin/) | 商家、骑手和管理员共用的后台 | Vue 3、Element Plus、ECharts、Vite |
| [campus-server](campus-server/) | 业务接口、登录认证、消息通知和定时任务 | Java 17、Spring Boot 2.7.3、MyBatis、MySQL、Redis、JWT、WebSocket |
| [sql](sql/) | 数据库结构、演示数据和订单生成脚本 | MySQL 8、Python |

## 本地启动

建议使用 JDK 17、Maven 3.9、Node.js 22、npm、MySQL 8 和 Redis。以下命令使用 Windows PowerShell，各终端均从项目根目录开始。

### 1. 初始化演示数据库

> **请使用独立的 MySQL 实例。** [完整初始化脚本](sql/campus_takeout.sql) 会先删除并重建 `campus_takeout` 数据库。如果已有同名业务库，请勿在该实例上执行。

在项目根目录打开 MySQL 客户端并按提示输入密码。若演示实例使用非默认端口，在命令中加上 `-P` 和实际端口号。

```powershell
mysql -u root -p --default-character-set=utf8mb4
```

确认当前连接指向演示实例后，在 MySQL 提示符下执行以下命令。完整脚本已包含建表、基础数据和演示订单，无需再导入三个分段脚本。

```sql
source sql/campus_takeout.sql
SELECT COUNT(*) FROM campus_takeout.merchant;
exit
```

查询结果应为 `6`。

### 2. 配置并启动后端

先启动 Redis。下面的命令会在首次运行时复制[开发配置模板](campus-server/campus-web/src/main/resources/application-dev.yml.example)，已有配置会保留。

```powershell
cd campus-server
$dir = "campus-web/src/main/resources"
if (!(Test-Path "$dir/application-dev.yml")) {
    Copy-Item "$dir/application-dev.yml.example" "$dir/application-dev.yml"
}
```

编辑 `application-dev.yml` 后再打包。

- `campus.datasource` 填写 MySQL 地址、端口、库名和登录信息。
- `campus.redis` 默认连接本机 6379 端口，使用 12 号库。如需认证，请在启动进程的环境中配置 `SPRING_REDIS_PASSWORD`。
- `campus.mail` 用于注册、邮箱验证码登录和找回密码。只体验点餐时，可以使用已有演示用户的手机号和密码，无需配置发信邮箱。

```powershell
mvn.cmd clean package -DskipTests
java -jar campus-web/target/campus-web-1.0-SNAPSHOT.jar --server.address=127.0.0.1
```

打开[商家列表接口](http://127.0.0.1:8080/user/merchant/list)，确认能看到营业中的商家。还可以访问[接口文档](http://127.0.0.1:8080/doc.html)。

### 3. 启动两个前端

另开一个终端启动用户端。

```powershell
cd campus-user
npm.cmd ci
npm.cmd run dev -- --host 127.0.0.1 --strictPort
```

再开一个终端启动管理端。

```powershell
cd campus-admin
npm.cmd ci
npm.cmd run dev -- --host 127.0.0.1 --strictPort
```

两个前端都将 `/api`、`/images` 和 `/upload` 代理到本机 8080 端口。启动后，访客可以直接浏览用户端首页和商家菜单。

## 演示一笔订单

演示用户的登录说明见[基础数据脚本末尾](sql/02_base_data.sql#L205)。商家和骑手使用[员工表里的登录名](sql/02_base_data.sql#L18)，初始密码见该脚本开头的说明。建议用两个独立浏览器窗口分别登录商家和骑手，其中一个使用无痕模式。

1. **学生下单**。在用户端选择一食堂的麻辣香锅，加入购物车，选择收货地址并完成模拟支付。记下订单号。
2. **商家接单**。用一食堂店长账号进入「订单管理」，在「待接单」中找到同一订单，点击「接单」。
3. **骑手配送**。用骑手账号进入「配送工作台」，在「待抢单」中点击「立即抢单」。配送完成后，在「我的配送」中点击「确认送达」。
4. **学生评价**。回到用户端查看订单时间线，核对接单和送达记录，提交评价。

还可以提交一笔订单并暂不支付。[定时任务](campus-server/campus-web/src/main/java/com/campus/task/OrderTask.java)每分钟检查一次，[订单服务](campus-server/campus-web/src/main/java/com/campus/service/impl/OrderServiceImpl.java)会取消超过 15 分钟仍未支付的订单，恢复菜品库存并返还已用优惠券。

## 测试与部署

- 在任一前端目录执行 `npm.cmd run build`，构建结果位于该目录的 `dist/`。
- 在 `campus-server` 目录执行 `mvn.cmd test`。当前 [SpringDataRedisTest](campus-server/campus-web/src/test/java/com/campus/test/SpringDataRedisTest.java) 未启用 Spring 测试上下文，7 项测试会因 `RedisTemplate` 未注入而报错。上面的演示打包命令跳过了测试。
- [部署说明](DEPLOY.md)列出了生产环境变量、上传目录和反向代理配置。上线前请更换演示账号口令，单独配置两套 JWT 签名密钥。本机开发配置可能随 Maven 资源一起打入 JAR，请勿公开此类构建产物。
