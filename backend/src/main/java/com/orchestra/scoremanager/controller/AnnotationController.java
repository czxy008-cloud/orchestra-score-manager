package com.orchestra.scoremanager.controller;

import com.orchestra.scoremanager.common.Result;
import com.orchestra.scoremanager.dto.AnnotationDTO;
import com.orchestra.scoremanager.entity.Annotation;
import com.orchestra.scoremanager.service.AnnotationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/annotations")
public class AnnotationController {

    @Autowired
    private AnnotationService annotationService;

    @GetMapping("/global")
    public Result<List<Annotation>> getGlobalAnnotations(@RequestParam Long versionId,
                                                          @RequestParam(required = false) Long fileId) {
        List<Annotation> list = annotationService.getGlobalAnnotations(versionId, fileId);
        return Result.success(list);
    }

    @GetMapping("/my")
    public Result<List<Annotation>> getMyAnnotations(@RequestParam Long versionId,
                                                     @RequestParam(required = false) Long fileId) {
        List<Annotation> list = annotationService.getMyAnnotations(versionId, fileId, 3L);
        return Result.success(list);
    }

    @GetMapping("/all")
    public Result<List<Annotation>> getAllVisibleAnnotations(@RequestParam Long versionId,
                                                              @RequestParam(required = false) Long fileId) {
        List<Annotation> list = annotationService.getAllVisibleAnnotations(versionId, fileId, 3L);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<List<Annotation>> getAnnotationsByPage(@RequestParam Long versionId,
                                                          @RequestParam(required = false) Long fileId,
                                                          @RequestParam Integer pageNumber) {
        List<Annotation> list = annotationService.getAnnotationsByPage(versionId, fileId, pageNumber, 3L);
        return Result.success(list);
    }

    @PostMapping
    public Result<Annotation> create(@RequestBody AnnotationDTO dto) {
        Annotation annotation = annotationService.createAnnotation(dto, 3L);
        return Result.success(annotation);
    }

    @PutMapping("/{id}")
    public Result<Annotation> update(@PathVariable Long id, @RequestBody AnnotationDTO dto) {
        Annotation annotation = annotationService.updateAnnotation(id, dto, 3L);
        return Result.success(annotation);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        annotationService.deleteAnnotation(id, 3L);
        return Result.success();
    }
}
