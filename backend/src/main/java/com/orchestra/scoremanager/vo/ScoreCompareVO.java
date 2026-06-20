package com.orchestra.scoremanager.vo;

import lombok.Data;

import java.util.List;

@Data
public class ScoreCompareVO {
    private Long version1Id;
    private String version1Number;
    private Long version2Id;
    private String version2Number;
    private List<Integer> differentPages;
    private Integer version1TotalPages;
    private Integer version2TotalPages;
}
