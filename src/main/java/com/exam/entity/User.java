package com.exam.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String username;
    private String password;
    private String name;
    private UserRole role;
    private String classId;
    private List<String> examIds;
    
    public enum UserRole {
        STUDENT,
        TEACHER,
        ADMIN
    }
}