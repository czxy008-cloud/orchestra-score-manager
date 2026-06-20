package com.orchestra.scoremanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("schedule_conflict")
public class ScheduleConflict implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scheduleId;

    private String conflictType;

    private Long sectionId;

    private Long userId;

    private String conflictDetail;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
