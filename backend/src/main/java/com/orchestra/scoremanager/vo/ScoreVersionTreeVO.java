package com.orchestra.scoremanager.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ScoreVersionTreeVO {
    private Long id;
    private String versionNumber;
    private String revisionNotes;
    private Integer isDraft;
    private Integer totalPages;
    private Long createdBy;
    private String creatorName;
    private LocalDateTime createdAt;
    private List<ScoreVersionTreeVO> children;
}
