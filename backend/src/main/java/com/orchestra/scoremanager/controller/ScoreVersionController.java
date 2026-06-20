package com.orchestra.scoremanager.controller;

import com.orchestra.scoremanager.common.Result;
import com.orchestra.scoremanager.dto.ScoreVersionDTO;
import com.orchestra.scoremanager.entity.ScoreVersion;
import com.orchestra.scoremanager.service.ScoreVersionService;
import com.orchestra.scoremanager.vo.ScoreCompareVO;
import com.orchestra.scoremanager.vo.ScoreVersionTreeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/score-versions")
public class ScoreVersionController {

    @Autowired
    private ScoreVersionService scoreVersionService;

    @GetMapping("/tree/{scoreId}")
    public Result<List<ScoreVersionTreeVO>> getVersionTree(@PathVariable Long scoreId) {
        List<ScoreVersionTreeVO> tree = scoreVersionService.getVersionTree(scoreId);
        return Result.success(tree);
    }

    @GetMapping("/{id}")
    public Result<ScoreVersion> getById(@PathVariable Long id) {
        ScoreVersion scoreVersion = scoreVersionService.getById(id);
        return Result.success(scoreVersion);
    }

    @PostMapping
    public Result<ScoreVersion> createNewVersion(@RequestBody ScoreVersionDTO dto) {
        ScoreVersion version = scoreVersionService.createNewVersion(dto, 1L);
        return Result.success(version);
    }

    @PostMapping("/{id}/publish")
    public Result<ScoreVersion> publishVersion(@PathVariable Long id) {
        ScoreVersion version = scoreVersionService.publishVersion(id);
        return Result.success(version);
    }

    @GetMapping("/next-version-number")
    public Result<String> getNextVersionNumber(@RequestParam Long scoreId,
                                          @RequestParam(required = false) Long parentVersionId) {
        String versionNumber = scoreVersionService.generateNextVersionNumber(scoreId, parentVersionId);
        return Result.success(versionNumber);
    }

    @PostMapping("/compare")
    public Result<ScoreCompareVO> compareVersions(@RequestParam Long version1Id,
                                              @RequestParam Long version2Id) {
        ScoreCompareVO compare = scoreVersionService.compareVersions(version1Id, version2Id);
        return Result.success(compare);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scoreVersionService.removeById(id);
        return Result.success();
    }
}
