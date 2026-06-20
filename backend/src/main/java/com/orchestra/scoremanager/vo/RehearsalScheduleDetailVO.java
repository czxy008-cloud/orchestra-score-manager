package com.orchestra.scoremanager.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class RehearsalScheduleDetailVO {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private Long scoreId;
    private String scoreTitle;
    private Long versionId;
    private String versionNumber;
    private Long conductorId;
    private String conductorName;
    private Integer hasConflict;
    private List<SectionScheduleVO> sections;
    private List<ScheduleConflictVO> conflicts;
    private LocalDateTime createdAt;
}
