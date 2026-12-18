package com.campus.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String username;

    private String name;

    private String password;

    private String phone;

    private String sex;

    private String idNumber;

    //头像
    private String avatar;

    //角色 1管理员 2商家 3配送员
    private Integer role;

    //所属商家(商家角色使用)
    private Long merchantId;

    //商家名称(非数据库字段，列表展示用)
    private String merchantName;

    private Integer status;

    // 软删除 0正常 1已删除
    private Integer deleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Long createUser;

    private Long updateUser;

}
