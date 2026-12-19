package com.SentinelAI.sentinelai.auth.service;

import com.SentinelAI.sentinelai.auth.dto.RegisterRequest;
import com.SentinelAI.sentinelai.auth.dto.UserResponse;
import com.SentinelAI.sentinelai.auth.entity.Role;
import com.SentinelAI.sentinelai.auth.entity.User;
import com.SentinelAI.sentinelai.auth.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService( UserRepository userRepository,
                        PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }


    public UserResponse register(RegisterRequest request){

        String email=request.email().trim().toLowerCase();

        if(userRepository.existsByEmail(email)){
            throw new IllegalArgumentException(
                    "Email is already registerd"
            );
        }

        User user=new User();

        user.setName(request.name().trim());
        user.setEmail(email);

        user.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        user.setRole(Role.DEVELOPER);

        User savedUser=userRepository.save(user);

        return  new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getCreatedAt()
        );
    }

    public UserResponse getProfile(String email){

        User user=userRepository.findByEmail(
            email.trim().toLowerCase()
        )
                .orElseThrow(()->
                        new IllegalArgumentException(
                                "User not found"
                        )
                );

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

}
