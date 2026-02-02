package com.hsxy.dessert.Filter;

import com.hsxy.dessert.Util.JwtUtils;
import com.hsxy.dessert.service.AppUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * JWT认证过滤器：拦截请求并完成JWT令牌校验、用户身份认证
 * 优化点：规则解耦、异常细化、扩展性提升、空值安全
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    // 路径匹配器（支持通配符，如/api/dessert/**）
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    // 放行规则配置（解耦，便于维护）
    private static final List<String> PERMIT_ALL_PATHS = Arrays.asList(
            "/photo/**", "/img/**",          // 静态资源
            "/api/login", "/login",          // 登录
            "/api/register", "/register",    // 注册
            "/api/dessert/list", "/api/dessert/releaseNew"  // 公开业务接口
    );

    @Autowired
    private AppUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        String requestMethod = request.getMethod();
        logger.info("处理请求：{} {} ", requestMethod, requestURI);

        // 1. 跨域预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(requestMethod)) {
            logger.info("跳过JWT拦截：跨域预检请求 {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        // 2. 匹配放行规则，直接放行
        if (isPermitAllPath(requestURI)) {
            logger.info("跳过JWT拦截：匹配放行规则 {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        // 3. JWT令牌校验核心逻辑
        try {
            String token = extractToken(request);
            // 3.1 无令牌：直接放行（后续Security会根据配置判断是否拒绝）
            if (token == null || token.isEmpty()) {
                logger.warn("请求{}未携带Authorization Token", requestURI);
                filterChain.doFilter(request, response);
                return;
            }

            // 3.2 校验令牌有效性
            if (!JwtUtils.validateToken(token)) {
                logger.warn("请求{}的JWT Token无效或已过期", requestURI);
                filterChain.doFilter(request, response);
                return;
            }

            // 3.3 解析用户信息并完成认证
            String username = JwtUtils.extractUsername(token);
            // 双重校验：确保Security上下文无认证信息时才处理
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = loadUserDetails(username);
                // 校验用户权限并设置认证上下文
                if (isValidUserDetails(userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities()
                    );
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    logger.info("JWT验证成功，用户{}已完成认证", username);
                }
            }
        } catch (UsernameNotFoundException e) {
            logger.error("JWT解析出的用户不存在：{}", e.getMessage());
        } catch (Exception e) {
            logger.error("JWT Token处理异常：", e);
        } finally {
            // 无论认证成功/失败，都继续过滤器链
            filterChain.doFilter(request, response);
        }
    }

    /**
     * 提取请求头中的JWT令牌（增强空值安全）
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken == null || bearerToken.isBlank()) {
            return null;
        }
        // 兼容Bearer前缀和纯token两种格式
        return bearerToken.startsWith("Bearer ")
                ? bearerToken.substring(7).trim()
                : bearerToken.trim();
    }

    /**
     * 判断请求路径是否匹配放行规则（支持通配符）
     */
    private boolean isPermitAllPath(String requestURI) {
        return PERMIT_ALL_PATHS.stream()
                .anyMatch(path -> PATH_MATCHER.match(path, requestURI));
    }

    /**
     * 加载用户信息（封装，便于扩展）
     */
    private UserDetails loadUserDetails(String username) {
        try {
            return userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            logger.error("根据用户名{}加载用户信息失败：{}", username, e.getMessage());
            throw e; // 抛出异常，上层统一处理
        }
    }

    /**
     * 校验UserDetails有效性（封装，便于扩展）
     */
    private boolean isValidUserDetails(UserDetails userDetails) {
        return userDetails != null
                && userDetails.getAuthorities() != null
                && !userDetails.getAuthorities().isEmpty();
    }
}