package com.orchestra.scoremanager.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SectionScheduleVO {
    private Long sectionId;
    private String sectionName;
    private String category;
    private LocalDateTime callTime;
    private LocalDateTime dismissTime;
}
