package com.family.order.common;

import cn.hutool.core.util.RandomUtil;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TokenUtil {

    private static final Map<String, Long> TOKEN_STORE = new ConcurrentHashMap<>();
    private static final Map<Long, String> USER_TOKEN = new ConcurrentHashMap<>();

    public static String generate(Long userId) {
        String old = USER_TOKEN.get(userId);
        if (old != null) {
            TOKEN_STORE.remove(old);
        }
        String token = RandomUtil.randomString(32);
        TOKEN_STORE.put(token, userId);
        USER_TOKEN.put(userId, token);
        return token;
    }

    public static Long getUserId(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        return TOKEN_STORE.get(token);
    }
}
