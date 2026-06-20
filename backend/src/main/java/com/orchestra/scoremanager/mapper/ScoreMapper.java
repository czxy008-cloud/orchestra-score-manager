package com.orchestra.scoremanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.orchestra.scoremanager.entity.Score;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ScoreMapper extends BaseMapper<Score> {
}
