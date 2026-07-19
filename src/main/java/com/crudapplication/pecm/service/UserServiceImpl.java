package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.*;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private User getCurrentUser() {

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public UserProfileDto getProfile() {

        User user = getCurrentUser();

        return new UserProfileDto(
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }


    @Override
    public UserProfileDto updateProfile(UpdateProfileRequest request) {

        User user = getCurrentUser();

        user.setName(request.getName());

        if (!user.getEmail().equalsIgnoreCase(request.getEmail())) {
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new RuntimeException("Email already in use");
            }
            user.setEmail(request.getEmail());
        }

        userRepository.save(user);

        return new UserProfileDto(
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    @Override
    public String changePassword(ChangePasswordRequest request) {

        User user = getCurrentUser();

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);

        return "Password updated successfully";
    }

    @Override
    public void deleteCurrentUser() {
        User user = getCurrentUser();
        userRepository.delete(user);
    }
}