package com.orchestra.scoremanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.orchestra.scoremanager.dto.AnnotationDTO;
import com.orchestra.scoremanager.entity.Annotation;
import com.orchestra.scoremanager.entity.ScoreFile;
import com.orchestra.scoremanager.entity.ScoreVersion;
import com.orchestra.scoremanager.entity.User;
import com.orchestra.scoremanager.mapper.AnnotationMapper;
import com.orchestra.scoremanager.service.AnnotationService;
import com.orchestra.scoremanager.service.ScoreFileService;
import com.orchestra.scoremanager.service.ScoreVersionService;
import com.orchestra.scoremanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AnnotationServiceImpl extends ServiceImpl<AnnotationMapper, Annotation> implements AnnotationService {

    @Autowired
    private ScoreVersionService scoreVersionService;

    @Autowired
    private ScoreFileService scoreFileService;

    @Autowired
    private UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Annotation createAnnotation(AnnotationDTO dto, Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        ScoreVersion version = scoreVersionService.getById(dto.getVersionId());
        if (version == null) {
            throw new RuntimeException("乐谱版本不存在");
        }

        if (dto.getFileId() != null) {
            ScoreFile file = scoreFileService.getById(dto.getFileId());
            if (file == null) {
                throw new RuntimeException("乐谱文件不存在");
            }
        }

        String annotationType = dto.getAnnotationType();
        if ("GLOBAL".equals(annotationType)) {
            if (!"CONDUCTOR".equals(user.getRole()) && !"ADMIN".equals(user.getRole())) {
                throw new RuntimeException("只有指挥和管理员可以发布全局批注");
            }
        }

        Annotation annotation = new Annotation();
        annotation.setVersionId(dto.getVersionId());
        annotation.setFileId(dto.getFileId() != null ? dto.getFileId() : 0L);
        annotation.setPageNumber(dto.getPageNumber());
        annotation.setXPosition(dto.getXPosition());
        annotation.setYPosition(dto.getYPosition());
        annotation.setAnnotationType(annotationType);
        annotation.setContent(dto.getContent());
        annotation.setColor(dto.getColor() != null ? dto.getColor() : ("GLOBAL".equals(annotationType) ? "#FF6B6B" : "#FFE066"));
        annotation.setCreatedBy(userId);

        this.save(annotation);
        return annotation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Annotation updateAnnotation(Long id, AnnotationDTO dto, Long userId) {
        Annotation annotation = this.getById(id);
        if (annotation == null) {
            throw new RuntimeException("批注不存在");
        }

        User user = userService.getById(userId);
        if (!annotation.getCreatedBy().equals(userId)) {
            if ("GLOBAL".equals(annotation.getAnnotationType())) {
                if (!"CONDUCTOR".equals(user.getRole()) && !"ADMIN".equals(user.getRole())) {
                    throw new RuntimeException("您没有权限修改此批注");
                }
            } else {
                throw new RuntimeException("您没有权限修改他人的个人笔记");
            }
        }

        if (dto.getContent() != null) {
            annotation.setContent(dto.getContent());
        }
        if (dto.getXPosition() != null) {
            annotation.setXPosition(dto.getXPosition());
        }
        if (dto.getYPosition() != null) {
            annotation.setYPosition(dto.getYPosition());
        }
        if (dto.getColor() != null) {
            annotation.setColor(dto.getColor());
        }
        if (dto.getPageNumber() != null) {
            annotation.setPageNumber(dto.getPageNumber());
        }

        this.updateById(annotation);
        return annotation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAnnotation(Long id, Long userId) {
        Annotation annotation = this.getById(id);
        if (annotation == null) {
            return false;
        }

        User user = userService.getById(userId);
        if (!annotation.getCreatedBy().equals(userId)) {
            if ("GLOBAL".equals(annotation.getAnnotationType())) {
                if (!"CONDUCTOR".equals(user.getRole()) && !"ADMIN".equals(user.getRole())) {
                    throw new RuntimeException("您没有权限删除此批注");
                }
            } else {
                throw new RuntimeException("您没有权限删除他人的个人笔记");
            }
        }

        return this.removeById(id);
    }

    @Override
    public List<Annotation> getGlobalAnnotations(Long versionId, Long fileId) {
        LambdaQueryWrapper<Annotation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Annotation::getVersionId, versionId)
                .eq(Annotation::getAnnotationType, "GLOBAL");
        if (fileId != null) {
            wrapper.eq(Annotation::getFileId, fileId);
        }
        wrapper.orderByAsc(Annotation::getPageNumber, Annotation::getCreatedAt);
        return this.list(wrapper);
    }

    @Override
    public List<Annotation> getMyAnnotations(Long versionId, Long fileId, Long userId) {
        LambdaQueryWrapper<Annotation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Annotation::getVersionId, versionId)
                .eq(Annotation::getAnnotationType, "PERSONAL")
                .eq(Annotation::getCreatedBy, userId);
        if (fileId != null) {
            wrapper.eq(Annotation::getFileId, fileId);
        }
        wrapper.orderByAsc(Annotation::getPageNumber, Annotation::getCreatedAt);
        return this.list(wrapper);
    }

    @Override
    public List<Annotation> getAllVisibleAnnotations(Long versionId, Long fileId, Long userId) {
        List<Annotation> global = getGlobalAnnotations(versionId, fileId);
        List<Annotation> personal = getMyAnnotations(versionId, fileId, userId);
        List<Annotation> all = new ArrayList<>();
        all.addAll(global);
        all.addAll(personal);
        all.sort((a, b) -> {
            int pageCompare = a.getPageNumber().compareTo(b.getPageNumber());
            if (pageCompare != 0) return pageCompare;
            return a.getCreatedAt().compareTo(b.getCreatedAt());
        });
        return all;
    }

    @Override
    public List<Annotation> getAnnotationsByPage(Long versionId, Long fileId, Integer pageNumber, Long userId) {
        List<Annotation> all = getAllVisibleAnnotations(versionId, fileId, userId);
        List<Annotation> result = new ArrayList<>();
        for (Annotation ann : all) {
            if (ann.getPageNumber() != null && ann.getPageNumber().equals(pageNumber)) {
                result.add(ann);
            }
        }
        return result;
    }
}
