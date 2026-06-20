package com.orchestra.scoremanager.controller;

import com.orchestra.scoremanager.common.Result;
import com.orchestra.scoremanager.entity.ScoreFile;
import com.orchestra.scoremanager.service.ScoreFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/score-files")
public class ScoreFileController {

    @Autowired
    private ScoreFileService scoreFileService;

    @GetMapping("/version/{versionId}")
    public Result<List<ScoreFile>> getFilesByVersion(@PathVariable Long versionId) {
        List<ScoreFile> files = scoreFileService.getFilesByVersion(versionId);
        return Result.success(files);
    }

    @GetMapping("/section")
    public Result<List<ScoreFile>> getSectionFiles(@RequestParam Long versionId,
                                                  @RequestParam Long sectionId) {
        List<ScoreFile> files = scoreFileService.getSectionFiles(versionId, sectionId);
        return Result.success(files);
    }

    @GetMapping("/full-score/{versionId}")
    public Result<ScoreFile> getFullScoreFile(@PathVariable Long versionId) {
        ScoreFile file = scoreFileService.getFullScoreFile(versionId);
        return Result.success(file);
    }

    @PostMapping("/upload")
    public Result<ScoreFile> uploadScoreFile(@RequestParam Long versionId,
                                          @RequestParam String fileType,
                                          @RequestParam(required = false) Long sectionId,
                                          @RequestParam("file") MultipartFile file) throws IOException {
        ScoreFile scoreFile = scoreFileService.uploadScoreFile(versionId, fileType, sectionId, file, 1L);
        return Result.success(scoreFile);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scoreFileService.deleteFile(id);
        return Result.success();
    }
}
