package com.crudapplication.pecm.service;

import com.crudapplication.pecm.dto.AdminUserSummaryDto;
import com.crudapplication.pecm.entity.User;
import com.crudapplication.pecm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;

    public List<AdminUserSummaryDto> getAllUsers() {
        List<User> users = userRepository.findAll();

        return users.stream()
                .map(u -> new AdminUserSummaryDto(
                        u.getId(),
                        u.getName(),
                        u.getEmail(),
                        u.getRole().name(),
                        u.getCreatedAt(),
                        u.getLastLoginAt(),
                        u.getExpenses() != null ? u.getExpenses().size() : 0
                ))
                .toList();
    }
}