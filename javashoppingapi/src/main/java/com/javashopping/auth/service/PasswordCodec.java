package com.javashopping.auth.service;

public interface PasswordCodec {

    String generateSalt();

    String encode(String rawPassword, String salt);

    boolean matches(String rawPassword, String salt, String encodedPassword);
}
