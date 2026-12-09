package com.dev.demo.Service.Auth;

import java.util.Map;

public interface AuthService {

    Map<String, Object> register(String username, String email, String password);

    Map<String, Object> login(String username, String password, String email);
}
