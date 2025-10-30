package com.example.photovideosharingplatform.platform.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    public static boolean checkPassword(String plainPassword, String storedHash) {
        if (storedHash == null || !storedHash.startsWith("$2a$")) {
            // Handle cases where the hash is invalid
            return false;
        }
        return BCrypt.checkpw(plainPassword, storedHash);
    }
}