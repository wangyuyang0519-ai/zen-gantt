package com.zengantt.server.controller;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zengantt.server.dto.request.*;
import com.zengantt.server.dto.response.*;
import com.zengantt.server.entity.local.*;
import com.zengantt.server.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 发布文档管理接口
 */
@RestController
@RequestMapping("/api/v1/releases")
@RequiredArgsConstructor
@DS("local")
public class ReleaseDocController {

    private final ReleaseDocService releaseDocService;
    private final ReleaseDocSectionService sectionService;
    private final ReleaseFactoryService factoryService;
    private final ReleaseCodeMergeService mergeService;
    private final ReleaseDbScriptService dbScriptService;
    private final ReleaseMiddlewareConfigService middlewareConfigService;
    private final ReleaseTemplateService templateService;
    private final SqlValidateService sqlValidateService;
    private final StoryService storyService;

    // ==================== 发布文档主接口 ====================

    @GetMapping
    public Result<Page<ReleaseDocListDTO>> list(ReleaseDocQueryRequest request) {
        LambdaQueryWrapper<ReleaseDoc> wrapper = new LambdaQueryWrapper<>();
        if (request.getVersion() != null && !request.getVersion().isEmpty()) {
            wrapper.like(ReleaseDoc::getVersion, request.getVersion());
        }
        if (request.getPublishStatus() != null && !request.getPublishStatus().isEmpty()) {
            wrapper.eq(ReleaseDoc::getPublishStatus, request.getPublishStatus());
        }
        if (request.getZentaoProjectId() != null) {
            wrapper.eq(ReleaseDoc::getZentaoProjectId, request.getZentaoProjectId());
        }
        if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
            wrapper.and(w -> w.like(ReleaseDoc::getTitle, request.getKeyword())
                    .or().like(ReleaseDoc::getDocNo, request.getKeyword()));
        }
        wrapper.orderByDesc(ReleaseDoc::getId);

        Page<ReleaseDoc> pageResult = releaseDocService.page(new Page<>(request.getPage(), request.getSize()), wrapper);
        List<ReleaseDocListDTO> dtoList = pageResult.getRecords().stream().map(doc -> {
            ReleaseDocListDTO dto = new ReleaseDocListDTO();
            BeanUtils.copyProperties(doc, dto);
            return dto;
        }).collect(Collectors.toList());

        Page<ReleaseDocListDTO> result = new Page<>();
        result.setRecords(dtoList);
        result.setTotal(pageResult.getTotal());
        result.setSize(pageResult.getSize());
        result.setCurrent(pageResult.getCurrent());
        result.setPages(pageResult.getPages());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<ReleaseDocDetailDTO> detail(@PathVariable Long id) {
        ReleaseDoc doc = releaseDocService.getById(id);
        if (doc == null) {
            return Result.error("发布文档不存在");
        }
        ReleaseDocDetailDTO dto = new ReleaseDocDetailDTO();
        BeanUtils.copyProperties(doc, dto);

        // 加载关联数据
        dto.setSections(loadSections(id));
        dto.setFactories(loadFactories(id));
        dto.setMerges(loadMerges(id));
        dto.setDbScripts(loadDbScripts(id));
        dto.setMiddlewareConfigs(loadMiddlewareConfigs(id));

        return Result.success(dto);
    }

    @PostMapping
    public Result<ReleaseDocDetailDTO> create(@RequestBody ReleaseDocCreateRequest request) {
        ReleaseDoc doc = new ReleaseDoc();
        doc.setTitle(request.getTitle());
        doc.setVersion(request.getVersion());
        doc.setDocNo("IMS-3.0-" + request.getVersion());
        doc.setZentaoProjectId(request.getZentaoProjectId());
        doc.setZentaoExecutionId(request.getZentaoExecutionId());
        doc.setZentaoProductId(request.getZentaoProductId());
        doc.setPublishType(request.getPublishType() != null ? request.getPublishType() : "standard");
        doc.setPlanPublishDate(request.getPlanPublishDate());
        doc.setPublisher(request.getPublisher());
        doc.setPublishStatus("draft");
        doc.setCreator("system"); // TODO: 从登录用户获取
        doc.setContentJson("{}");

        releaseDocService.save(doc);

        // 初始化标准章节
        initStandardSections(doc.getId(), request.getTemplateId());

        return detail(doc.getId());
    }

    @PutMapping("/{id}")
    public Result<ReleaseDocDetailDTO> update(@PathVariable Long id, @RequestBody ReleaseDocUpdateRequest request) {
        ReleaseDoc doc = releaseDocService.getById(id);
        if (doc == null) {
            return Result.error("发布文档不存在");
        }
        if (request.getTitle() != null) doc.setTitle(request.getTitle());
        if (request.getVersion() != null) doc.setVersion(request.getVersion());
        if (request.getPlanPublishDate() != null) doc.setPlanPublishDate(request.getPlanPublishDate());
        if (request.getPublisher() != null) doc.setPublisher(request.getPublisher());
        if (request.getContentJson() != null) doc.setContentJson(request.getContentJson());
        if (request.getStoryIds() != null) doc.setStoryIds(request.getStoryIds());
        if (request.getTaskIds() != null) doc.setTaskIds(request.getTaskIds());

        releaseDocService.updateById(doc);
        return detail(id);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        releaseDocService.removeById(id);
        // 级联删除关联数据
        sectionService.remove(new LambdaQueryWrapper<ReleaseDocSection>().eq(ReleaseDocSection::getDocId, id));
        factoryService.remove(new LambdaQueryWrapper<ReleaseFactory>().eq(ReleaseFactory::getDocId, id));
        mergeService.remove(new LambdaQueryWrapper<ReleaseCodeMerge>().eq(ReleaseCodeMerge::getDocId, id));
        dbScriptService.remove(new LambdaQueryWrapper<ReleaseDbScript>().eq(ReleaseDbScript::getDocId, id));
        middlewareConfigService.remove(new LambdaQueryWrapper<ReleaseMiddlewareConfig>().eq(ReleaseMiddlewareConfig::getDocId, id));
        return Result.success();
    }

    @PostMapping("/{id}/publish")
    public Result<ReleaseDocDetailDTO> publish(@PathVariable Long id) {
        ReleaseDoc doc = releaseDocService.getById(id);
        if (doc == null) return Result.error("发布文档不存在");
        doc.setPublishStatus("published");
        doc.setActualPublishDate(LocalDateTime.now().toLocalDate());
        releaseDocService.updateById(doc);
        return detail(id);
    }

    @PostMapping("/{id}/rollback")
    public Result<ReleaseDocDetailDTO> rollback(@PathVariable Long id) {
        ReleaseDoc doc = releaseDocService.getById(id);
        if (doc == null) return Result.error("发布文档不存在");
        doc.setPublishStatus("rolled_back");
        releaseDocService.updateById(doc);
        return detail(id);
    }

    // ==================== 章节接口 ====================

    @GetMapping("/{id}/sections")
    public Result<List<ReleaseDocSectionDTO>> listSections(@PathVariable Long id) {
        return Result.success(loadSections(id));
    }

    @PostMapping("/{id}/sections")
    public Result<ReleaseDocSectionDTO> addSection(@PathVariable Long id, @RequestBody ReleaseSectionCreateRequest request) {
        // 计算章节编号
        String sectionNo = generateSectionNo(id, request.getParentSectionNo());

        ReleaseDocSection section = new ReleaseDocSection();
        section.setDocId(id);
        section.setSectionNo(sectionNo);
        section.setSectionTitle(request.getSectionTitle());
        section.setParentSectionNo(request.getParentSectionNo());
        section.setIsStandard(0);
        section.setIsCustom(1);
        section.setOwner(request.getOwner());
        section.setContentType(request.getContentType());
        section.setContentJson(request.getContentJson());
        section.setScriptContent(request.getScriptContent());
        section.setScriptType(request.getScriptType());
        section.setRemark(request.getRemark());
        section.setExecStatus("pending");
        section.setSortOrder(0);

        sectionService.save(section);

        ReleaseDocSectionDTO dto = new ReleaseDocSectionDTO();
        BeanUtils.copyProperties(section, dto);
        return Result.success(dto);
    }

    @PutMapping("/{id}/sections/{sectionNo}")
    public Result<ReleaseDocSectionDTO> updateSection(@PathVariable Long id, @PathVariable String sectionNo,
                                                       @RequestBody ReleaseSectionCreateRequest request) {
        LambdaQueryWrapper<ReleaseDocSection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReleaseDocSection::getDocId, id).eq(ReleaseDocSection::getSectionNo, sectionNo);
        ReleaseDocSection section = sectionService.getOne(wrapper);
        if (section == null) return Result.error("章节不存在");

        if (request.getSectionTitle() != null) section.setSectionTitle(request.getSectionTitle());
        if (request.getOwner() != null) section.setOwner(request.getOwner());
        if (request.getContentType() != null) section.setContentType(request.getContentType());
        if (request.getContentJson() != null) section.setContentJson(request.getContentJson());
        if (request.getScriptContent() != null) section.setScriptContent(request.getScriptContent());
        if (request.getScriptType() != null) section.setScriptType(request.getScriptType());
        if (request.getRemark() != null) section.setRemark(request.getRemark());

        sectionService.updateById(section);

        ReleaseDocSectionDTO dto = new ReleaseDocSectionDTO();
        BeanUtils.copyProperties(section, dto);
        return Result.success(dto);
    }

    @DeleteMapping("/{id}/sections/{sectionNo}")
    public Result<Void> deleteSection(@PathVariable Long id, @PathVariable String sectionNo) {
        LambdaQueryWrapper<ReleaseDocSection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReleaseDocSection::getDocId, id).eq(ReleaseDocSection::getSectionNo, sectionNo).eq(ReleaseDocSection::getIsCustom, 1);
        sectionService.remove(wrapper);
        return Result.success();
    }

    @PostMapping("/{id}/sections/{sectionNo}/exec")
    public Result<ReleaseDocSectionDTO> execSection(@PathVariable Long id, @PathVariable String sectionNo,
                                                     @RequestParam String status, @RequestParam(required = false) String result) {
        LambdaQueryWrapper<ReleaseDocSection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReleaseDocSection::getDocId, id).eq(ReleaseDocSection::getSectionNo, sectionNo);
        ReleaseDocSection section = sectionService.getOne(wrapper);
        if (section == null) return Result.error("章节不存在");

        section.setExecStatus(status);
        if (result != null) section.setExecResult(result);
        if ("executed".equals(status)) section.setExecTime(LocalDateTime.now());

        sectionService.updateById(section);

        ReleaseDocSectionDTO dto = new ReleaseDocSectionDTO();
        BeanUtils.copyProperties(section, dto);
        return Result.success(dto);
    }

    // ==================== 工厂列表接口 ====================

    @GetMapping("/{id}/factories")
    public Result<List<ReleaseFactoryDTO>> listFactories(@PathVariable Long id) {
        return Result.success(loadFactories(id));
    }

    @PostMapping("/{id}/factories")
    public Result<ReleaseFactoryDTO> addFactory(@PathVariable Long id, @RequestBody ReleaseFactory factory) {
        factory.setDocId(id);
        factory.setPublishStatus("pending");
        factoryService.save(factory);
        ReleaseFactoryDTO dto = new ReleaseFactoryDTO();
        BeanUtils.copyProperties(factory, dto);
        return Result.success(dto);
    }

    @PutMapping("/{id}/factories/{factoryId}")
    public Result<ReleaseFactoryDTO> updateFactory(@PathVariable Long id, @PathVariable Long factoryId,
                                                      @RequestBody ReleaseFactory factory) {
        factory.setId(factoryId);
        factory.setDocId(id);
        factoryService.updateById(factory);
        ReleaseFactory updated = factoryService.getById(factoryId);
        ReleaseFactoryDTO dto = new ReleaseFactoryDTO();
        BeanUtils.copyProperties(updated, dto);
        return Result.success(dto);
    }

    @DeleteMapping("/{id}/factories/{factoryId}")
    public Result<Void> deleteFactory(@PathVariable Long id, @PathVariable Long factoryId) {
        factoryService.removeById(factoryId);
        return Result.success();
    }

    // ==================== 代码合并接口 ====================

    @GetMapping("/{id}/merges")
    public Result<List<ReleaseCodeMergeDTO>> listMerges(@PathVariable Long id) {
        return Result.success(loadMerges(id));
    }

    @PostMapping("/{id}/merges")
    public Result<ReleaseCodeMergeDTO> addMerge(@PathVariable Long id, @RequestBody ReleaseCodeMerge merge) {
        merge.setDocId(id);
        merge.setMergeStatus("pending");
        merge.setApiPackStatus("pending");
        mergeService.save(merge);
        ReleaseCodeMergeDTO dto = new ReleaseCodeMergeDTO();
        BeanUtils.copyProperties(merge, dto);
        return Result.success(dto);
    }

    @PutMapping("/{id}/merges/{mergeId}")
    public Result<ReleaseCodeMergeDTO> updateMerge(@PathVariable Long id, @PathVariable Long mergeId,
                                                      @RequestBody ReleaseCodeMerge merge) {
        merge.setId(mergeId);
        merge.setDocId(id);
        mergeService.updateById(merge);
        ReleaseCodeMerge updated = mergeService.getById(mergeId);
        ReleaseCodeMergeDTO dto = new ReleaseCodeMergeDTO();
        BeanUtils.copyProperties(updated, dto);
        return Result.success(dto);
    }

    @DeleteMapping("/{id}/merges/{mergeId}")
    public Result<Void> deleteMerge(@PathVariable Long id, @PathVariable Long mergeId) {
        mergeService.removeById(mergeId);
        return Result.success();
    }

    // ==================== 数据库脚本接口 ====================

    @GetMapping("/{id}/db-scripts")
    public Result<List<ReleaseDbScriptDTO>> listDbScripts(@PathVariable Long id) {
        return Result.success(loadDbScripts(id));
    }

    @PostMapping("/{id}/db-scripts")
    public Result<ReleaseDbScriptDTO> addDbScript(@PathVariable Long id, @RequestBody ReleaseDbScriptRequest request) {
        ReleaseDbScript script = new ReleaseDbScript();
        script.setDocId(id);
        script.setScriptType(request.getScriptType());
        script.setDbName(request.getDbName());
        script.setDbEnv(request.getDbEnv());
        script.setScriptContent(request.getScriptContent());
        script.setValidateStatus("unvalidated");
        script.setExecStatus("pending");
        script.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        dbScriptService.save(script);

        ReleaseDbScriptDTO dto = new ReleaseDbScriptDTO();
        BeanUtils.copyProperties(script, dto);
        return Result.success(dto);
    }

    @PutMapping("/{id}/db-scripts/{scriptId}")
    public Result<ReleaseDbScriptDTO> updateDbScript(@PathVariable Long id, @PathVariable Long scriptId,
                                                       @RequestBody ReleaseDbScriptRequest request) {
        ReleaseDbScript script = dbScriptService.getById(scriptId);
        if (script == null || !script.getDocId().equals(id)) {
            return Result.error("脚本不存在");
        }
        if (request.getScriptType() != null) script.setScriptType(request.getScriptType());
        if (request.getDbName() != null) script.setDbName(request.getDbName());
        if (request.getDbEnv() != null) script.setDbEnv(request.getDbEnv());
        if (request.getScriptContent() != null) {
            script.setScriptContent(request.getScriptContent());
            script.setValidateStatus("unvalidated"); // 内容变更后重置校验状态
        }
        if (request.getSortOrder() != null) script.setSortOrder(request.getSortOrder());

        dbScriptService.updateById(script);
        ReleaseDbScriptDTO dto = new ReleaseDbScriptDTO();
        BeanUtils.copyProperties(script, dto);
        return Result.success(dto);
    }

    @DeleteMapping("/{id}/db-scripts/{scriptId}")
    public Result<Void> deleteDbScript(@PathVariable Long id, @PathVariable Long scriptId) {
        dbScriptService.removeById(scriptId);
        return Result.success();
    }

    @PostMapping("/{id}/db-scripts/{scriptId}/validate")
    public Result<SqlValidateResultDTO> validateDbScript(@PathVariable Long id, @PathVariable Long scriptId) {
        ReleaseDbScript script = dbScriptService.getById(scriptId);
        if (script == null || !script.getDocId().equals(id)) {
            return Result.error("脚本不存在");
        }

        SqlValidateResultDTO validateResult = sqlValidateService.validate(script.getScriptContent());

        // 更新校验状态
        script.setValidateStatus(validateResult.getValid() ? "valid" : "invalid");
        script.setValidateMessage(validateResult.getMessage());
        script.setValidatedAt(LocalDateTime.now());
        dbScriptService.updateById(script);

        return Result.success(validateResult);
    }

    // ==================== 中间件配置接口 ====================

    @GetMapping("/{id}/middleware-configs")
    public Result<List<ReleaseMiddlewareConfigDTO>> listMiddlewareConfigs(@PathVariable Long id) {
        return Result.success(loadMiddlewareConfigs(id));
    }

    @PostMapping("/{id}/middleware-configs")
    public Result<ReleaseMiddlewareConfigDTO> addMiddlewareConfig(@PathVariable Long id, @RequestBody ReleaseMiddlewareConfig config) {
        config.setDocId(id);
        config.setExecStatus("pending");
        middlewareConfigService.save(config);
        ReleaseMiddlewareConfigDTO dto = new ReleaseMiddlewareConfigDTO();
        BeanUtils.copyProperties(config, dto);
        return Result.success(dto);
    }

    @PutMapping("/{id}/middleware-configs/{configId}")
    public Result<ReleaseMiddlewareConfigDTO> updateMiddlewareConfig(@PathVariable Long id, @PathVariable Long configId,
                                                                       @RequestBody ReleaseMiddlewareConfig config) {
        config.setId(configId);
        config.setDocId(id);
        middlewareConfigService.updateById(config);
        ReleaseMiddlewareConfig updated = middlewareConfigService.getById(configId);
        ReleaseMiddlewareConfigDTO dto = new ReleaseMiddlewareConfigDTO();
        BeanUtils.copyProperties(updated, dto);
        return Result.success(dto);
    }

    @DeleteMapping("/{id}/middleware-configs/{configId}")
    public Result<Void> deleteMiddlewareConfig(@PathVariable Long id, @PathVariable Long configId) {
        middlewareConfigService.removeById(configId);
        return Result.success();
    }

    // ==================== 模板接口（已迁移到 ReleaseTemplateController）====================

    // ==================== 禅道数据联动 ====================

    @GetMapping("/{id}/stories")
    public Result<List<StoryDTO>> listStories(@PathVariable Long id) {
        ReleaseDoc doc = releaseDocService.getById(id);
        if (doc == null || doc.getZentaoExecutionId() == null) {
            return Result.success();
        }
        // TODO: 从禅道查询该迭代下的需求列表
        return Result.success();
    }

    // ==================== 私有方法 ====================

    private List<ReleaseDocSectionDTO> loadSections(Long docId) {
        LambdaQueryWrapper<ReleaseDocSection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReleaseDocSection::getDocId, docId).orderByAsc(ReleaseDocSection::getSortOrder);
        return sectionService.list(wrapper).stream().map(s -> {
            ReleaseDocSectionDTO dto = new ReleaseDocSectionDTO();
            BeanUtils.copyProperties(s, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    private List<ReleaseFactoryDTO> loadFactories(Long docId) {
        LambdaQueryWrapper<ReleaseFactory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReleaseFactory::getDocId, docId).orderByAsc(ReleaseFactory::getSortOrder);
        return factoryService.list(wrapper).stream().map(f -> {
            ReleaseFactoryDTO dto = new ReleaseFactoryDTO();
            BeanUtils.copyProperties(f, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    private List<ReleaseCodeMergeDTO> loadMerges(Long docId) {
        LambdaQueryWrapper<ReleaseCodeMerge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReleaseCodeMerge::getDocId, docId).orderByAsc(ReleaseCodeMerge::getSortOrder);
        return mergeService.list(wrapper).stream().map(m -> {
            ReleaseCodeMergeDTO dto = new ReleaseCodeMergeDTO();
            BeanUtils.copyProperties(m, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    private List<ReleaseDbScriptDTO> loadDbScripts(Long docId) {
        LambdaQueryWrapper<ReleaseDbScript> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReleaseDbScript::getDocId, docId).orderByAsc(ReleaseDbScript::getSortOrder);
        return dbScriptService.list(wrapper).stream().map(s -> {
            ReleaseDbScriptDTO dto = new ReleaseDbScriptDTO();
            BeanUtils.copyProperties(s, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    private List<ReleaseMiddlewareConfigDTO> loadMiddlewareConfigs(Long docId) {
        LambdaQueryWrapper<ReleaseMiddlewareConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReleaseMiddlewareConfig::getDocId, docId).orderByAsc(ReleaseMiddlewareConfig::getSortOrder);
        return middlewareConfigService.list(wrapper).stream().map(c -> {
            ReleaseMiddlewareConfigDTO dto = new ReleaseMiddlewareConfigDTO();
            BeanUtils.copyProperties(c, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    private void initStandardSections(Long docId, Long templateId) {
        if (templateId != null) {
            ReleaseTemplate template = templateService.getById(templateId);
            if (template != null) {
                initSectionsFromTemplate(docId, template.getSectionsJson());
                return;
            }
        }
        // 使用默认标准章节
        initDefaultSections(docId);
    }

    private void initDefaultSections(Long docId) {
        String[][] sections = {
                {"1", "升级内容", null, "1"},
                {"1.1", "需求列表", "1", "1"},
                {"1.2", "发布工厂列表", "1", "1"},
                {"1.3", "测试报告", "1", "1"},
                {"2", "代码合并", null, "1"},
                {"2.1", "后端合并", "2", "1"},
                {"2.2", "前端合并", "2", "1"},
                {"3", "升级操作步骤", null, "1"},
                {"3.1", "数据库相关升级", "3", "1"},
                {"3.1.1", "数据库DDL", "3.1", "1"},
                {"3.1.2", "数据库DML", "3.1", "1"},
                {"3.1.3", "定时任务", "3.1", "1"},
                {"3.1.4", "打印模版同步", "3.1", "1"},
                {"3.2", "中间件相关升级", "3", "1"},
                {"3.2.1", "NACOS配置中心", "3.2", "1"},
                {"3.2.2", "RabbitMQ消息队列", "3.2", "1"},
                {"3.3", "应用发布", "3", "1"},
                {"3.4", "系统基础数据维护", "3", "1"},
                {"3.4.1", "租户统一管理操作", "3.4", "1"},
                {"3.4.2", "WMS-PDA卡片弹框配置", "3.4", "1"},
                {"3.5", "产品&实施验收", "3", "1"},
                {"4", "回滚操作步骤", null, "1"}
        };

        int sortOrder = 0;
        for (String[] s : sections) {
            ReleaseDocSection section = new ReleaseDocSection();
            section.setDocId(docId);
            section.setSectionNo(s[0]);
            section.setSectionTitle(s[1]);
            section.setParentSectionNo(s[2]);
            section.setIsStandard(1);
            section.setIsCustom(0);
            section.setContentType("richtext");
            section.setContentJson("{}");
            section.setSortOrder(sortOrder++);
            sectionService.save(section);
        }
    }

    private void initSectionsFromTemplate(Long docId, String sectionsJson) {
        // TODO: 解析 sectionsJson 并创建章节
        // 简化：先使用默认章节
        initDefaultSections(docId);
    }

    private String generateSectionNo(Long docId, String parentSectionNo) {
        LambdaQueryWrapper<ReleaseDocSection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReleaseDocSection::getDocId, docId);
        if (parentSectionNo != null) {
            wrapper.eq(ReleaseDocSection::getParentSectionNo, parentSectionNo);
        } else {
            wrapper.isNull(ReleaseDocSection::getParentSectionNo);
        }
        long count = sectionService.count(wrapper);
        if (parentSectionNo != null) {
            return parentSectionNo + "." + (count + 1);
        } else {
            return String.valueOf(count + 1);
        }
    }
}
