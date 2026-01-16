package com.user_auth_service.demo.controller;

import com.user_auth_service.demo.model.User;
import com.user_auth_service.demo.service.ExcelService;
import com.user_auth_service.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;
    @Autowired
    private ExcelService excelService;

    String uae="User already exists";

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        try {
            User savedUser = userService.registerUser(user);

            if (savedUser == null) {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(uae);
            }

            return ResponseEntity.ok(savedUser);

        } catch (IllegalArgumentException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        try {
            User loggedInUser =
                    userService.loginUser(user.getEmail(), user.getPassword());

            return ResponseEntity.ok(loggedInUser);

        } catch (RuntimeException e) {

            if (e.getMessage().equals("USER_NOT_FOUND")) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("User does not exist. Please register first.");
            }
            if (e.getMessage().equals("INVALID_PASSWORD")) {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid password.");
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    // GET LOGGED-IN USER ONLY
    @GetMapping("/user/{email}")
    public ResponseEntity<User> getUser(@PathVariable String email) {
        User user = userService.getUserByEmail(email);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }
    @GetMapping("/user/download/{email}")
    public ResponseEntity<byte[]> downloadUser(@PathVariable String email) {

        User user = userService.getUserByEmail(email);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        ByteArrayInputStream stream = excelService.userToExcel(user);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition",
                "attachment; filename=user.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(stream.readAllBytes());
    }
}
