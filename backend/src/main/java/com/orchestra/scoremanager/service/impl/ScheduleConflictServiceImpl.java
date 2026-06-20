package com.orchestra.scoremanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.orchestra.scoremanager.entity.ScheduleConflict;
import com.orchestra.scoremanager.mapper.ScheduleConflictMapper;
import com.orchestra.scoremanager.service.ScheduleConflictService;
import org.springframework.stereotype.Service;

@Service
public class ScheduleConflictServiceImpl extends ServiceImpl<ScheduleConflictMapper, ScheduleConflict> implements ScheduleConflictService {
}
