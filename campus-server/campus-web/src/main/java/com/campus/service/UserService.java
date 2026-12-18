package com.campus.service;

import com.campus.dto.UserEmailCodeLoginDTO;
import com.campus.dto.UserPageQueryDTO;
import com.campus.dto.UserPasswordLoginDTO;
import com.campus.dto.UserProfileDTO;
import com.campus.dto.UserRegisterDTO;
import com.campus.dto.UserResetPasswordDTO;
import com.campus.entity.User;
import com.campus.result.PageResult;

import java.util.List;
import java.util.Map;

public interface UserService {

    /**
     * 手机号或QQ邮箱 + 密码登录
     */
    User loginByPassword(UserPasswordLoginDTO passwordLoginDTO);

    /**
     * QQ邮箱 + 邮箱验证码登录
     */
    User loginByEmailCode(UserEmailCodeLoginDTO emailCodeLoginDTO);

    /**
     * 注册：手机号 + QQ邮箱 + 密码
     */
    User register(UserRegisterDTO registerDTO);

    /**
     * 发送QQ邮箱验证码；scene=register 注册，scene=login 登录，scene=reset 找回密码
     */
    Map<String, Object> sendEmailCode(String email, String scene);

    /**
     * QQ邮箱验证码找回密码
     */
    void resetPassword(UserResetPasswordDTO resetPasswordDTO);

    User getById(Long id);

    void updateProfile(Long id, UserProfileDTO profileDTO);

    PageResult pageQuery(UserPageQueryDTO queryDTO);

    void updateStatus(Long id, Integer status);

    void deleteUser(Long id);

    void deleteUsers(List<Long> ids);
}
