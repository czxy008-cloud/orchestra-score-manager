package com.orchestra.scoremanager.vo;

import lombok.Data;

@Data
public class ScheduleConflictVO {
    private Long id;
    private String conflictType;
    private Long sectionId;
    private String sectionName;
    private Long userId;
    private String userName;
    private String conflictDetail;
}
