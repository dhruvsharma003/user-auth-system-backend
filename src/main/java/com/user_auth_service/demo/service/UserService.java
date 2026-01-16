package com.user_auth_service.demo.service;

import com.user_auth_service.demo.model.User;

public interface UserService {

    User registerUser(User user);

    User loginUser(String email, String password);

    User getUserByEmail(String email);
}


