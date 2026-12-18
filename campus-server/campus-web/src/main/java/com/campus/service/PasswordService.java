package com.campus.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * 密码加密与校验。
 * 新密码统一使用 BCrypt；历史 MD5 密码在登录成功时自动升级。
 */
@Service
public class PasswordService {

    private static final Pattern BCRYPT_PATTERN =
            Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
    private static final Pattern MD5_PATTERN =
            Pattern.compile("^[a-fA-F0-9]{32}$");

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (BCRYPT_PATTERN.matcher(storedPassword).matches()) {
            return encoder.matches(rawPassword, storedPassword);
        }
        if (MD5_PATTERN.matcher(storedPassword).matches()) {
            String md5 = DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8));
            return md5.equalsIgnoreCase(storedPassword);
        }
        return false;
    }

    public boolean isLegacyMd5(String storedPassword) {
        return storedPassword != null && MD5_PATTERN.matcher(storedPassword).matches();
    }
}
