package com.ai.cloud.wechat.oas.controller;

import java.io.File;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.wechat.oas.api.dto.MaterialDto;
import com.ai.cloud.wechat.oas.converter.MaterialConverter;
import com.ai.cloud.wechat.oas.dao.entity.Material;
import com.ai.cloud.wechat.oas.service.IMaterialService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 素材控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@Slf4j
@RestController
@RequestMapping("/wechat-oa/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final IMaterialService materialService;

    private final MaterialConverter materialConverter;

    /**
     * 分页查询素材列表
     *
     * @param page      页码
     * @param pageSize  每页条数
     * @param accountId 公众号ID
     * @param type      素材类型（可选）
     * @param name      素材名称（可选）
     * @return EnhancedResult<List < MaterialDto>> 素材分页列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/page")
    public EnhancedResult<List<MaterialDto>> getMaterialList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long accountId,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String name) {

        Page<Material> pageObj = new Page<>(page, pageSize);

        QueryWrapper<Material> wrapper = new QueryWrapper<>();
        wrapper.eq("account_id", accountId);
        if (type != null) {
            wrapper.eq("type", type);
        }
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        wrapper.orderByDesc("create_time");

        IPage<Material> materialPage = materialService.page(pageObj, wrapper);

        List<MaterialDto> dtoList =
                materialConverter.toDTOList(materialPage.getRecords());

        return EnhancedResult.successPage(
                dtoList,
                materialPage.getTotal(),
                (int) materialPage.getSize(),
                (int) materialPage.getCurrent());
    }

    /**
     * 查询素材详情
     *
     * @param id 素材ID
     * @return EnhancedResult<MaterialDto> 素材详情
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    @OperationLog(module = "素材管理", type = OperationLog.OperationType.QUERY, description = "查询素材详情")
    public EnhancedResult<MaterialDto> getMaterialById(@PathVariable Long id) {

        Material material = materialService.getById(id);
        if (material == null) {
            return EnhancedResult.notFound("素材不存在");
        }
        return EnhancedResult.success(materialConverter.toDTO(material));
    }

    /**
     * 上传素材
     *
     * @param accountId 公众号ID
     * @param type      素材类型
     * @param name      素材名称
     * @param category  素材分类（可选）
     * @param file      上传的文件
     * @return EnhancedResult<String> 上传结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/upload")
    @OperationLog(
            module = "素材管理",
            type = OperationLog.OperationType.CREATE,
            description = "上传素材",
            recordParams = true)
    public EnhancedResult<String> uploadMaterial(
            @RequestParam Long accountId,
            @RequestParam Integer type,
            @RequestParam String name,
            @RequestParam(required = false) String category,
            @RequestParam("file") MultipartFile file) {

        try {
            // 保存到本地存储（或 OSS）
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            String uploadDir = System.getProperty("user.dir") + "/uploads/materials/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File dest = new File(uploadDir + fileName);
            file.transferTo(dest);

            String fileUrl = "/uploads/materials/" + fileName;

            Material material = new Material();
            material.setAccountId(accountId);
            material.setType(type);
            material.setName(name);
            material.setCategory(category);
            material.setFileSize(file.getSize());
            material.setContentType(file.getContentType());
            material.setFileUrl(fileUrl);
            material.setIsPermanent(0);
            material.setCreateTime(java.time.LocalDateTime.now());

            boolean result = materialService.save(material);
            return result ? EnhancedResult.success("上传成功") : EnhancedResult.error("上传失败");
        } catch (Exception e) {
            log.error("上传素材异常", e);
            return EnhancedResult.error("上传异常: " + e.getMessage());
        }
    }

    /**
     * 上传到微信
     *
     * @param id 素材ID
     * @return EnhancedResult<String> 上传结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/{id}/upload-to-wechat")
    @OperationLog(
            module = "素材管理",
            type = OperationLog.OperationType.UPDATE,
            description = "上传到微信",
            recordParams = true)
    public EnhancedResult<String> uploadToWechat(@PathVariable Long id) {

        boolean result = materialService.uploadToWechat(id);
        return result ? EnhancedResult.success("上传到微信成功") : EnhancedResult.error("上传到微信失败");
    }

    /**
     * 删除素材
     *
     * @param id 素材ID
     * @return EnhancedResult<String> 删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(
            module = "素材管理",
            type = OperationLog.OperationType.DELETE,
            description = "删除素材",
            recordParams = true)
    public EnhancedResult<String> deleteMaterial(@PathVariable Long id) {

        boolean result = materialService.removeById(id);
        return result ? EnhancedResult.success("删除素材成功") : EnhancedResult.error("删除素材失败");
    }

    /**
     * 批量删除素材
     *
     * @param ids 素材ID列表
     * @return EnhancedResult<String> 批量删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @OperationLog(
            module = "素材管理",
            type = OperationLog.OperationType.DELETE,
            description = "批量删除素材")
    public EnhancedResult<String> batchDeleteMaterial(@RequestBody List<Long> ids) {

        boolean result = materialService.removeByIds(ids);
        return result ? EnhancedResult.success("批量删除素材成功") : EnhancedResult.error("批量删除素材失败");
    }

}
