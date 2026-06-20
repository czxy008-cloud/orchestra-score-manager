package com.orchestra.scoremanager.dto;

import lombok.Data;

@Data
public class ScoreDTO {
    private Long id;
    private String title;
    private String composer;
    private String arranger;
    private String description;
    private String opusNumber;
    private String movement;
}
