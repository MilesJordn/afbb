package com.example.demo.service;

import java.io.InputStream;
import java.security.MessageDigest;

public class HashUtils {
    public static String sha256(InputStream is) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] buf = new byte[8192];
        int r;
        while ((r = is.read(buf)) != -1) {
            md.update(buf, 0, r);
        }
        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b: digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
