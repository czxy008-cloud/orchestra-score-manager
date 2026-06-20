package com.orchestra.scoremanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.orchestra.scoremanager.dto.RehearsalScheduleDTO;
import com.orchestra.scoremanager.entity.RehearsalSchedule;
import com.orchestra.scoremanager.vo.RehearsalScheduleDetailVO;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

public interface RehearsalScheduleService extends IService<RehearsalSchedule> {

    RehearsalScheduleDetailVO createSchedule(RehearsalScheduleDTO dto, Long userId);

    RehearsalScheduleDetailVO updateSchedule(Long id, RehearsalScheduleDTO dto, Long userId);

    RehearsalScheduleDetailVO getScheduleDetail(Long id);

    List<RehearsalScheduleDetailVO> getSchedulesByDateRange(LocalDateTime start, LocalDateTime end);

    List<RehearsalScheduleDetailVO> getSchedulesBySection(Long sectionId, LocalDateTime start, LocalDateTime end);

    void detectConflicts(RehearsalSchedule schedule, List<Long> sectionIds);

    ByteArrayOutputStream exportICal(Long scheduleId) throws Exception;

    ByteArrayOutputStream exportICalByRange(LocalDateTime start, LocalDateTime end) throws Exception;

    boolean deleteSchedule(Long id);
}
