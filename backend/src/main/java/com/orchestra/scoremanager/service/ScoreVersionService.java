package com.orchestra.scoremanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.orchestra.scoremanager.dto.ScoreVersionDTO;
import com.orchestra.scoremanager.entity.ScoreVersion;
import com.orchestra.scoremanager.vo.ScoreCompareVO;
import com.orchestra.scoremanager.vo.ScoreVersionTreeVO;

import java.util.List;

public interface ScoreVersionService extends IService<ScoreVersion> {

    List<ScoreVersionTreeVO> getVersionTree(Long scoreId);

    ScoreVersion createNewVersion(ScoreVersionDTO dto, Long userId);

    ScoreVersion publishVersion(Long versionId);

    ScoreCompareVO compareVersions(Long version1Id, Long version2Id);

    String generateNextVersionNumber(Long scoreId, Long parentVersionId);
}
