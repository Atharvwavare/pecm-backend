package com.crudapplication.pecm.controller;

import com.crudapplication.pecm.dto.ChangePasswordRequest;
import com.crudapplication.pecm.dto.UpdateProfileRequest;
import com.crudapplication.pecm.dto.UserProfileDto;
import com.crudapplication.pecm.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;


    @GetMapping("/profile")
    public UserProfileDto getProfile() {
        return userService.getProfile();
    }

    @PutMapping("/profile")
    public UserProfileDto updateProfile(@RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(request);
    }

    @PutMapping("/change-password")
    public String changePassword(@RequestBody ChangePasswordRequest request) {
        return userService.changePassword(request);
    }
    @DeleteMapping("/delete")
    public String deleteAccount(){
        userService.deleteCurrentUser();
        return "Account deleted Successfully";
    }
}
