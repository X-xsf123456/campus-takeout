package com.campus.constant;

/**
 * 员工角色常量（int 常量便于用于注解）
 */
public class RoleConstant {

    /** 系统管理员：拥有全部权限 */
    public static final int ADMIN = 1;

    /** 商家：只能管理自己商家的菜品、套餐、订单、评价 */
    public static final int MERCHANT = 2;

    /** 配送员：只能查看待配送订单并更新配送状态 */
    public static final int RIDER = 3;

    public static boolean isAdmin(Integer role) {
        return role != null && role == ADMIN;
    }

    public static boolean isMerchant(Integer role) {
        return role != null && role == MERCHANT;
    }

    public static boolean isRider(Integer role) {
        return role != null && role == RIDER;
    }
}
