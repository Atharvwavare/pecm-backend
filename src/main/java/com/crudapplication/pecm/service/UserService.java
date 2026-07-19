package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.ChangePasswordRequest;
import com.crudapplication.pecm.dto.UpdateProfileRequest;
import com.crudapplication.pecm.dto.UserProfileDto;

public interface UserService {
    UserProfileDto getProfile();
    UserProfileDto updateProfile(UpdateProfileRequest request);
    String changePassword(ChangePasswordRequest request);
    void deleteCurrentUser();
}
