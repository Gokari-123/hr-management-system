package com.hrms.HrManagementSystem.Services;


import com.hrms.HrManagementSystem.Dto.Request.LoginRequest;
import com.hrms.HrManagementSystem.Dto.Response.JwtResponse;

public interface AuthService {
    JwtResponse login(LoginRequest loginRequest);
    JwtResponse refreshToken(String refreshToken);
}