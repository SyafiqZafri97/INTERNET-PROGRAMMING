package com.unimindwell.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerateBcrypt {

    public static void main(String[] args) {
        String plain = "admin123";
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            plain = args[0];
        }

        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        String hash = enc.encode(plain);
        System.out.println(hash);
    }

}
