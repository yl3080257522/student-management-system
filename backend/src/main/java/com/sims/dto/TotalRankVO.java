package com.sims.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TotalRankVO {
    private Long studentId;
    private String studentNo;
    private String studentName;
    private String className;
    private String collegeName;
    private String divisionName;
    private String divisionCode;
    private Integer programYears;
    private BigDecimal totalScore;
    private BigDecimal avgScore;
    private Long courseCount;
    private Long rankNo;
}
