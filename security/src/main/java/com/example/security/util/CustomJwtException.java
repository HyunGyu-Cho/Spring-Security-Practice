package com.example.security.util;

public class CustomJwtException extends RuntimeException{

    public CustomJwtException(String msg) {
        super(msg);
    }
}
