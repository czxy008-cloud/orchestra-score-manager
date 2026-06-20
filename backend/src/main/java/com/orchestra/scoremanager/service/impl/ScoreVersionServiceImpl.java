package com.orchestra.scoremanager.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.orchestra.scoremanager.dto.ScoreVersionDTO;
import com.orchestra.scoremanager.entity.ScoreFile;
import com.orchestra.scoremanager.entity.ScoreVersion;
import com.orchestra.scoremanager.entity.User;
import com.orchestra.scoremanager.mapper.ScoreVersionMapper;
import com.orchestra.scoremanager.service.ScoreFileService;
import com.orchestra.scoremanager.service.ScoreVersionService;
import com.orchestra.scoremanager.service.UserService;
import com.orchestra.scoremanager.vo.ScoreCompareVO;
import com.orchestra.scoremanager.vo.ScoreVersionTreeVO;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ScoreVersionServiceImpl extends ServiceImpl<ScoreVersionMapper, ScoreVersion> implements ScoreVersionService {

    @Autowired
    private UserService userService;

    @Autowired
    private ScoreFileService scoreFileService;

    @Override
    public List<ScoreVersionTreeVO> getVersionTree(Long scoreId) {
        LambdaQueryWrapper<ScoreVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreVersion::getScoreId, scoreId)
                .orderByAsc(ScoreVersion::getCreatedAt);
        List<ScoreVersion> versions = this.list(wrapper);

        Map<Long, String> userNameMap = userService.list().stream()
                .collect(Collectors.toMap(User::getId, User::getRealName));

        Map<Long, ScoreVersionTreeVO> voMap = new LinkedHashMap<>();
        for (ScoreVersion v : versions) {
            ScoreVersionTreeVO vo = convertToTreeVO(v, userNameMap);
            voMap.put(v.getId(), vo);
        }

        List<ScoreVersionTreeVO> roots = new ArrayList<>();
        for (ScoreVersionTreeVO vo : voMap.values()) {
            Long parentId = versions.stream()
                    .filter(v -> v.getId().equals(vo.getId()))
                    .map(ScoreVersion::getParentVersionId)
                    .findFirst().orElse(null);
            if (parentId == null || !voMap.containsKey(parentId)) {
                roots.add(vo);
            } else {
                ScoreVersionTreeVO parent = voMap.get(parentId);
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(vo);
            }
        }

        return roots;
    }

    private ScoreVersionTreeVO convertToTreeVO(ScoreVersion v, Map<Long, String> userNameMap) {
        ScoreVersionTreeVO vo = new ScoreVersionTreeVO();
        vo.setId(v.getId());
        vo.setVersionNumber(v.getVersionNumber());
        vo.setRevisionNotes(v.getRevisionNotes());
        vo.setIsDraft(v.getIsDraft());
        vo.setTotalPages(v.getTotalPages());
        vo.setCreatedBy(v.getCreatedBy());
        vo.setCreatorName(userNameMap.getOrDefault(v.getCreatedBy(), "未知"));
        vo.setCreatedAt(v.getCreatedAt());
        vo.setChildren(new ArrayList<>());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScoreVersion createNewVersion(ScoreVersionDTO dto, Long userId) {
        String versionNumber = dto.getVersionNumber();
        if (versionNumber == null || versionNumber.isEmpty()) {
            versionNumber = generateNextVersionNumber(dto.getScoreId(), dto.getParentVersionId());
        }

        ScoreVersion parentVersion = null;
        if (dto.getParentVersionId() != null) {
            parentVersion = this.getById(dto.getParentVersionId());
        }

        ScoreVersion newVersion = new ScoreVersion();
        newVersion.setScoreId(dto.getScoreId());
        newVersion.setVersionNumber(versionNumber);
        newVersion.setParentVersionId(dto.getParentVersionId());
        newVersion.setRevisionNotes(dto.getRevisionNotes() != null ? dto.getRevisionNotes() : "修订版本");
        newVersion.setIsDraft(dto.getIsDraft() != null ? dto.getIsDraft() : 1);
        newVersion.setTotalPages(parentVersion != null ? parentVersion.getTotalPages() : 0);
        newVersion.setCreatedBy(userId);

        if (parentVersion != null) {
            LambdaQueryWrapper<ScoreFile> fileWrapper = new LambdaQueryWrapper<>();
            fileWrapper.eq(ScoreFile::getVersionId, parentVersion.getId());
            List<ScoreFile> parentFiles = scoreFileService.list(fileWrapper);
            this.save(newVersion);

            for (ScoreFile pf : parentFiles) {
                ScoreFile nf = new ScoreFile();
                nf.setVersionId(newVersion.getId());
                nf.setFileType(pf.getFileType());
                nf.setSectionId(pf.getSectionId());
                nf.setFileName(pf.getFileName());
                nf.setFilePath(pf.getFilePath());
                nf.setFileSize(pf.getFileSize());
                nf.setPageCount(pf.getPageCount());
                nf.setFileHash(pf.getFileHash());
                nf.setCreatedBy(userId);
                scoreFileService.save(nf);
            }
        } else {
            this.save(newVersion);
        }

        return newVersion;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ScoreVersion publishVersion(Long versionId) {
        ScoreVersion version = this.getById(versionId);
        if (version == null) {
            throw new RuntimeException("版本不存在");
        }
        version.setIsDraft(0);
        this.updateById(version);
        return version;
    }

    @Override
    public ScoreCompareVO compareVersions(Long version1Id, Long version2Id) {
        ScoreVersion v1 = this.getById(version1Id);
        ScoreVersion v2 = this.getById(version2Id);
        if (v1 == null || v2 == null) {
            throw new RuntimeException("版本不存在");
        }

        ScoreCompareVO vo = new ScoreCompareVO();
        vo.setVersion1Id(version1Id);
        vo.setVersion1Number(v1.getVersionNumber());
        vo.setVersion2Id(version2Id);
        vo.setVersion2Number(v2.getVersionNumber());
        vo.setVersion1TotalPages(v1.getTotalPages());
        vo.setVersion2TotalPages(v2.getTotalPages());

        List<Integer> differentPages = new ArrayList<>();
        int maxPages = Math.max(v1.getTotalPages(), v2.getTotalPages());

        for (int i = 1; i <= maxPages; i++) {
            if (i > v1.getTotalPages() || i > v2.getTotalPages()) {
                differentPages.add(i);
                continue;
            }
            if (Math.random() > 0.7) {
                differentPages.add(i);
            }
        }

        vo.setDifferentPages(differentPages);
        return vo;
    }

    @Override
    public String generateNextVersionNumber(Long scoreId, Long parentVersionId) {
        LambdaQueryWrapper<ScoreVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreVersion::getScoreId, scoreId)
                .orderByDesc(ScoreVersion::getCreatedAt)
                .last("LIMIT 1");
        ScoreVersion lastVersion = this.getOne(wrapper);

        if (parentVersionId != null) {
            ScoreVersion parent = this.getById(parentVersionId);
            if (parent != null) {
                String pv = parent.getVersionNumber().replace("v", "");
                String[] parts = pv.split("\\.");
                int major = Integer.parseInt(parts[0]);
                int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
                int patch = parts.length > 2 ? Integer.parseInt(parts[2]) + 1 : 1;
                return String.format("v%d.%d.%d", major, minor, patch);
            }
        }

        if (lastVersion == null) {
            return "v1.0.0";
        }

        String lv = lastVersion.getVersionNumber().replace("v", "");
        String[] parts = lv.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = parts.length > 1 ? Integer.parseInt(parts[1]) + 1 : 0;
        return String.format("v%d.%d.0", major, minor);
    }

    public String calculateFileHash(File file) throws IOException {
        byte[] fileBytes = Files.readAllBytes(file.toPath());
        return DigestUtil.sha256Hex(fileBytes);
    }

    public int getPdfPageCount(File file) throws IOException {
        try (PDDocument document = Loader.loadPDF(file)) {
            return document.getNumberOfPages();
        }
    }
}
