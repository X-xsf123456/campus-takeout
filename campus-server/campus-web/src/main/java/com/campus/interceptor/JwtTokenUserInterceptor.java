package com.campus.interceptor;

import com.campus.constant.JwtClaimsConstant;
import com.campus.context.BaseContext;
import com.campus.entity.User;
import com.campus.mapper.UserMapper;
import com.campus.properties.JwtProperties;
import com.campus.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 用户端 JWT 校验
 */
@Component
@Slf4j
public class JwtTokenUserInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String token = request.getHeader(jwtProperties.getUserTokenName());

        try {
            Claims claims = JwtUtil.parseJWT(jwtProperties.getUserSecretKey(), token);
            Long userId = Long.valueOf(claims.get(JwtClaimsConstant.USER_ID).toString());

            // 每次请求校验账号当前状态：删除或禁用后，旧 Token 立即失效
            User user = userMapper.getById(userId);
            if (user == null
                    || Integer.valueOf(1).equals(user.getDeleted())
                    || Integer.valueOf(0).equals(user.getStatus())) {
                response.setStatus(401);
                return false;
            }

            BaseContext.setCurrentId(userId);
            BaseContext.setRole(null);
            BaseContext.setMerchantId(null);
            return true;
        } catch (Exception ex) {
            response.setStatus(401);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        BaseContext.clear();
    }
}
