package com.orchestra.scoremanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("annotation")
public class Annotation implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long versionId;

    private Long fileId;

    private Integer pageNumber;

    private Float xPosition;

    private Float yPosition;

    private String annotationType;

    private String content;

    private String color;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
