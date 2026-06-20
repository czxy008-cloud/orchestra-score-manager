package com.orchestra.scoremanager.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class RehearsalScheduleDTO {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private Long scoreId;
    private Long versionId;
    private Long conductorId;
    private List<Long> sectionIds;
}
