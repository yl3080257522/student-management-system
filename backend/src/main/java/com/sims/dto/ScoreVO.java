package com.sims.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ScoreVO {
    private Long id;
    private Long studentId;
    private Long courseId;
    private BigDecimal score;
    private String examTerm;
    private String studentNo;
    private String studentName;
    private String courseName;
    private String courseCode;
    private String className;
    private String collegeName;
}
