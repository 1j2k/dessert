package com.hsxy.dessert.controller;

import com.hsxy.dessert.Util.JwtUtils;
import com.hsxy.dessert.security.AppUserDetails;
import com.hsxy.dessert.Util.Result;
import com.hsxy.dessert.service.AppUserDetailsService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/api") // 所有接口前缀为 /api
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private AppUserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder; // 新增：注入密码编码器

    /**
     * 登录接口
     * POST /api/login
     */
    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest request) {
        try {
            Authentication authenticate = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            AppUserDetails userDetails = (AppUserDetails) authenticate.getPrincipal();

            // 1. 构建 JWT claims
            Map<String, Object> claims = new HashMap<>();
            claims.put("id", userDetails.getId());
            claims.put("authorities", userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList());

            // 2. 生成 Token
            String token = JwtUtils.generateToken(userDetails.getUsername(), claims);

            // 3. 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", Map.of(
                    "id", userDetails.getId(),
                    "username", userDetails.getUsername(),
                    "roles", userDetails.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .map(auth -> auth.replace("ROLE_", "").toLowerCase())
                            .toList()
            ));

            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("用户名或密码错误");
        }
    }

    /**
     * 注册接口（完整实现）
     * POST /api/register
     */
    @PostMapping("/register")
    public Result register(@RequestBody RegisterRequest request) {
        try {
            // 1. 参数校验
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return Result.error("密码不能为空");
            }

            // 2. 检查用户名是否已存在
            boolean exists = userDetailsService.existsByUsername(request.getUsername());
            if (exists) {
                return Result.error("用户名已存在，请更换");
            }

            // 3. 密码加密 + 执行注册
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            boolean success = userDetailsService.registerUser(request.getUsername(), encodedPassword);

            if (success) {
                return Result.success("注册成功，请登录");
            } else {
                return Result.error("注册失败，请稍后重试");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("服务器异常，注册失败");
        }
    }

    // DTO：登录请求体
    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }

    // DTO：注册请求体（可扩展手机号/邮箱等字段）
    @Data
    public static class RegisterRequest {
        private String username;
        private String password;
    }
}