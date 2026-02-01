package com.rental.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.rental.backend.dto.AuthDto;
import com.rental.backend.dto.UserDto;
import com.rental.backend.entity.User;

public interface UserService extends IService<User> {
    AuthDto.LoginResponse login(AuthDto.LoginRequest request);

    User register(AuthDto.RegisterRequest request);

    void verify(AuthDto.VerifyRequest request);

    void updatePassword(Long userId, UserDto.PasswordUpdateRequest request);

    void bindPhone(Long userId, String phone);
}
