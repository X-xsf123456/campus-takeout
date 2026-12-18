package com.campus.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 注册/登录验证码：手机号使用伪验证码，邮箱验证码随机生成。
 * 演示项目使用内存存储，重启后失效；生产环境可替换为 Redis。
 */
@Service
public class VerificationCodeService {

    private static final long TTL_MILLIS = 5 * 60 * 1000L;

    private static class Entry {
        private final String code;
        private final long expireAt;

        private Entry(String code, long expireAt) {
            this.code = code;
            this.expireAt = expireAt;
        }
    }

    private final Map<String, Entry> codes = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public void save(String scene, String target, String code) {
        codes.put(key(scene, target), new Entry(code, System.currentTimeMillis() + TTL_MILLIS));
    }

    public String issue(String scene, String target) {
        String code = String.format("%06d", random.nextInt(1000000));
        save(scene, target, code);
        return code;
    }

    public boolean verify(String scene, String target, String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        String key = key(scene, target);
        Entry entry = codes.get(key);
        if (entry == null || entry.expireAt < System.currentTimeMillis()) {
            codes.remove(key);
            return false;
        }
        if (!entry.code.equals(code.trim())) {
            return false;
        }
        codes.remove(key);
        return true;
    }

    private String key(String scene, String target) {
        return scene + ":" + target;
    }
}
