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
public class ClassInfo {
    private String id;
    private String name;
    private String grade;
    private String major;
    private String teacherId;
    private List<String> studentIds;
    private int studentCount;
}