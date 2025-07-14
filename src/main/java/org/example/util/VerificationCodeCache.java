package org.example.util;

import org.example.server.model.CodeEntry;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VerificationCodeCache {
    private static final long EXPIRE_MILLIS = 5 * 60 * 1000; // 5分钟
    private static final Map<String, CodeEntry> codeMap = new ConcurrentHashMap<>();

    // 存入验证码
    public static void putCode(String username, String code) {
        long expireTime = System.currentTimeMillis() + EXPIRE_MILLIS;
        codeMap.put(username, new CodeEntry(code, expireTime));
    }

    // 获取验证码（如果没过期）
    public static String getCode(String username) {
        CodeEntry entry = codeMap.get(username);
        if (entry == null || entry.isExpired()) {
            codeMap.remove(username); // 及时清理
            return null;
        }
        return entry.getCode();
    }

    // 验证验证码
    public static boolean verify(String username, String inputCode) {
        String realCode = getCode(username);
        return realCode != null && realCode.equals(inputCode);
    }

    // 移除验证码
    public static void removeCode(String username) {
        codeMap.remove(username);
    }
}
