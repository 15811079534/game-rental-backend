package com.rental.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rental.backend.dto.AuthDto;
import com.rental.backend.dto.UserDto;
import com.rental.backend.entity.User;
import com.rental.backend.exception.BusinessException;
import com.rental.backend.mapper.UserMapper;
import com.rental.backend.service.UserService;
import com.rental.backend.utils.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户服务实现
 */
@Service
@Transactional(readOnly = true)
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(JwtUtils jwtUtils, PasswordEncoder passwordEncoder) {
        this.jwtUtils = jwtUtils;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AuthDto.LoginResponse login(AuthDto.LoginRequest request) {
        log.debug("用户登录: username={}", request.getUsername());

        User user = this.getOne(new QueryWrapper<User>().eq("username", request.getUsername()));

        if (user == null) {
            log.warn("用户不存在: username={}", request.getUsername());
            throw new BusinessException(401, "用户名或密码错误");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("密码错误: username={}", request.getUsername());
            throw new BusinessException(401, "用户名或密码错误");
        }

        String token = jwtUtils.generaterunTokenType(user.getId(), user.getUsername(), user.getRole());
        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());
        return new AuthDto.LoginResponse(token, user.getId(), user.getNickname(), user.getRole());
    }

    @Override
    @Transactional
    public User register(AuthDto.RegisterRequest request) {
        log.debug("用户注册: username={}", request.getUsername());

        User existing = this.getOne(new QueryWrapper<User>().eq("username", request.getUsername()));
        if (existing != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() != null ? request.getNickname() : "用户_" + System.currentTimeMillis());
        user.setRole(request.getRole() != null ? request.getRole() : "USER");
        user.setType("BOTH");
        user.setBalance(BigDecimal.ZERO);
        user.setIsVerified(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        this.save(user);
        log.info("用户注册成功: userId={}, username={}", user.getId(), user.getUsername());
        return user;
    }

    @Override
    @Transactional
    public void verify(AuthDto.VerifyRequest request) {
        log.debug("用户实名认证: userId={}", request.getUserId());

        User user = this.getById(request.getUserId());
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        user.setRealName(request.getRealName());
        user.setIdCard(request.getIdCard());
        user.setIsVerified(true);
        user.setUpdatedAt(LocalDateTime.now());
        this.updateById(user);

        log.info("用户实名认证成功: userId={}", request.getUserId());
    }

    @Override
    @Transactional
    public void updatePassword(Long userId, UserDto.PasswordUpdateRequest request) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException(400, "当前密码错误");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        this.updateById(user);
    }

    @Override
    @Transactional
    public void bindPhone(Long userId, String phone) {
        if (!StringUtils.hasText(phone)) {
            throw new BusinessException(400, "手机号不能为空");
        }

        User existing = this.getOne(new QueryWrapper<User>().eq("phone", phone));
        if (existing != null && !existing.getId().equals(userId)) {
            throw new BusinessException(400, "手机号已被绑定");
        }

        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        user.setPhone(phone);
        user.setUpdatedAt(LocalDateTime.now());
        this.updateById(user);
    }
}
