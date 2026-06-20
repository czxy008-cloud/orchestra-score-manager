package com.orchestra.scoremanager.dto;

import lombok.Data;

@Data
public class ScoreVersionDTO {
    private Long id;
    private Long scoreId;
    private String versionNumber;
    private Long parentVersionId;
    private String revisionNotes;
    private Integer isDraft;
}
