package com.orchestra.scoremanager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.orchestra.scoremanager.dto.ScoreDTO;
import com.orchestra.scoremanager.entity.Score;
import com.orchestra.scoremanager.entity.ScoreVersion;
import com.orchestra.scoremanager.mapper.ScoreMapper;
import com.orchestra.scoremanager.service.ScoreService;
import com.orchestra.scoremanager.service.ScoreVersionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScoreServiceImpl extends ServiceImpl<ScoreMapper, Score> implements ScoreService {

    @Autowired
    private ScoreVersionService scoreVersionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Score createScore(ScoreDTO dto, Long userId) {
        Score score = new Score();
        score.setTitle(dto.getTitle());
        score.setComposer(dto.getComposer());
        score.setArranger(dto.getArranger());
        score.setDescription(dto.getDescription());
        score.setOpusNumber(dto.getOpusNumber());
        score.setMovement(dto.getMovement());
        score.setCreatedBy(userId);
        this.save(score);

        ScoreVersion initialVersion = new ScoreVersion();
        initialVersion.setScoreId(score.getId());
        initialVersion.setVersionNumber("v1.0.0");
        initialVersion.setParentVersionId(null);
        initialVersion.setRevisionNotes("初始版本");
        initialVersion.setIsDraft(1);
        initialVersion.setCreatedBy(userId);
        scoreVersionService.save(initialVersion);

        return score;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Score updateScore(Long id, ScoreDTO dto) {
        Score score = this.getById(id);
        if (score == null) {
            throw new RuntimeException("乐谱不存在");
        }
        if (dto.getTitle() != null) score.setTitle(dto.getTitle());
        if (dto.getComposer() != null) score.setComposer(dto.getComposer());
        if (dto.getArranger() != null) score.setArranger(dto.getArranger());
        if (dto.getDescription() != null) score.setDescription(dto.getDescription());
        if (dto.getOpusNumber() != null) score.setOpusNumber(dto.getOpusNumber());
        if (dto.getMovement() != null) score.setMovement(dto.getMovement());
        this.updateById(score);
        return score;
    }

    @Override
    public List<Score> searchScores(String keyword) {
        LambdaQueryWrapper<Score> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(Score::getTitle, keyword)
                    .or().like(Score::getComposer, keyword)
                    .or().like(Score::getArranger, keyword)
                    .or().like(Score::getOpusNumber, keyword));
        }
        wrapper.orderByDesc(Score::getUpdatedAt);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteScore(Long id) {
        return this.removeById(id);
    }
}
