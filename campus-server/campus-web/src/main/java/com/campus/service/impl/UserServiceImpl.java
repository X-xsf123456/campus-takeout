package com.campus.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.campus.constant.MessageConstant;
import com.campus.dto.UserEmailCodeLoginDTO;
import com.campus.dto.UserPageQueryDTO;
import com.campus.dto.UserPasswordLoginDTO;
import com.campus.dto.UserProfileDTO;
import com.campus.dto.UserRegisterDTO;
import com.campus.dto.UserResetPasswordDTO;
import com.campus.entity.User;
import com.campus.exception.BaseException;
import com.campus.exception.LoginFailedException;
import com.campus.mapper.UserMapper;
import com.campus.result.PageResult;
import com.campus.service.MailService;
import com.campus.service.PasswordService;
import com.campus.service.UserService;
import com.campus.service.VerificationCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private static final String PHONE_REGEX = "^1\\d{10}$";
    private static final String EMAIL_REGEX = "^[1-9]\\d{4,11}@(qq|vip\\.qq)\\.com$";

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private VerificationCodeService verificationCodeService;
    @Autowired
    private MailService mailService;
    @Autowired
    private PasswordService passwordService;

    @Override
    public User loginByPassword(UserPasswordLoginDTO passwordLoginDTO) {
        String account = trim(passwordLoginDTO.getAccount());
        String password = passwordLoginDTO.getPassword();
        if (account.isEmpty() || password == null || password.isEmpty()) {
            throw new LoginFailedException("请输入账号和密码");
        }
        if (account.contains("@")) {
            account = account.toLowerCase();
        }

        User user = userMapper.getByAccount(account);
        if (user == null) {
            throw new LoginFailedException(MessageConstant.ACCOUNT_NOT_FOUND + "，请先注册");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new LoginFailedException(MessageConstant.PASSWORD_NOT_SET);
        }
        if (!passwordService.matches(password, user.getPassword())) {
            throw new LoginFailedException(MessageConstant.PASSWORD_ERROR);
        }
        // 历史 MD5 密码登录成功后自动升级为 BCrypt
        if (passwordService.isLegacyMd5(user.getPassword())) {
            String encoded = passwordService.encode(password);
            userMapper.update(User.builder().id(user.getId()).password(encoded).build());
            user.setPassword(encoded);
        }
        checkStatus(user);
        return user;
    }

    @Override
    public User loginByEmailCode(UserEmailCodeLoginDTO emailCodeLoginDTO) {
        String email = trim(emailCodeLoginDTO.getEmail()).toLowerCase();
        String code = trim(emailCodeLoginDTO.getCode());
        if (!email.matches(EMAIL_REGEX)) {
            throw new LoginFailedException(MessageConstant.EMAIL_FORMAT_ERROR);
        }
        boolean codeOk = verificationCodeService.verify("email:login", email, code);
        if (!codeOk) {
            throw new LoginFailedException(MessageConstant.VERIFY_CODE_ERROR);
        }
        User user = userMapper.getByEmail(email);
        if (user == null) {
            throw new LoginFailedException("该QQ邮箱未注册，请先注册");
        }
        checkStatus(user);
        return user;
    }

    @Override
    @Transactional
    public User register(UserRegisterDTO registerDTO) {
        String phone = trim(registerDTO.getPhone());
        String email = trim(registerDTO.getEmail()).toLowerCase();
        String password = registerDTO.getPassword();

        if (!phone.matches(PHONE_REGEX)) {
            throw new LoginFailedException("请输入正确的手机号");
        }
        if (!email.matches(EMAIL_REGEX)) {
            throw new LoginFailedException(MessageConstant.EMAIL_FORMAT_ERROR);
        }
        if (password == null || password.length() < 6 || password.length() > 20) {
            throw new LoginFailedException(MessageConstant.PASSWORD_FORMAT_ERROR);
        }
        if (!password.equals(registerDTO.getConfirmPassword())) {
            throw new LoginFailedException("两次输入的密码不一致");
        }
        if (userMapper.getByPhone(phone) != null) {
            throw new LoginFailedException(MessageConstant.PHONE_ALREADY_REGISTERED);
        }
        if (userMapper.getByEmail(email) != null) {
            throw new LoginFailedException(MessageConstant.EMAIL_ALREADY_REGISTERED);
        }
        if (!verificationCodeService.verify("email:register", email, registerDTO.getEmailCode())) {
            throw new LoginFailedException(MessageConstant.EMAIL_CODE_ERROR);
        }

        String name = trim(registerDTO.getName());
        String sex = trim(registerDTO.getSex());
        String college = trim(registerDTO.getCollege());
        if (name.isEmpty()) {
            throw new LoginFailedException("请输入姓名");
        }
        if (!"0".equals(sex) && !"1".equals(sex)) {
            throw new LoginFailedException("请选择性别");
        }
        if (college.isEmpty()) {
            throw new LoginFailedException("请输入学院");
        }
        User user = User.builder()
                .phone(phone)
                .email(email)
                .password(passwordService.encode(password))
                .name(name)
                .sex(sex)
                .college(college)
                .school("广西大学")
                .status(1)
                .createTime(LocalDateTime.now())
                .build();
        userMapper.insert(user);
        log.info("新用户注册成功：{} / {}", phone, email);
        return user;
    }

    @Override
    public Map<String, Object> sendEmailCode(String email, String scene) {
        String address = trim(email).toLowerCase();
        if (!address.matches(EMAIL_REGEX)) {
            throw new LoginFailedException(MessageConstant.EMAIL_FORMAT_ERROR);
        }
        boolean login = "login".equalsIgnoreCase(scene);
        boolean reset = "reset".equalsIgnoreCase(scene);
        User exists = userMapper.getByEmail(address);
        if ((login || reset) && exists == null) {
            throw new LoginFailedException(reset ? "该QQ邮箱未注册，请检查后重试" : "该QQ邮箱未注册，请先注册");
        }
        if (!login && !reset && exists != null) {
            throw new LoginFailedException(MessageConstant.EMAIL_ALREADY_REGISTERED);
        }

        String key = reset ? "email:reset" : (login ? "email:login" : "email:register");
        String code = verificationCodeService.issue(key, address);
        if (!mailService.isConfigured()) {
            throw new LoginFailedException("邮箱服务未配置，请联系管理员");
        }
        try {
            mailService.sendCode(address, code, scene);
        } catch (Exception e) {
            log.warn("QQ邮箱发送失败：{}", e.getMessage());
            throw new LoginFailedException("验证码发送失败，请稍后重试或更换QQ邮箱");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "验证码已发送至你的QQ邮箱，请查收");
        return result;
    }

    @Override
    public void resetPassword(UserResetPasswordDTO resetPasswordDTO) {
        String address = trim(resetPasswordDTO.getEmail()).toLowerCase();
        if (!address.matches(EMAIL_REGEX)) {
            throw new BaseException(MessageConstant.EMAIL_FORMAT_ERROR);
        }
        User user = userMapper.getByEmail(address);
        if (user == null) {
            throw new BaseException("该QQ邮箱未注册，请检查后重试");
        }
        String password = resetPasswordDTO.getPassword();
        if (password == null || password.length() < 6) {
            throw new BaseException("新密码不能少于 6 位");
        }
        if (!password.equals(resetPasswordDTO.getConfirmPassword())) {
            throw new BaseException("两次输入的密码不一致");
        }
        if (!verificationCodeService.verify("email:reset", address, resetPasswordDTO.getCode())) {
            throw new BaseException("验证码错误或已过期，请重新获取");
        }
        User update = User.builder()
                .id(user.getId())
                .password(passwordService.encode(password))
                .build();
        userMapper.update(update);
        log.info("用户通过QQ邮箱重置密码成功，userId={}", user.getId());
    }

    @Override
    public User getById(Long id) {
        return userMapper.getById(id);
    }

    @Override
    public void updateProfile(Long id, UserProfileDTO profileDTO) {
        String email = profileDTO.getEmail() == null ? null : profileDTO.getEmail().trim();
        if (email != null && email.isEmpty()) {
            email = null;
        }
        if (email != null) {
            User emailOwner = userMapper.getByEmail(email);
            if (emailOwner != null && !emailOwner.getId().equals(id)) {
                throw new BaseException("该邮箱已被其他账号使用");
            }
        }
        User user = User.builder()
                .id(id)
                .name(profileDTO.getName())
                .email(email)
                .sex(profileDTO.getSex())
                .avatar(profileDTO.getAvatar())
                .school(profileDTO.getSchool())
                .college(profileDTO.getCollege())
                .build();
        userMapper.update(user);
    }

    @Override
    public PageResult pageQuery(UserPageQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());
        Page<User> page = userMapper.pageQuery(queryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        User user = User.builder().id(id).status(status).build();
        userMapper.update(user);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userMapper.getById(id);
        if (user == null || Integer.valueOf(1).equals(user.getDeleted())) {
            throw new BaseException("用户不存在");
        }
        // 物理删除，释放手机号和QQ邮箱，避免再次注册时提示已被使用
        userMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteUsers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BaseException("请选择要删除的用户");
        }
        for (Long id : ids) {
            deleteUser(id);
        }
    }

    private void checkStatus(User user) {
        if (Integer.valueOf(1).equals(user.getDeleted())) {
            throw new LoginFailedException("账号不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new LoginFailedException(MessageConstant.USER_DISABLED);
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
