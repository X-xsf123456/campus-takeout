package com.campus.controller.user;

import com.campus.constant.JwtClaimsConstant;
import com.campus.constant.MessageConstant;
import com.campus.context.BaseContext;
import com.campus.dto.UserEmailCodeLoginDTO;
import com.campus.dto.UserPasswordLoginDTO;
import com.campus.dto.UserProfileDTO;
import com.campus.dto.UserRegisterDTO;
import com.campus.dto.UserResetPasswordDTO;
import com.campus.entity.User;
import com.campus.properties.JwtProperties;
import com.campus.result.Result;
import com.campus.service.UserService;
import com.campus.utils.JwtUtil;
import com.campus.vo.UserLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * C端用户
 */
@RestController
@RequestMapping("/user/user")
@Api(tags = "C端用户相关接口")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtProperties jwtProperties;

    @Value("${campus.upload.path:./uploads}")
    private String uploadPath;

    /**
     * 手机号或QQ邮箱 + 密码登录
     */
    @PostMapping("/loginByPassword")
    @ApiOperation("用户密码登录")
    public Result<UserLoginVO> loginByPassword(@RequestBody UserPasswordLoginDTO passwordLoginDTO) {
        log.info("用户密码登录：{}", passwordLoginDTO.getAccount());
        User user = userService.loginByPassword(passwordLoginDTO);
        return Result.success(buildLoginVO(user));
    }

    /**
     * QQ邮箱 + 邮箱验证码登录
     */
    @PostMapping("/loginByEmailCode")
    @ApiOperation("用户邮箱验证码登录")
    public Result<UserLoginVO> loginByEmailCode(@RequestBody UserEmailCodeLoginDTO emailCodeLoginDTO) {
        log.info("用户邮箱验证码登录：{}", emailCodeLoginDTO.getEmail());
        User user = userService.loginByEmailCode(emailCodeLoginDTO);
        return Result.success(buildLoginVO(user));
    }

    /**
     * 注册：手机号 + QQ邮箱 + 密码
     */
    @PostMapping("/register")
    @ApiOperation("用户注册")
    public Result<UserLoginVO> register(@RequestBody UserRegisterDTO registerDTO) {
        log.info("用户注册：{} / {}", registerDTO.getPhone(), registerDTO.getEmail());
        User user = userService.register(registerDTO);
        return Result.success(buildLoginVO(user));
    }

    @PostMapping("/resetPassword")
    @ApiOperation("QQ邮箱验证码找回密码")
    public Result resetPassword(@RequestBody UserResetPasswordDTO resetPasswordDTO) {
        log.info("用户找回密码：{}", resetPasswordDTO.getEmail());
        userService.resetPassword(resetPasswordDTO);
        return Result.success();
    }

    /**
     * 发送QQ邮箱验证码
     */
    @PostMapping("/sendEmailCode")
    @ApiOperation("发送QQ邮箱验证码")
    public Result<Map<String, Object>> sendEmailCode(@RequestParam String email,
                                                     @RequestParam(defaultValue = "register") String scene) {
        return Result.success(userService.sendEmailCode(email, scene));
    }

    @PostMapping("/uploadAvatar")
    @ApiOperation("上传用户头像")
    public Result<String> uploadAvatar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择头像图片");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("头像图片不能超过 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只支持图片文件");
        }
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase(Locale.ROOT)
                : ".png";
        if (!(".jpg".equals(extension) || ".jpeg".equals(extension) || ".png".equals(extension)
                || ".webp".equals(extension) || ".gif".equals(extension))) {
            return Result.error("仅支持 jpg、png、webp、gif 格式");
        }
        try {
            File dir = new File(uploadPath);
            if (!dir.exists() && !dir.mkdirs()) {
                return Result.error(MessageConstant.UPLOAD_FAILED);
            }
            String objectName = UUID.randomUUID().toString().replace("-", "") + extension;
            file.transferTo(new File(dir, objectName).getAbsoluteFile());
            return Result.success("/upload/" + objectName);
        } catch (IOException e) {
            log.error("头像上传失败", e);
        }
        return Result.error(MessageConstant.UPLOAD_FAILED);
    }

    @GetMapping("/info")
    @ApiOperation("获取当前用户信息")
    public Result<User> info() {
        return Result.success(userService.getById(BaseContext.getCurrentId()));
    }

    @PutMapping("/profile")
    @ApiOperation("修改个人资料")
    public Result updateProfile(@RequestBody UserProfileDTO profileDTO) {
        userService.updateProfile(BaseContext.getCurrentId(), profileDTO);
        return Result.success();
    }

    private UserLoginVO buildLoginVO(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);
        return UserLoginVO.builder()
                .id(user.getId())
                .name(user.getName())
                .phone(user.getPhone())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .token(token)
                .build();
    }
}
