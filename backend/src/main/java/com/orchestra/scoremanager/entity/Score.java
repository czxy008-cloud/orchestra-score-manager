package com.orchestra.scoremanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("score")
public class Score implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String composer;

    private String arranger;

    private String description;

    private String opusNumber;

    private String movement;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
