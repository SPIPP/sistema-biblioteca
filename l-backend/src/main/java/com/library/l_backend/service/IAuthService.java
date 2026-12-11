package com.library.l_backend.service;

import com.library.l_backend.dto.request.LoginRequestDTO;
import com.library.l_backend.dto.response.AuthResponseDTO;

public interface IAuthService {

    AuthResponseDTO login(LoginRequestDTO request);
    void logout(String username);
}
