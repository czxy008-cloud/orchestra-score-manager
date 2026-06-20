package com.orchestra.scoremanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("score_file")
public class ScoreFile implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long versionId;

    private String fileType;

    private Long sectionId;

    private String fileName;

    private String filePath;

    private Long fileSize;

    private Integer pageCount;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
