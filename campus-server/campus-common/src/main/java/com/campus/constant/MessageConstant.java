package com.campus.constant;

/**
 * 信息提示常量类
 */
public class MessageConstant {

    public static final String PASSWORD_ERROR = "密码错误";
    public static final String ACCOUNT_NOT_FOUND = "账号不存在";
    public static final String ACCOUNT_LOCKED = "账号被锁定";
    public static final String ALREADY_EXISTS = "已存在";
    public static final String UNKNOWN_ERROR = "未知错误";
    public static final String USER_NOT_LOGIN = "用户未登录";
    public static final String CATEGORY_BE_RELATED_BY_SETMEAL = "当前分类关联了套餐,不能删除";
    public static final String CATEGORY_BE_RELATED_BY_DISH = "当前分类关联了菜品,不能删除";
    public static final String SHOPPING_CART_IS_NULL = "购物车数据为空，不能下单";
    public static final String ADDRESS_BOOK_IS_NULL = "用户地址为空，不能下单";
    public static final String LOGIN_FAILED = "登录失败";
    public static final String UPLOAD_FAILED = "文件上传失败";
    public static final String SETMEAL_ENABLE_FAILED = "套餐内包含未启售菜品，无法启售";
    public static final String PASSWORD_EDIT_FAILED = "密码修改失败";
    public static final String DISH_ON_SALE = "起售中的菜品不能删除";
    public static final String SETMEAL_ON_SALE = "起售中的套餐不能删除";
    public static final String DISH_BE_RELATED_BY_SETMEAL = "当前菜品关联了套餐,不能删除";
    public static final String ORDER_STATUS_ERROR = "订单状态错误";
    public static final String ORDER_NOT_FOUND = "订单不存在";

    // ===== 扩展功能 =====
    public static final String NO_PERMISSION = "没有操作权限";
    public static final String MERCHANT_NOT_FOUND = "商家不存在";
    public static final String MERCHANT_CLOSED = "商家当前休息中，暂不接单";
    public static final String DIFFERENT_MERCHANT = "购物车中已有其他商家的商品，请先清空购物车";
    public static final String STOCK_NOT_ENOUGH = "商品库存不足";
    public static final String COUPON_NOT_FOUND = "优惠券不存在";
    public static final String COUPON_RECEIVED = "该优惠券已领取";
    public static final String COUPON_RECEIVE_LIMIT = "已达到该优惠券的领取上限";
    public static final String COUPON_SOLD_OUT = "优惠券已被领完";
    public static final String COUPON_EXPIRED = "优惠券已过期";
    public static final String COUPON_USED = "优惠券已使用";
    public static final String COUPON_NOT_MATCH = "订单不满足优惠券使用条件";
    public static final String COUPON_MERCHANT_NOT_MATCH = "该优惠券不能用于当前商家";
    public static final String REVIEW_EXISTS = "该订单已评价";
    public static final String REVIEW_NOT_ALLOWED = "订单完成后才能评价";
    public static final String VERIFY_CODE_ERROR = "验证码错误";
    public static final String USER_DISABLED = "账号已被禁用，请联系管理员";
    public static final String RIDER_NOT_ASSIGNED = "订单尚未分配骑手";
    public static final String PHONE_ALREADY_REGISTERED = "该手机号已注册";
    public static final String EMAIL_ALREADY_REGISTERED = "该QQ邮箱已注册";
    public static final String PHONE_NOT_REGISTERED = "该手机号未注册，请先注册";
    public static final String EMAIL_CODE_ERROR = "邮箱验证码错误或已过期";
    public static final String PASSWORD_NOT_SET = "该账号未设置密码，请使用验证码登录";
    public static final String PASSWORD_FORMAT_ERROR = "密码长度需为 6-20 位";
    public static final String EMAIL_FORMAT_ERROR = "请输入正确的QQ邮箱";
}
