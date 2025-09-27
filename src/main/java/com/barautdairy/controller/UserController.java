package com.barautdairy.controller;

import com.barautdairy.dto.SignupRequest;
import com.barautdairy.dto.UserDTO;
import com.barautdairy.service.UserService;
import com.barautdairy.util.ResponseHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<Object> signup(@RequestBody SignupRequest request) {
        UserDTO user = userService.registerUser(request);
        return ResponseHandler.generateResponse("User registered successfully", HttpStatus.CREATED, user);
    }

    @GetMapping
    public ResponseEntity<Object> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseHandler.generateResponse("Users fetched successfully", HttpStatus.OK, users);
    }
}
