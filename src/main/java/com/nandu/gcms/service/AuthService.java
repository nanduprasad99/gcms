package com.nandu.gcms.service;

import com.nandu.gcms.dto.request.AuthRequest;
import com.nandu.gcms.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse login(AuthRequest request);
}