package com.school.mgmt.service;

import com.school.mgmt.dto.request.ChangePasswordRequest;
import com.school.mgmt.dto.request.LoginRequest;
import com.school.mgmt.dto.response.LoginResponse;
import com.school.mgmt.dto.response.UserInfoResponse;

public interface AuthService {

    LoginResponse login(LoginRequest req);

    void logout(String token);

    UserInfoResponse getCurrentUserInfo();

    void changePassword(ChangePasswordRequest req, String token);
}
