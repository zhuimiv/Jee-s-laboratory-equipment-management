package com.labequipment.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * BCrypt password helper
 */
public class BCryptUtil {

    // 生成 BCrypt 哈希（工作因子 10，兼顾安全与性能）
    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
    }

    // 验证明文密码是否与存储的 BCrypt 哈希匹配
    public static boolean verify(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) return false;
        try {
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (Exception e) {
            return false;
        }
    }
}
