package com.fitness.userservice.services;

import com.fitness.userservice.UserRepository;
import com.fitness.userservice.dto.ResisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.models.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class UserService {
    @Autowired
    private final  UserRepository repository;

    public  UserResponse register(ResisterRequest request) {
        if(repository.existsByEmail(request.getEmail())){

            User existingUser=repository.findByEmail(request.getEmail());
            UserResponse response=new UserResponse();
            response.setId(existingUser.getId());
            response.setEmail(existingUser.getEmail());
            response.setPassword(existingUser.getPassword());
            response.setFirstname(existingUser.getFirstname());
            response.setLastname(existingUser.getLastname());
            response.setCreatedAt(existingUser.getCreatedAt());
            response.setUpdatedAt(existingUser.getUpdatedAt());
            return response;
        }
        User user = new User();
        user.setEmail(request.getEmail());
        user.setFirstname(request.getFirstname());
        user.setKeyclockId(request.getKeyClockId());
        user.setLastname(request.getLastname());
        user.setPassword(request.getPassword());

        User savedUser=repository.save(user);
        UserResponse response=new UserResponse();
        response.setId(savedUser.getId());
        response.setEmail(savedUser.getEmail());
        response.setPassword(savedUser.getPassword());
        response.setFirstname(savedUser.getFirstname());
        response.setKeyclockId(savedUser.getKeyclockId());
        response.setLastname(savedUser.getLastname());
        response.setCreatedAt(savedUser.getCreatedAt());
        response.setUpdatedAt(savedUser.getUpdatedAt());
        return response;
    }

    public UserResponse getUserProfile(String userId) {
        User user=repository.findById(userId)
                            .orElseThrow(()-> new RuntimeException("User Not Found"));
        UserResponse response=new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setPassword(user.getPassword());
        response.setFirstname(user.getFirstname());
        response.setLastname(user.getLastname());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;

    }

    public Boolean existByUserId(String userId) {
        log.info("Calling User Service For {}",userId);
        return repository.existsByKeyclockId(userId);
    }
}
