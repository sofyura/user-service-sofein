package com.example.userserviceSofein.dto;

public record UpdateUserDto(
        String name,
        String email,
        Integer age
) {}