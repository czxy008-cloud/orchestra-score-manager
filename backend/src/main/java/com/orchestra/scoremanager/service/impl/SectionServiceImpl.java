package com.orchestra.scoremanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.orchestra.scoremanager.entity.Section;
import com.orchestra.scoremanager.mapper.SectionMapper;
import com.orchestra.scoremanager.service.SectionService;
import org.springframework.stereotype.Service;

@Service
public class SectionServiceImpl extends ServiceImpl<SectionMapper, Section> implements SectionService {
}
