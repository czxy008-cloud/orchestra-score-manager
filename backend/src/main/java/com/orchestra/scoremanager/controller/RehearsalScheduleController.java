package com.orchestra.scoremanager.controller;

import com.orchestra.scoremanager.common.Result;
import com.orchestra.scoremanager.dto.RehearsalScheduleDTO;
import com.orchestra.scoremanager.service.RehearsalScheduleService;
import com.orchestra.scoremanager.vo.RehearsalScheduleDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/rehearsal-schedules")
public class RehearsalScheduleController {

    @Autowired
    private RehearsalScheduleService rehearsalScheduleService;

    @GetMapping
    public Result<List<RehearsalScheduleDetailVO>> listByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime end) {
        List<RehearsalScheduleDetailVO> list = rehearsalScheduleService.getSchedulesByDateRange(start, end);
        return Result.success(list);
    }

    @GetMapping("/section/{sectionId}")
    public Result<List<RehearsalScheduleDetailVO>> listBySection(
            @PathVariable Long sectionId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime end) {
        List<RehearsalScheduleDetailVO> list = rehearsalScheduleService.getSchedulesBySection(sectionId, start, end);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<RehearsalScheduleDetailVO> getById(@PathVariable Long id) {
        RehearsalScheduleDetailVO detail = rehearsalScheduleService.getScheduleDetail(id);
        return Result.success(detail);
    }

    @PostMapping
    public Result<RehearsalScheduleDetailVO> create(@RequestBody RehearsalScheduleDTO dto) {
        RehearsalScheduleDetailVO detail = rehearsalScheduleService.createSchedule(dto, 1L);
        return Result.success(detail);
    }

    @PutMapping("/{id}")
    public Result<RehearsalScheduleDetailVO> update(@PathVariable Long id,
                                                 @RequestBody RehearsalScheduleDTO dto) {
        RehearsalScheduleDetailVO detail = rehearsalScheduleService.updateSchedule(id, dto, 1L);
        return Result.success(detail);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        rehearsalScheduleService.deleteSchedule(id);
        return Result.success();
    }

    @GetMapping("/{id}/export-ical")
    public ResponseEntity<byte[]> exportICal(@PathVariable Long id) throws Exception {
        ByteArrayOutputStream baos = rehearsalScheduleService.exportICal(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/calendar;charset=UTF-8"));
        headers.setContentDispositionFormData("attachment", "rehearsal-" + id + ".ics");
        return ResponseEntity.ok()
                .headers(headers)
                .body(baos.toByteArray());
    }

    @GetMapping("/export-ical")
    public ResponseEntity<byte[]> exportICalByRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime end) throws Exception {
        ByteArrayOutputStream baos = rehearsalScheduleService.exportICalByRange(start, end);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/calendar;charset=UTF-8"));
        headers.setContentDispositionFormData("attachment", "rehearsals.ics");
        return ResponseEntity.ok()
                .headers(headers)
                .body(baos.toByteArray());
    }
}
