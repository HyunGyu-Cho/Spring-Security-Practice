package com.example.security.filter;

import com.example.security.dto.MemberDTO;
import com.example.security.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Log4j2
public class JWTCheckFilter  extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        if(request.getMethod().equals("OPTIONS")) { return true;} //Preflight 요청에 대해서는 검사X

        String path = request.getRequestURI();
        log.info("check uri.................."+path);
        if(path.startsWith("/api/member/")) { return true;}

        if(path.startsWith("/api/products/view/")) { return true;}

        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        log.info("---------------JWTCheckFIlter----------------");
        String authHeaderStr = request.getHeader("Authorization");

        if (authHeaderStr == null || !authHeaderStr.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String accessToken = authHeaderStr.substring(7);
            Map<String, Object> claims = JwtUtil.validateToken(accessToken);
            log.info("JWT claims: " + claims);

            String email = (String) claims.get("email");
            String password = (String) claims.get("password");
            String nickname = (String) claims.get("nickname");
            Boolean social = (Boolean) claims.get("social");
            List<String> roleNames = (List<String>) claims.get("roleNames");

            MemberDTO memberDTO = new MemberDTO(email, password, nickname, social, roleNames);
            log.info("----------------------------------");
            log.info(memberDTO);

            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(memberDTO,
                    password, memberDTO.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);

            filterChain.doFilter(request, response);

        } catch(Exception e) {
            log.error("JWT Check Error...........");
            log.error(e.getMessage());

            ObjectMapper om = new ObjectMapper();
            response.setStatus(401);
            response.setContentType("application/json; charset=UTF-8");
            om.writeValue(response.getWriter(), Map.of("error", "JWTCheckError"));
        }


    }
}
