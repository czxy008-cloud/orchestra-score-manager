package com.orchestra.scoremanager.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("score_version")
public class ScoreVersion implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scoreId;

    private String versionNumber;

    private Long parentVersionId;

    private String revisionNotes;

    private Integer isDraft;

    private Integer totalPages;

    private String fileHash;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
