package com.hsxy.dessert.service;

import com.hsxy.dessert.security.AppGrantedAuthority;
import com.hsxy.dessert.security.AppUserDetails;
import com.hsxy.dessert.mapper.AppUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AppUserDetailsService implements UserDetailsService {
    // 新增日志（替代System.out）
    private static final Logger logger = LoggerFactory.getLogger(AppUserDetailsService.class);

    @Autowired
    private AppUserMapper appUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.info("开始加载用户信息，用户名：{}", username);

        // 1. 空值校验
        if (username == null || username.trim().isEmpty()) {
            logger.error("用户名不能为空");
            throw new UsernameNotFoundException("用户名为空");
        }

        // 2. 查询用户
        AppUserDetails user = appUserMapper.selectUserByUsername(username);
        if (user == null) {
            logger.error("数据库中未找到用户：{}", username);
            throw new UsernameNotFoundException("用户不存在");
        }

        logger.info("成功查询用户，ID：{}，状态：{}", user.getId(), user.isActive() ? "启用" : "禁用");

        // 3. 查询用户权限
        List<AppGrantedAuthority> authorities = appUserMapper.selectUserAuthorities(user.getId());
        user.setAuthorities(authorities);
        logger.info("用户{}的权限列表：{}", username, authorities);

        return user;
    }

    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return true-已存在 false-不存在
     */
    public boolean existsByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            logger.warn("尝试注册空用户名，直接返回已存在");
            return true;
        }
        Integer count = appUserMapper.countByUsername(username);
        boolean exists = count != null && count > 0;
        logger.info("用户名{}存在性检查：{}", username, exists ? "已存在" : "不存在");
        return exists;
    }

    @Transactional(rollbackFor = Exception.class) // 新增事务，异常时回滚
    public boolean registerUser(String username, String encodedPassword) {
        try {
            logger.info("开始注册用户：{}", username);

            // 1. 构建用户对象（active=1 启用）
            AppUserDetails newUser = new AppUserDetails();
            newUser.setUsername(username);
            newUser.setPassword(encodedPassword);
            newUser.setActive(1==1);

            // 2. 插入用户主表
            int userRows = appUserMapper.register(newUser);
            if (userRows <= 0) {
                logger.error("用户{}插入t_user表失败", username);
                return false;
            }
            logger.info("用户{}插入t_user表成功，自增ID：{}", username, newUser.getId());

            // 3. 分配默认角色（★ 请根据实际t_role表调整roleId！★）
            Integer userId = newUser.getId();
            if (userId == null) {
                logger.error("用户{}插入后未获取到自增ID", username);
                return false;
            }
            // 【关键】roleId=2 改为你t_role表中"普通用户"的实际ID（比如1/2/3）
            int roleId = 2;
            int roleRows = appUserMapper.addRole(userId, roleId);
            if (roleRows <= 0) {
                logger.error("用户{}分配角色{}失败", username, roleId);
                return false;
            }
            logger.info("用户{}分配角色{}成功", username, roleId);

            return true;
        } catch (Exception e) {
            logger.error("用户{}注册失败，异常信息：", username, e);
            return false;
        }
    }
}