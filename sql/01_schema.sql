-- ============================================================
-- 校园智慧外卖管理系统 (Campus Smart Food Delivery)
-- 数据库结构脚本  MySQL 8.0+
-- 数据库结构：17 张业务表、索引与初始配置
-- ============================================================

DROP DATABASE IF EXISTS `campus_takeout`;
CREATE DATABASE `campus_takeout` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `campus_takeout`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------
-- 商家（校园餐厅 / 档口）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `merchant`;
CREATE TABLE `merchant` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) NOT NULL COMMENT '商家名称',
  `logo` varchar(255) DEFAULT NULL COMMENT '商家logo',
  `description` varchar(255) DEFAULT NULL COMMENT '商家简介',
  `address` varchar(255) DEFAULT NULL COMMENT '商家地址',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `business_hours` varchar(64) DEFAULT NULL COMMENT '营业时间',
  `delivery_fee` decimal(10,2) NOT NULL DEFAULT '2.00' COMMENT '配送费',
  `min_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '起送价',
  `rating` decimal(2,1) NOT NULL DEFAULT '5.0' COMMENT '综合评分',
  `status` int NOT NULL DEFAULT '1' COMMENT '营业状态 0休息 1营业',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '软删除 0正常 1已删除',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家表';

-- ------------------------------------------------------------
-- 员工（管理员 / 商家账号 / 配送员）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `employee`;
CREATE TABLE `employee` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(32) NOT NULL COMMENT '账号',
  `name` varchar(32) NOT NULL COMMENT '姓名',
  `password` varchar(64) NOT NULL COMMENT '密码(BCrypt)',
  `phone` varchar(11) DEFAULT NULL COMMENT '手机号',
  `sex` varchar(2) DEFAULT NULL COMMENT '性别',
  `id_number` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `role` int NOT NULL DEFAULT '1' COMMENT '角色 1管理员 2商家 3配送员',
  `merchant_id` bigint DEFAULT NULL COMMENT '所属商家(商家角色)',
  `status` int NOT NULL DEFAULT '1' COMMENT '状态 0禁用 1启用',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '软删除 0正常 1已删除',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `create_user` bigint DEFAULT NULL,
  `update_user` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_employee_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

-- ------------------------------------------------------------
-- 用户
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `openid` varchar(64) DEFAULT NULL COMMENT '微信openid(保留)',
  `name` varchar(32) DEFAULT NULL COMMENT '昵称',
  `phone` varchar(11) NOT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT 'QQ邮箱',
  `password` varchar(64) DEFAULT NULL COMMENT '登录密码(BCrypt)',
  `sex` varchar(2) DEFAULT NULL COMMENT '性别',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `school` varchar(64) DEFAULT NULL COMMENT '学校',
  `college` varchar(64) DEFAULT NULL COMMENT '学院',
  `status` int NOT NULL DEFAULT '1' COMMENT '状态 0禁用 1正常',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '软删除 0正常 1已删除',
  `create_time` datetime DEFAULT NULL COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_phone` (`phone`),
  UNIQUE KEY `uk_user_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 地址簿
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `address_book`;
CREATE TABLE `address_book` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户id',
  `consignee` varchar(50) DEFAULT NULL COMMENT '收货人',
  `sex` varchar(2) DEFAULT NULL COMMENT '性别',
  `phone` varchar(11) NOT NULL COMMENT '手机号',
  `province_code` varchar(12) DEFAULT NULL,
  `province_name` varchar(32) DEFAULT NULL,
  `city_code` varchar(12) DEFAULT NULL,
  `city_name` varchar(32) DEFAULT NULL,
  `district_code` varchar(12) DEFAULT NULL,
  `district_name` varchar(32) DEFAULT NULL,
  `detail` varchar(200) DEFAULT NULL COMMENT '详细地址',
  `label` varchar(100) DEFAULT NULL COMMENT '标签',
  `is_default` tinyint(1) NOT NULL DEFAULT '0' COMMENT '默认地址 0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_address_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地址簿';

-- ------------------------------------------------------------
-- 分类（菜品分类 / 套餐分类，全校统一）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `type` int DEFAULT NULL COMMENT '类型 1菜品分类 2套餐分类',
  `name` varchar(32) NOT NULL COMMENT '分类名称',
  `sort` int NOT NULL DEFAULT '0' COMMENT '排序',
  `status` int DEFAULT '1' COMMENT '状态 0禁用 1启用',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `create_user` bigint DEFAULT NULL,
  `update_user` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品及套餐分类';

-- ------------------------------------------------------------
-- 菜品（含库存与销量，库存预警依据）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `dish`;
CREATE TABLE `dish` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `merchant_id` bigint NOT NULL COMMENT '所属商家',
  `name` varchar(64) NOT NULL COMMENT '菜品名称',
  `category_id` bigint NOT NULL COMMENT '菜品分类id',
  `price` decimal(10,2) DEFAULT NULL COMMENT '价格',
  `image` varchar(255) DEFAULT NULL COMMENT '图片',
  `description` varchar(255) DEFAULT NULL COMMENT '描述',
  `stock` int NOT NULL DEFAULT '0' COMMENT '库存数量',
  `warning_stock` int NOT NULL DEFAULT '10' COMMENT '库存预警阈值',
  `sold` int NOT NULL DEFAULT '0' COMMENT '累计销量',
  `status` int DEFAULT '1' COMMENT '0停售 1起售',
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `create_user` bigint DEFAULT NULL,
  `update_user` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_dish_merchant` (`merchant_id`),
  KEY `idx_dish_category` (`category_id`),
  UNIQUE KEY `uk_dish_name_merchant` (`merchant_id`,`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品';

DROP TABLE IF EXISTS `dish_flavor`;
CREATE TABLE `dish_flavor` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `dish_id` bigint NOT NULL COMMENT '菜品id',
  `name` varchar(32) DEFAULT NULL COMMENT '口味名称',
  `value` varchar(255) DEFAULT NULL COMMENT '口味数据list(JSON)',
  PRIMARY KEY (`id`),
  KEY `idx_flavor_dish` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品口味';

-- ------------------------------------------------------------
-- 套餐
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `setmeal`;
CREATE TABLE `setmeal` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `merchant_id` bigint NOT NULL COMMENT '所属商家',
  `category_id` bigint NOT NULL COMMENT '套餐分类id',
  `name` varchar(64) NOT NULL COMMENT '套餐名称',
  `price` decimal(10,2) NOT NULL COMMENT '套餐价格',
  `status` int DEFAULT '1' COMMENT '0停售 1起售',
  `description` varchar(255) DEFAULT NULL,
  `image` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `create_user` bigint DEFAULT NULL,
  `update_user` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_setmeal_merchant` (`merchant_id`),
  UNIQUE KEY `uk_setmeal_name_merchant` (`merchant_id`,`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐';

DROP TABLE IF EXISTS `setmeal_dish`;
CREATE TABLE `setmeal_dish` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `setmeal_id` bigint DEFAULT NULL COMMENT '套餐id',
  `dish_id` bigint DEFAULT NULL COMMENT '菜品id',
  `name` varchar(32) DEFAULT NULL COMMENT '菜品名称(冗余)',
  `price` decimal(10,2) DEFAULT NULL COMMENT '菜品单价(冗余)',
  `copies` int DEFAULT NULL COMMENT '份数',
  PRIMARY KEY (`id`),
  KEY `idx_sd_setmeal` (`setmeal_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐菜品关系';

-- ------------------------------------------------------------
-- 购物车（按商家维度，一次只能结算同一商家）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `shopping_cart`;
CREATE TABLE `shopping_cart` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) DEFAULT NULL COMMENT '商品名称',
  `image` varchar(255) DEFAULT NULL,
  `user_id` bigint NOT NULL COMMENT '用户id',
  `merchant_id` bigint NOT NULL COMMENT '商家id',
  `dish_id` bigint DEFAULT NULL COMMENT '菜品id',
  `setmeal_id` bigint DEFAULT NULL COMMENT '套餐id',
  `dish_flavor` varchar(100) DEFAULT NULL COMMENT '口味',
  `number` int NOT NULL DEFAULT '1' COMMENT '数量',
  `amount` decimal(10,2) NOT NULL COMMENT '单价',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_cart_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车';

-- ------------------------------------------------------------
-- 优惠券
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) NOT NULL COMMENT '券名称',
  `type` int NOT NULL DEFAULT '1' COMMENT '类型 1满减券 2折扣券',
  `amount` decimal(10,2) NOT NULL COMMENT '满减金额 / 折扣率(如0.90)',
  `min_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '使用门槛',
  `total` int NOT NULL DEFAULT '0' COMMENT '发行总量',
  `received` int NOT NULL DEFAULT '0' COMMENT '已领取数量',
  `per_limit` int NOT NULL DEFAULT '1' COMMENT '每人限领',
  `merchant_id` bigint DEFAULT NULL COMMENT '限定商家(NULL为全场通用)',
  `start_time` datetime NOT NULL COMMENT '生效时间',
  `end_time` datetime NOT NULL COMMENT '失效时间',
  `status` int NOT NULL DEFAULT '1' COMMENT '状态 0停用 1启用',
  `description` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券';

DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL,
  `coupon_id` bigint NOT NULL,
  `status` int NOT NULL DEFAULT '0' COMMENT '0未使用 1已使用 2已过期',
  `order_id` bigint DEFAULT NULL COMMENT '使用的订单',
  `receive_time` datetime DEFAULT NULL COMMENT '领取时间',
  `use_time` datetime DEFAULT NULL COMMENT '使用时间',
  PRIMARY KEY (`id`),
  KEY `idx_uc_user` (`user_id`),
  KEY `idx_uc_coupon` (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券';

-- ------------------------------------------------------------
-- 订单
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `number` varchar(50) DEFAULT NULL COMMENT '订单号',
  `status` int NOT NULL DEFAULT '1' COMMENT '1待付款 2待接单 3已接单 4派送中 5已完成 6已取消',
  `user_id` bigint NOT NULL COMMENT '下单用户',
  `merchant_id` bigint NOT NULL COMMENT '商家id',
  `address_book_id` bigint NOT NULL COMMENT '地址id',
  `order_time` datetime NOT NULL COMMENT '下单时间',
  `checkout_time` datetime DEFAULT NULL COMMENT '结账时间',
  `pay_method` int NOT NULL DEFAULT '1' COMMENT '支付方式 1微信 2支付宝 3余额',
  `pay_status` tinyint NOT NULL DEFAULT '0' COMMENT '0未支付 1已支付 2退款',
  `amount` decimal(10,2) NOT NULL COMMENT '实收金额',
  `delivery_fee` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '配送费',
  `discount_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '优惠金额',
  `coupon_id` bigint DEFAULT NULL COMMENT '使用的优惠券',
  `rider_id` bigint DEFAULT NULL COMMENT '配送员(员工id)',
  `remark` varchar(100) DEFAULT NULL COMMENT '备注',
  `phone` varchar(11) DEFAULT NULL COMMENT '手机号',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `user_name` varchar(32) DEFAULT NULL COMMENT '用户名称',
  `consignee` varchar(32) DEFAULT NULL COMMENT '收货人',
  `cancel_reason` varchar(255) DEFAULT NULL COMMENT '取消原因',
  `rejection_reason` varchar(255) DEFAULT NULL COMMENT '拒单原因',
  `cancel_time` datetime DEFAULT NULL COMMENT '取消时间',
  `estimated_delivery_time` datetime DEFAULT NULL COMMENT '预计送达时间',
  `delivery_status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '1立即送出 0选择时间',
  `delivery_time` datetime DEFAULT NULL COMMENT '送达时间',
  `pack_amount` int DEFAULT NULL COMMENT '打包费',
  `tableware_number` int DEFAULT NULL COMMENT '餐具数量',
  `tableware_status` tinyint(1) NOT NULL DEFAULT '1' COMMENT '1按餐量提供 0具体数量',
  `user_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '用户是否从我的订单删除',
  PRIMARY KEY (`id`),
  KEY `idx_orders_user` (`user_id`),
  KEY `idx_orders_merchant` (`merchant_id`),
  KEY `idx_orders_time` (`order_time`),
  KEY `idx_orders_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单';

DROP TABLE IF EXISTS `order_detail`;
CREATE TABLE `order_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) DEFAULT NULL COMMENT '商品名称',
  `image` varchar(255) DEFAULT NULL,
  `order_id` bigint NOT NULL COMMENT '订单id',
  `dish_id` bigint DEFAULT NULL,
  `setmeal_id` bigint DEFAULT NULL,
  `dish_flavor` varchar(100) DEFAULT NULL,
  `number` int NOT NULL DEFAULT '1' COMMENT '数量',
  `amount` decimal(10,2) NOT NULL COMMENT '单价',
  PRIMARY KEY (`id`),
  KEY `idx_od_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细';

-- ------------------------------------------------------------
-- 订单状态跟踪（用户 / 商家 / 骑手 / 系统）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `order_tracking`;
CREATE TABLE `order_tracking` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint NOT NULL,
  `status` int NOT NULL COMMENT '订单状态',
  `content` varchar(200) NOT NULL COMMENT '跟踪描述',
  `operator_type` varchar(16) NOT NULL DEFAULT 'SYSTEM' COMMENT 'USER/MERCHANT/RIDER/ADMIN/SYSTEM',
  `operator_id` bigint DEFAULT NULL,
  `create_time` datetime NOT NULL,
  `acknowledged` tinyint NOT NULL DEFAULT '0' COMMENT '催单是否已知晓 0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_tracking_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单跟踪';

-- ------------------------------------------------------------
-- 评价
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `merchant_id` bigint NOT NULL,
  `rating` int NOT NULL DEFAULT '5' COMMENT '评分1-5',
  `content` varchar(500) DEFAULT NULL COMMENT '评价内容',
  `images` varchar(1000) DEFAULT NULL COMMENT '图片(逗号分隔)',
  `reply` varchar(500) DEFAULT NULL COMMENT '商家回复',
  `reply_images` varchar(1000) DEFAULT NULL COMMENT '商家回复图片(逗号分隔)',
  `reply_time` datetime DEFAULT NULL,
  `status` int NOT NULL DEFAULT '1' COMMENT '1显示 0隐藏',
  `create_time` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_review_order` (`order_id`),
  KEY `idx_review_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户评价';

-- ------------------------------------------------------------
-- 订单沟通消息
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint NOT NULL COMMENT '订单id',
  `sender_role` varchar(16) NOT NULL COMMENT 'USER/MERCHANT/RIDER/ADMIN',
  `sender_id` bigint NOT NULL,
  `receiver_role` varchar(16) NOT NULL COMMENT 'USER/MERCHANT/RIDER',
  `receiver_id` bigint NOT NULL,
  `content` varchar(500) NOT NULL,
  `message_type` varchar(16) NOT NULL DEFAULT 'TEXT' COMMENT 'TEXT/IMAGE',
  `image` varchar(500) DEFAULT NULL COMMENT '图片消息地址',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT '0未读 1已读',
  `is_admin_read` tinyint NOT NULL DEFAULT '0' COMMENT '0管理员未读 1已读',
  `is_deleted` tinyint NOT NULL DEFAULT '0' COMMENT '0正常 1已删除',
  `is_recalled` tinyint NOT NULL DEFAULT '0' COMMENT '0正常 1已撤回',
  `deleted_merchant` tinyint NOT NULL DEFAULT '0' COMMENT '商家是否删除会话',
  `deleted_rider` tinyint NOT NULL DEFAULT '0' COMMENT '骑手是否删除会话',
  `deleted_user_merchant` tinyint NOT NULL DEFAULT '0' COMMENT '用户是否删除与商家的会话',
  `deleted_user_rider` tinyint NOT NULL DEFAULT '0' COMMENT '用户是否删除与骑手的会话',
  `create_time` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_chat_order` (`order_id`, `id`),
  KEY `idx_chat_receiver` (`receiver_role`, `receiver_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单沟通消息';

-- ------------------------------------------------------------
-- 公告
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(100) NOT NULL,
  `content` varchar(500) NOT NULL,
  `type` int NOT NULL DEFAULT '1' COMMENT '1公告 2活动',
  `status` int NOT NULL DEFAULT '1' COMMENT '1显示 0隐藏',
  `create_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告';

SET FOREIGN_KEY_CHECKS = 1;
