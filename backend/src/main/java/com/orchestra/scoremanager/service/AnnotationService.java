package com.orchestra.scoremanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.orchestra.scoremanager.dto.AnnotationDTO;
import com.orchestra.scoremanager.entity.Annotation;

import java.util.List;

public interface AnnotationService extends IService<Annotation> {

    Annotation createAnnotation(AnnotationDTO dto, Long userId);

    Annotation updateAnnotation(Long id, AnnotationDTO dto, Long userId);

    boolean deleteAnnotation(Long id, Long userId);

    List<Annotation> getGlobalAnnotations(Long versionId, Long fileId);

    List<Annotation> getMyAnnotations(Long versionId, Long fileId, Long userId);

    List<Annotation> getAllVisibleAnnotations(Long versionId, Long fileId, Long userId);

    List<Annotation> getAnnotationsByPage(Long versionId, Long fileId, Integer pageNumber, Long userId);
}
