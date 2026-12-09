package com.dev.demo.Service.User;

import com.dev.demo.Entity.User.UserEntity;

public interface UserService {

    UserEntity findByUsernameWithProfile(String username);
}
