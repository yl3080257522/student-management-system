package com.sims.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StudentVO {
    private Long id;
    private Long userId;
    private Long classId;
    private String studentNo;
    private String name;
    private String gender;
    private Integer grade;
    private String phone;
    private String className;
    private Long collegeId;
    private String collegeName;
    private Long universityId;
    private String universityName;
    private String majorName;
    private Long divisionId;
    private String divisionName;
    private String divisionCode;
    private Integer programYears;
    private BigDecimal avgScore;
    private BigDecimal totalScore;
}
