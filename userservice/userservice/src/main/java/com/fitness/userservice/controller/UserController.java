package com.fitness.userservice.controller;

import com.fitness.userservice.dto.ResisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.services.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {
    @Autowired
    private UserService userservice;


    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable String userId){
       return ResponseEntity.ok(userservice.getUserProfile(userId));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> resister(@Valid  @RequestBody ResisterRequest request){
          return ResponseEntity.ok(userservice.register(request));
      }

    @GetMapping("/{userId}/validate")
    public ResponseEntity<Boolean> validateUser(@PathVariable String userId){
        return ResponseEntity.ok(userservice.existByUserId(userId));
    }
}
