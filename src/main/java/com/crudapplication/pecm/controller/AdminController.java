package com.crudapplication.pecm.controller;

import com.crudapplication.pecm.dto.AdminUserSummaryDto;
import com.crudapplication.pecm.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public List<AdminUserSummaryDto> getAllUsers() {
        return adminService.getAllUsers();
    }
}