package com.crudapplication.pecm.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserProfileDto {
    private String name;
    private String email;
    private String role;
}
