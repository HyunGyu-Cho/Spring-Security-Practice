package com.example.security.controller.advice;

import com.example.security.util.CustomJwtException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class CustomControllerAdvice {
    //이 예외만 잡는 어노테이션
    @ExceptionHandler(CustomJwtException.class)
    protected ResponseEntity<?> handleJWTExcption(CustomJwtException e) {
        String msg = e.getMessage();

        return ResponseEntity.ok().body(Map.of("error", msg));
        //만약 e.getMessage() 가 Expired 이면
        /*{
            "error": "Expired"
           } 로 JSON응답
     */
    }
}
