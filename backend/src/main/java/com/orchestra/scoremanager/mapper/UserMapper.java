package com.orchestra.scoremanager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.orchestra.scoremanager.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
