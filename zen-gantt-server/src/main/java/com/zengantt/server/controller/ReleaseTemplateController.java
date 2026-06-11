package com.zengantt.server.controller;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.zengantt.server.dto.request.ReleaseDocCreateRequest;
import com.zengantt.server.dto.response.Result;
import com.zengantt.server.entity.local.ReleaseDoc;
import com.zengantt.server.entity.local.ReleaseTemplate;
import com.zengantt.server.service.ReleaseDocService;
import com.zengantt.server.service.ReleaseTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 发布文档模板管理接口
 */
@RestController
@RequestMapping("/api/v1/release-templates")
@RequiredArgsConstructor
@DS("local")
public class ReleaseTemplateController {

    private final ReleaseTemplateService templateService;
    private final ReleaseDocService releaseDocService;
    private final ReleaseDocController releaseDocController;

    @GetMapping
    public Result<List<ReleaseTemplate>> list() {
        return Result.success(templateService.list());
    }

    @GetMapping("/{id}")
    public Result<ReleaseTemplate> detail(@PathVariable Long id) {
        return Result.success(templateService.getById(id));
    }

    @PostMapping
    public Result<ReleaseTemplate> create(@RequestBody ReleaseTemplate template) {
        template.setIsDefault(0);
        template.setIsSystem(0);
        template.setCreatedBy("system");
        templateService.save(template);
        return Result.success(template);
    }

    @PutMapping("/{id}")
    public Result<ReleaseTemplate> update(@PathVariable Long id, @RequestBody ReleaseTemplate template) {
        template.setId(id);
        templateService.updateById(template);
        return Result.success(templateService.getById(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        templateService.removeById(id);
        return Result.success();
    }

    @PostMapping("/{id}/apply")
    public Result<Object> apply(@PathVariable Long id, @RequestBody ReleaseDocCreateRequest request) {
        ReleaseTemplate template = templateService.getById(id);
        if (template == null) return Result.error("模板不存在");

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
        doc.setCreator("system");
        doc.setContentJson(template.getSectionsJson());
        releaseDocService.save(doc);

        return Result.success(doc.getId());
    }
}
