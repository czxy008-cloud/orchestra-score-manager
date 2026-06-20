package com.orchestra.scoremanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.orchestra.scoremanager.entity.ScoreFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ScoreFileService extends IService<ScoreFile> {

    ScoreFile uploadScoreFile(Long versionId, String fileType, Long sectionId, MultipartFile file, Long userId) throws IOException;

    List<ScoreFile> getFilesByVersion(Long versionId);

    List<ScoreFile> getSectionFiles(Long versionId, Long sectionId);

    ScoreFile getFullScoreFile(Long versionId);

    boolean deleteFile(Long fileId);
}
