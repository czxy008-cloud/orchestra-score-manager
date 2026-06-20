package com.orchestra.scoremanager.controller;

import com.orchestra.scoremanager.common.Result;
import com.orchestra.scoremanager.entity.Section;
import com.orchestra.scoremanager.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sections")
public class SectionController {

    @Autowired
    private SectionService sectionService;

    @GetMapping
    public Result<List<Section>> list() {
        List<Section> list = sectionService.list();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Section> getById(@PathVariable Long id) {
        Section section = sectionService.getById(id);
        return Result.success(section);
    }

    @PostMapping
    public Result<Void> save(@RequestBody Section section) {
        sectionService.save(section);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Section section) {
        sectionService.updateById(section);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sectionService.removeById(id);
        return Result.success();
    }
}
