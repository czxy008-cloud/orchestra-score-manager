package com.orchestra.scoremanager.controller;

import com.orchestra.scoremanager.common.Result;
import com.orchestra.scoremanager.dto.ScoreDTO;
import com.orchestra.scoremanager.entity.Score;
import com.orchestra.scoremanager.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    @GetMapping
    public Result<List<Score>> list(@RequestParam(required = false) String keyword) {
        List<Score> list = scoreService.searchScores(keyword);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Score> getById(@PathVariable Long id) {
        Score score = scoreService.getById(id);
        return Result.success(score);
    }

    @PostMapping
    public Result<Score> create(@RequestBody ScoreDTO dto) {
        Score score = scoreService.createScore(dto, 1L);
        return Result.success(score);
    }

    @PutMapping("/{id}")
    public Result<Score> update(@PathVariable Long id, @RequestBody ScoreDTO dto) {
        Score score = scoreService.updateScore(id, dto);
        return Result.success(score);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scoreService.deleteScore(id);
        return Result.success();
    }
}
