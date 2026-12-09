package com.dev.demo.Service.User;

import com.dev.demo.DTO.User.UserProfileQueryDTO;

public interface JdbcUserService {

    UserProfileQueryDTO findUserWithProfile(String username);
}
