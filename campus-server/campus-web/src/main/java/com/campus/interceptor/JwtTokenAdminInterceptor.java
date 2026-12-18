package com.campus.interceptor;

import com.campus.annotation.RequireRole;
import com.campus.constant.JwtClaimsConstant;
import com.campus.constant.RoleConstant;
import com.campus.context.BaseContext;
import com.campus.entity.Employee;
import com.campus.mapper.EmployeeMapper;
import com.campus.mapper.MerchantMapper;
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
import java.util.Arrays;

/**
 * 管理端 JWT 校验 + 角色权限校验
 */
@Component
@Slf4j
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private EmployeeMapper employeeMapper;
    @Autowired
    private MerchantMapper merchantMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String token = request.getHeader(jwtProperties.getAdminTokenName());

        try {
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);
            Long empId = Long.valueOf(claims.get(JwtClaimsConstant.EMP_ID).toString());

            // 每次请求校验账号当前状态：删除、禁用、所属商家删除后，旧 Token 立即失效
            Employee employee = employeeMapper.getById(empId);
            if (employee == null
                    || Integer.valueOf(1).equals(employee.getDeleted())
                    || Integer.valueOf(0).equals(employee.getStatus())) {
                response.setStatus(401);
                return false;
            }

            Integer role = employee.getRole() == null ? 1 : employee.getRole();
            Long merchantId = employee.getMerchantId();
            if (RoleConstant.isMerchant(role)
                    && (merchantId == null || merchantMapper.getById(merchantId) == null)) {
                response.setStatus(401);
                return false;
            }

            BaseContext.setCurrentId(empId);
            BaseContext.setRole(role);
            BaseContext.setMerchantId(merchantId);

            HandlerMethod handlerMethod = (HandlerMethod) handler;
            RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
            if (requireRole == null) {
                requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
            }
            if (requireRole != null) {
                boolean allowed = Arrays.stream(requireRole.value()).anyMatch(r -> r == role);
                if (!allowed) {
                    log.warn("角色 {} 无权访问 {}", role, request.getRequestURI());
                    response.setStatus(403);
                    return false;
                }
            }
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
