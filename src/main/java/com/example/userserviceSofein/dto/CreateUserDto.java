package com.example.userserviceSofein.dto;

public record CreateUserDto(
        String name,
        String email,
        Integer age
) {}
