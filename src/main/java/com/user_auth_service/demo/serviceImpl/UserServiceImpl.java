package com.user_auth_service.demo.serviceImpl;

import com.user_auth_service.demo.model.User;
import com.user_auth_service.demo.repository.UserRepository;
import com.user_auth_service.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private static final String PASSWORD_REGEX =
            "^(?=.*[A-Z])(?=.*[!@#$%^&()_+\\-={}\\[\\]:;\"'<>,.?/]).{8,}$";

    @Override
    public User registerUser(User user) {

        // block duplicate user
        if (userRepository.findByEmail(user.getEmail()) != null) {
            return null;
        }

        // 🔐 HASH PASSWORD
        String encryptedPassword =
                passwordEncoder.encode(user.getPassword());

        user.setPassword(encryptedPassword);

        return userRepository.save(user);
    }

    @Override
    public User loginUser(String email, String password) {

        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("USER_NOT_FOUND");
        }
        // 🔑 MATCH RAW vs HASH
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("INVALID_PASSWORD");
        }
        return user;
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}



