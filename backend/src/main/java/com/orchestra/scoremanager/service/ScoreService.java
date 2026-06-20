package com.orchestra.scoremanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.orchestra.scoremanager.dto.ScoreDTO;
import com.orchestra.scoremanager.entity.Score;

import java.util.List;

public interface ScoreService extends IService<Score> {

    Score createScore(ScoreDTO dto, Long userId);

    Score updateScore(Long id, ScoreDTO dto);

    List<Score> searchScores(String keyword);

    boolean deleteScore(Long id);
}
