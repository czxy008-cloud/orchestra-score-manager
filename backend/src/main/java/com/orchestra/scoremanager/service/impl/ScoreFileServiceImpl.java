package com.orchestra.scoremanager.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.orchestra.scoremanager.entity.ScoreFile;
import com.orchestra.scoremanager.entity.ScoreVersion;
import com.orchestra.scoremanager.mapper.ScoreFileMapper;
import com.orchestra.scoremanager.service.ScoreFileService;
import com.orchestra.scoremanager.service.ScoreVersionService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.List;

@Service
public class ScoreFileServiceImpl extends ServiceImpl<ScoreFileMapper, ScoreFile> implements ScoreFileService {

    @Value("${app.file.upload-path:./uploads}")
    private String uploadPath;

    @Autowired
    private ScoreVersionService scoreVersionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScoreFile uploadScoreFile(Long versionId, String fileType, Long sectionId, MultipartFile file, Long userId) throws IOException {
        ScoreVersion version = scoreVersionService.getById(versionId);
        if (version == null) {
            throw new RuntimeException("版本不存在");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new RuntimeException("只支持PDF格式文件");
        }

        Path scoreDir = Paths.get(uploadPath, "scores", String.valueOf(version.getScoreId()));
        if (!Files.exists(scoreDir)) {
            Files.createDirectories(scoreDir);
        }

        String newFileName = IdUtil.simpleUUID() + ".pdf";
        Path targetPath = scoreDir.resolve(newFileName);
        file.transferTo(targetPath.toFile());

        int pageCount = 0;
        String fileHash = "";
        try {
            try (PDDocument document = Loader.loadPDF(targetPath.toFile())) {
                pageCount = document.getNumberOfPages();
            }
            fileHash = calculateSHA256(targetPath.toFile());
        } catch (Exception e) {
        }

        ScoreFile scoreFile = new ScoreFile();
        scoreFile.setVersionId(versionId);
        scoreFile.setFileType(fileType);
        scoreFile.setSectionId("SECTION_PART".equals(fileType) ? sectionId : null);
        scoreFile.setFileName(originalFilename);
        scoreFile.setFilePath("scores/" + version.getScoreId() + "/" + newFileName);
        scoreFile.setFileSize(file.getSize());
        scoreFile.setPageCount(pageCount);
        scoreFile.setCreatedBy(userId);
        this.save(scoreFile);

        updateVersionTotalPages(versionId);

        return scoreFile;
    }

    private String calculateSHA256(File file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            byte[] hashBytes = digest.digest(fileBytes);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private void updateVersionTotalPages(Long versionId) {
        LambdaQueryWrapper<ScoreFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreFile::getVersionId, versionId)
                .eq(ScoreFile::getFileType, "FULL_SCORE");
        List<ScoreFile> fullScores = this.list(wrapper);

        int totalPages = fullScores.stream()
                .mapToInt(f -> f.getPageCount() != null ? f.getPageCount() : 0)
                .max()
                .orElse(0);

        ScoreVersion version = scoreVersionService.getById(versionId);
        if (version != null) {
            version.setTotalPages(totalPages);
            scoreVersionService.updateById(version);
        }
    }

    @Override
    public List<ScoreFile> getFilesByVersion(Long versionId) {
        LambdaQueryWrapper<ScoreFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreFile::getVersionId, versionId)
                .orderByAsc(ScoreFile::getFileType, ScoreFile::getSectionId);
        return this.list(wrapper);
    }

    @Override
    public List<ScoreFile> getSectionFiles(Long versionId, Long sectionId) {
        LambdaQueryWrapper<ScoreFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreFile::getVersionId, versionId)
                .and(w -> w.eq(ScoreFile::getFileType, "FULL_SCORE")
                        .or()
                        .eq(ScoreFile::getSectionId, sectionId));
        return this.list(wrapper);
    }

    @Override
    public ScoreFile getFullScoreFile(Long versionId) {
        LambdaQueryWrapper<ScoreFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreFile::getVersionId, versionId)
                .eq(ScoreFile::getFileType, "FULL_SCORE")
                .last("LIMIT 1");
        return this.getOne(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteFile(Long fileId) {
        ScoreFile file = this.getById(fileId);
        if (file != null) {
            try {
                Path filePath = Paths.get(uploadPath, file.getFilePath());
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
            }
            this.removeById(fileId);
            updateVersionTotalPages(file.getVersionId());
            return true;
        }
        return false;
    }
}
