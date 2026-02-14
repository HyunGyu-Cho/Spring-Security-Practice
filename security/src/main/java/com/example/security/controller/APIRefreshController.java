package com.example.security.controller;

import com.example.security.util.CustomJwtException;
import com.example.security.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Log4j2
public class APIRefreshController {
    @RequestMapping("/api/member/refresh")
    public Map<String, Object> refresh(@RequestHeader("Authorization") String authHeader, String refreshToken) {
        //Refresh Token 자체가 없으면
        if(refreshToken==null) {
            throw new CustomJwtException("NULL_REFRESH");
        }
        
        //Authorization객체가 없거나, Bearer가 아니면
        if(authHeader==null || authHeader.length()<7) {
            throw new CustomJwtException("INVALID_STRING");
        }
        
        //Access토큰이 만료되지 않았다면
        String accessToken = authHeader.substring(7);
        if(checkExpiredToken(accessToken)==false) {
            return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
        }
        
        //Refresh토큰 검증과정(Access토큰이 만료된 상황에서만 실행)
        Map<String, Object> claims = JwtUtil.validateToken(refreshToken);
        log.info("refresh ... claims: " + claims);

        String newAccessToken = JwtUtil.generateToken(claims, 10);
        String newRefreshToken = checkTime((Integer)claims.get("exp"))==true?
                JwtUtil.generateToken(claims, 60*24) :
                refreshToken;

        return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
    }

    private boolean checkTime(Integer exp) {
        Date expDate = new Date( (long) exp*1000);
        long gap = expDate.getTime() - System.currentTimeMillis();

        long leftMin = gap / (1000*60);

        return leftMin < 60;
    }

    private boolean checkExpiredToken(String token) {
        try {
            JwtUtil.validateToken(token);
        } catch(CustomJwtException e) {
            return e.getMessage().equals("Expired");
        }
        return false;
    }
}
