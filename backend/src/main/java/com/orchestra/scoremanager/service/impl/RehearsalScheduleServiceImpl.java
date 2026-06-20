package com.orchestra.scoremanager.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.orchestra.scoremanager.dto.RehearsalScheduleDTO;
import com.orchestra.scoremanager.entity.*;
import com.orchestra.scoremanager.mapper.RehearsalScheduleMapper;
import com.orchestra.scoremanager.service.*;
import com.orchestra.scoremanager.vo.RehearsalScheduleDetailVO;
import com.orchestra.scoremanager.vo.ScheduleConflictVO;
import com.orchestra.scoremanager.vo.SectionScheduleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RehearsalScheduleServiceImpl extends ServiceImpl<RehearsalScheduleMapper, RehearsalSchedule> implements RehearsalScheduleService {

    @Autowired
    private RehearsalSectionService rehearsalSectionService;

    @Autowired
    private ScheduleConflictService scheduleConflictService;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private UserService userService;

    @Autowired
    private ScoreService scoreService;

    @Autowired
    private ScoreVersionService scoreVersionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RehearsalScheduleDetailVO createSchedule(RehearsalScheduleDTO dto, Long userId) {
        RehearsalSchedule schedule = new RehearsalSchedule();
        schedule.setTitle(dto.getTitle());
        schedule.setDescription(dto.getDescription());
        schedule.setStartTime(dto.getStartTime());
        schedule.setEndTime(dto.getEndTime());
        schedule.setLocation(dto.getLocation());
        schedule.setScoreId(dto.getScoreId());
        schedule.setVersionId(dto.getVersionId());
        schedule.setConductorId(dto.getConductorId() != null ? dto.getConductorId() : userId);
        schedule.setCreatedBy(userId);
        schedule.setHasConflict(0);
        this.save(schedule);

        saveRehearsalSections(schedule.getId(), dto.getSectionIds(), dto.getStartTime(), dto.getEndTime());

        if (dto.getSectionIds() != null && !dto.getSectionIds().isEmpty()) {
            detectConflicts(schedule, dto.getSectionIds());
        }

        return getScheduleDetail(schedule.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RehearsalScheduleDetailVO updateSchedule(Long id, RehearsalScheduleDTO dto, Long userId) {
        RehearsalSchedule schedule = this.getById(id);
        if (schedule == null) {
            throw new RuntimeException("排练日程不存在");
        }
        if (dto.getTitle() != null) schedule.setTitle(dto.getTitle());
        if (dto.getDescription() != null) schedule.setDescription(dto.getDescription());
        if (dto.getStartTime() != null) schedule.setStartTime(dto.getStartTime());
        if (dto.getEndTime() != null) schedule.setEndTime(dto.getEndTime());
        if (dto.getLocation() != null) schedule.setLocation(dto.getLocation());
        if (dto.getScoreId() != null) schedule.setScoreId(dto.getScoreId());
        if (dto.getVersionId() != null) schedule.setVersionId(dto.getVersionId());
        if (dto.getConductorId() != null) schedule.setConductorId(dto.getConductorId());
        this.updateById(schedule);

        if (dto.getSectionIds() != null) {
            LambdaQueryWrapper<RehearsalSection> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(RehearsalSection::getScheduleId, id);
            rehearsalSectionService.remove(deleteWrapper);

            saveRehearsalSections(id, dto.getSectionIds(),
                    dto.getStartTime() != null ? dto.getStartTime() : schedule.getStartTime(),
                    dto.getEndTime() != null ? dto.getEndTime() : schedule.getEndTime());

            LambdaQueryWrapper<ScheduleConflict> conflictDeleteWrapper = new LambdaQueryWrapper<>();
            conflictDeleteWrapper.eq(ScheduleConflict::getScheduleId, id);
            scheduleConflictService.remove(conflictDeleteWrapper);

            schedule.setHasConflict(0);
            this.updateById(schedule);
            detectConflicts(schedule, dto.getSectionIds());
        }

        return getScheduleDetail(id);
    }

    private void saveRehearsalSections(Long scheduleId, List<Long> sectionIds,
                                        LocalDateTime callTime, LocalDateTime dismissTime) {
        if (sectionIds == null) return;
        for (Long sectionId : sectionIds) {
            RehearsalSection rs = new RehearsalSection();
            rs.setScheduleId(scheduleId);
            rs.setSectionId(sectionId);
            rs.setCallTime(callTime);
            rs.setDismissTime(dismissTime);
            rehearsalSectionService.save(rs);
        }
    }

    @Override
    public RehearsalScheduleDetailVO getScheduleDetail(Long id) {
        RehearsalSchedule schedule = this.getById(id);
        if (schedule == null) return null;
        return convertToDetailVO(schedule);
    }

    @Override
    public List<RehearsalScheduleDetailVO> getSchedulesByDateRange(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<RehearsalSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(RehearsalSchedule::getStartTime, end)
                .gt(RehearsalSchedule::getEndTime, start)
                .orderByAsc(RehearsalSchedule::getStartTime);
        List<RehearsalSchedule> schedules = this.list(wrapper);
        return schedules.stream().map(this::convertToDetailVO).collect(Collectors.toList());
    }

    @Override
    public List<RehearsalScheduleDetailVO> getSchedulesBySection(Long sectionId, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<RehearsalSection> rsWrapper = new LambdaQueryWrapper<>();
        rsWrapper.eq(RehearsalSection::getSectionId, sectionId);
        List<RehearsalSection> rsList = rehearsalSectionService.list(rsWrapper);
        Set<Long> scheduleIds = rsList.stream()
                .map(RehearsalSection::getScheduleId)
                .collect(Collectors.toSet());

        if (scheduleIds.isEmpty()) return Collections.emptyList();

        LambdaQueryWrapper<RehearsalSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(RehearsalSchedule::getId, scheduleIds)
                .lt(RehearsalSchedule::getStartTime, end)
                .gt(RehearsalSchedule::getEndTime, start)
                .orderByAsc(RehearsalSchedule::getStartTime);
        List<RehearsalSchedule> schedules = this.list(wrapper);
        return schedules.stream().map(this::convertToDetailVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void detectConflicts(RehearsalSchedule schedule, List<Long> sectionIds) {
        if (sectionIds == null || sectionIds.isEmpty()) return;
        boolean hasAnyConflict = false;

        for (Long sectionId : sectionIds) {
            LambdaQueryWrapper<RehearsalSection> rsWrapper = new LambdaQueryWrapper<>();
            rsWrapper.eq(RehearsalSection::getSectionId, sectionId);
            List<RehearsalSection> rsList = rehearsalSectionService.list(rsWrapper);
            Set<Long> otherScheduleIds = rsList.stream()
                    .filter(rs -> !rs.getScheduleId().equals(schedule.getId()))
                    .map(RehearsalSection::getScheduleId)
                    .collect(Collectors.toSet());

            if (!otherScheduleIds.isEmpty()) {
                LambdaQueryWrapper<RehearsalSchedule> conflictWrapper = new LambdaQueryWrapper<>();
                conflictWrapper.in(RehearsalSchedule::getId, otherScheduleIds)
                        .lt(RehearsalSchedule::getStartTime, schedule.getEndTime())
                        .gt(RehearsalSchedule::getEndTime, schedule.getStartTime());
                List<RehearsalSchedule> conflictingSchedules = this.list(conflictWrapper);

                if (!conflictingSchedules.isEmpty()) {
                    hasAnyConflict = true;
                    Section section = sectionService.getById(sectionId);
                    for (RehearsalSchedule cs : conflictingSchedules) {
                        ScheduleConflict conflict = new ScheduleConflict();
                        conflict.setScheduleId(schedule.getId());
                        conflict.setConflictType("SECTION_TIME");
                        conflict.setSectionId(sectionId);
                        conflict.setConflictDetail(String.format("%s 声部与 %s（%s - %s）时间重叠",
                                section != null ? section.getName() : "未知声部",
                                cs.getTitle(),
                                cs.getStartTime().format(DateTimeFormatter.ofPattern("MM-dd HH:mm")),
                                cs.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm"))));
                        scheduleConflictService.save(conflict);
                    }
                }
            }

            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(User::getSectionId, sectionId);
            List<User> sectionMembers = userService.list(userWrapper);

            for (User member : sectionMembers) {
                List<RehearsalSchedule> memberConflicts = findMemberConflicts(member.getId(), schedule);
                if (!memberConflicts.isEmpty()) {
                    hasAnyConflict = true;
                    for (RehearsalSchedule cs : memberConflicts) {
                        ScheduleConflict conflict = new ScheduleConflict();
                        conflict.setScheduleId(schedule.getId());
                        conflict.setConflictType("MEMBER_TIME");
                        conflict.setSectionId(sectionId);
                        conflict.setUserId(member.getId());
                        Section section = sectionService.getById(sectionId);
                        conflict.setConflictDetail(String.format("%s(%s) 成员 %s 时间冲突 - 已有排练：%s",
                                section != null ? section.getName() : "未知",
                                section != null ? section.getCategory() : "",
                                member.getRealName(),
                                cs.getTitle()));
                        scheduleConflictService.save(conflict);
                    }
                }
            }
        }

        if (hasAnyConflict) {
            schedule.setHasConflict(1);
            this.updateById(schedule);
        }
    }

    private List<RehearsalSchedule> findMemberConflicts(Long userId, RehearsalSchedule schedule) {
        return Collections.emptyList();
    }

    private RehearsalScheduleDetailVO convertToDetailVO(RehearsalSchedule schedule) {
        RehearsalScheduleDetailVO vo = new RehearsalScheduleDetailVO();
        vo.setId(schedule.getId());
        vo.setTitle(schedule.getTitle());
        vo.setDescription(schedule.getDescription());
        vo.setStartTime(schedule.getStartTime());
        vo.setEndTime(schedule.getEndTime());
        vo.setLocation(schedule.getLocation());
        vo.setScoreId(schedule.getScoreId());
        vo.setVersionId(schedule.getVersionId());
        vo.setConductorId(schedule.getConductorId());
        vo.setHasConflict(schedule.getHasConflict());
        vo.setCreatedAt(schedule.getCreatedAt());

        if (schedule.getScoreId() != null) {
            Score score = scoreService.getById(schedule.getScoreId());
            if (score != null) vo.setScoreTitle(score.getTitle());
        }
        if (schedule.getVersionId() != null) {
            ScoreVersion sv = scoreVersionService.getById(schedule.getVersionId());
            if (sv != null) vo.setVersionNumber(sv.getVersionNumber());
        }
        if (schedule.getConductorId() != null) {
            User conductor = userService.getById(schedule.getConductorId());
            if (conductor != null) vo.setConductorName(conductor.getRealName());
        }

        Map<Long, Section> sectionMap = sectionService.list().stream()
                .collect(Collectors.toMap(Section::getId, s -> s));
        Map<Long, User> userMap = userService.list().stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        LambdaQueryWrapper<RehearsalSection> rsWrapper = new LambdaQueryWrapper<>();
        rsWrapper.eq(RehearsalSection::getScheduleId, schedule.getId());
        List<RehearsalSection> rsList = rehearsalSectionService.list(rsWrapper);
        List<SectionScheduleVO> sectionVOS = new ArrayList<>();
        for (RehearsalSection rs : rsList) {
            SectionScheduleVO ssv = new SectionScheduleVO();
            ssv.setSectionId(rs.getSectionId());
            Section s = sectionMap.get(rs.getSectionId());
            if (s != null) {
                ssv.setSectionName(s.getName());
                ssv.setCategory(s.getCategory());
            }
            ssv.setCallTime(rs.getCallTime());
            ssv.setDismissTime(rs.getDismissTime());
            sectionVOS.add(ssv);
        }
        vo.setSections(sectionVOS);

        LambdaQueryWrapper<ScheduleConflict> conflictWrapper = new LambdaQueryWrapper<>();
        conflictWrapper.eq(ScheduleConflict::getScheduleId, schedule.getId());
        List<ScheduleConflict> conflicts = scheduleConflictService.list(conflictWrapper);
        List<ScheduleConflictVO> conflictVOS = new ArrayList<>();
        for (ScheduleConflict sc : conflicts) {
            ScheduleConflictVO scv = new ScheduleConflictVO();
            scv.setId(sc.getId());
            scv.setConflictType(sc.getConflictType());
            scv.setSectionId(sc.getSectionId());
            scv.setUserId(sc.getUserId());
            scv.setConflictDetail(sc.getConflictDetail());
            Section s = sectionMap.get(sc.getSectionId());
            if (s != null) scv.setSectionName(s.getName());
            User u = userMap.get(sc.getUserId());
            if (u != null) scv.setUserName(u.getRealName());
            conflictVOS.add(scv);
        }
        vo.setConflicts(conflictVOS);

        return vo;
    }

    @Override
    public ByteArrayOutputStream exportICal(Long scheduleId) throws Exception {
        RehearsalSchedule schedule = this.getById(scheduleId);
        if (schedule == null) {
            throw new RuntimeException("日程不存在");
        }
        List<RehearsalSchedule> schedules = Collections.singletonList(schedule);
        return generateICal(schedules);
    }

    @Override
    public ByteArrayOutputStream exportICalByRange(LocalDateTime start, LocalDateTime end) throws Exception {
        List<RehearsalScheduleDetailVO> detailVOS = getSchedulesByDateRange(start, end);
        Set<Long> ids = detailVOS.stream().map(RehearsalScheduleDetailVO::getId).collect(Collectors.toSet());
        List<RehearsalSchedule> schedules = this.listByIds(ids);
        schedules.sort(Comparator.comparing(RehearsalSchedule::getStartTime));
        return generateICal(schedules);
    }

    private ByteArrayOutputStream generateICal(List<RehearsalSchedule> schedules) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8));

        writer.println("BEGIN:VCALENDAR");
        writer.println("VERSION:2.0");
        writer.println("PRODID:-//Orchestra Score Manager//CN");
        writer.println("CALSCALE:GREGORIAN");
        writer.println("METHOD:PUBLISH");
        writer.println("X-WR-CALNAME:交响乐团排练日程");
        writer.println("X-WR-TIMEZONE:Asia/Shanghai");

        DateTimeFormatter icalFormat = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");

        for (RehearsalSchedule s : schedules) {
            Score score = s.getScoreId() != null ? scoreService.getById(s.getScoreId()) : null;
            User conductor = s.getConductorId() != null ? userService.getById(s.getConductorId()) : null;

            LambdaQueryWrapper<RehearsalSection> rsWrapper = new LambdaQueryWrapper<>();
            rsWrapper.eq(RehearsalSection::getScheduleId, s.getId());
            List<RehearsalSection> rsList = rehearsalSectionService.list(rsWrapper);
            Map<Long, Section> sectionMap = sectionService.list().stream()
                    .collect(Collectors.toMap(Section::getId, sec -> sec));
            String sectionNames = rsList.stream()
                    .map(rs -> sectionMap.getOrDefault(rs.getSectionId(), null))
                    .filter(Objects::nonNull)
                    .map(Section::getName)
                    .collect(Collectors.joining("、"));

            writer.println("BEGIN:VEVENT");
            writer.println("UID:ORCH-" + s.getId() + "@orchestra-score-manager");
            writer.println("DTSTAMP:" + LocalDateTime.now().format(icalFormat));
            writer.println("DTSTART:" + s.getStartTime().format(icalFormat));
            writer.println("DTEND:" + s.getEndTime().format(icalFormat));
            writer.println("SUMMARY:" + escapeICalString(s.getTitle()));
            writer.println("DESCRIPTION:" + escapeICalString(
                    (s.getDescription() != null ? s.getDescription() + "\\n" : "")
                            + "乐谱: " + (score != null ? score.getTitle() : "未指定") + "\\n"
                            + "指挥: " + (conductor != null ? conductor.getRealName() : "未指定") + "\\n"
                            + "参演声部: " + (sectionNames.isEmpty() ? "未指定" : sectionNames)));
            if (s.getLocation() != null && !s.getLocation().isEmpty()) {
                writer.println("LOCATION:" + escapeICalString(s.getLocation()));
            }
            if (conductor != null) {
                writer.println("ORGANIZER;CN=" + escapeICalString(conductor.getRealName())
                        + ":MAILTO:" + (conductor.getEmail() != null ? conductor.getEmail() : "conductor@orchestra.com"));
            }
            writer.println("STATUS:CONFIRMED");
            writer.println("SEQUENCE:0");
            writer.println("BEGIN:VALARM");
            writer.println("ACTION:DISPLAY");
            writer.println("DESCRIPTION:排练提醒");
            writer.println("TRIGGER:-PT30M");
            writer.println("END:VALARM");
            writer.println("END:VEVENT");
        }

        writer.println("END:VCALENDAR");
        writer.flush();
        writer.close();

        return baos;
    }

    private String escapeICalString(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace("\n", "\\n");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSchedule(Long id) {
        LambdaQueryWrapper<RehearsalSection> rsWrapper = new LambdaQueryWrapper<>();
        rsWrapper.eq(RehearsalSection::getScheduleId, id);
        rehearsalSectionService.remove(rsWrapper);

        LambdaQueryWrapper<ScheduleConflict> conflictWrapper = new LambdaQueryWrapper<>();
        conflictWrapper.eq(ScheduleConflict::getScheduleId, id);
        scheduleConflictService.remove(conflictWrapper);

        return this.removeById(id);
    }
}
