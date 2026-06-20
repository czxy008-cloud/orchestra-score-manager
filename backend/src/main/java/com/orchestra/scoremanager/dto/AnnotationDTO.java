package com.orchestra.scoremanager.dto;

import lombok.Data;

@Data
public class AnnotationDTO {
    private Long id;
    private Long versionId;
    private Long fileId;
    private Integer pageNumber;
    private Float xPosition;
    private Float yPosition;
    private String annotationType;
    private String content;
    private String color;
}
