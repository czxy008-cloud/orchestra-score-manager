package com.orchestra.scoremanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("rehearsal_section")
public class RehearsalSection implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scheduleId;

    private Long sectionId;

    private LocalDateTime callTime;

    private LocalDateTime dismissTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
