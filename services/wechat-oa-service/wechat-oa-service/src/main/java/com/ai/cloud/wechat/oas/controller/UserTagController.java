package com.ai.cloud.wechat.oas.controller;

import java.util.List;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.wechat.oas.api.dto.UserTagDto;
import com.ai.cloud.wechat.oas.converter.UserTagConverter;
import com.ai.cloud.wechat.oas.dao.entity.UserTag;
import com.ai.cloud.wechat.oas.service.IUserTagService;

import lombok.RequiredArgsConstructor;

/**
 * 用户标签控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@RestController
@RequestMapping("/wechat-oa/tags")
@RequiredArgsConstructor
public class UserTagController {

    private final IUserTagService userTagService;
    private final UserTagConverter userTagConverter;

    /**
     * 获取标签列表
     *
     * @param accountId 公众号ID
     * @param tagType 标签类型（可选）
     * @return EnhancedResult<List<UserTagDto>> 用户标签列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/list")
    public EnhancedResult<List<UserTagDto>> getTagList(
            @RequestParam Long accountId, @RequestParam(required = false) Integer tagType) {

        QueryWrapper<UserTag> wrapper = new QueryWrapper<>();
        wrapper.eq("account_id", accountId);
        if (tagType != null) {
            wrapper.eq("tag_type", tagType);
        }
        wrapper.orderByDesc("create_time");

        List<UserTag> tags = userTagService.list(wrapper);
        List<UserTagDto> dtoList =
                userTagConverter.toDTOList(tags);

        return EnhancedResult.success(dtoList);
    }

    /**
     * 查询标签详情
     *
     * @param id 标签ID
     * @return EnhancedResult<UserTagDto> 标签详情
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    @OperationLog(module = "标签管理", type = OperationLog.OperationType.QUERY, description = "查询标签详情")
    public EnhancedResult<UserTagDto> getTagById(@PathVariable Long id) {
        UserTag tag = userTagService.getById(id);
        if (tag == null) {
            return EnhancedResult.notFound("标签不存在");
        }
        return EnhancedResult.success(userTagConverter.toDTO(tag));
    }

    /**
     * 新增标签
     *
     * @param tag 标签信息
     * @return EnhancedResult<String> 新增结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping
    @OperationLog(
            module = "标签管理",
            type = OperationLog.OperationType.CREATE,
            description = "新增标签",
            recordParams = true)
    public EnhancedResult<String> addTag(@Valid @RequestBody UserTag tag) {
        boolean result = userTagService.save(tag);
        return result ? EnhancedResult.success("新增标签成功") : EnhancedResult.error("新增标签失败");
    }

    /**
     * 更新标签
     *
     * @param id 标签ID
     * @param tag 标签更新信息
     * @return EnhancedResult<String> 更新结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}")
    @OperationLog(
            module = "标签管理",
            type = OperationLog.OperationType.UPDATE,
            description = "更新标签",
            recordParams = true)
    public EnhancedResult<String> updateTag(@PathVariable Long id, @RequestBody UserTag tag) {
        UserTag existing = userTagService.getById(id);
        if (existing == null) {
            return EnhancedResult.notFound("标签不存在");
        }
        tag.setId(id);
        tag.setDataVersion(existing.getDataVersion());
        boolean result = userTagService.updateById(tag);
        return result ? EnhancedResult.success("更新标签成功") : EnhancedResult.error("更新标签失败");
    }

    /**
     * 删除标签
     *
     * @param id 标签ID
     * @return EnhancedResult<String> 删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(
            module = "标签管理",
            type = OperationLog.OperationType.DELETE,
            description = "删除标签",
            recordParams = true)
    public EnhancedResult<String> deleteTag(@PathVariable Long id) {
        boolean result = userTagService.removeById(id);
        return result ? EnhancedResult.success("删除标签成功") : EnhancedResult.error("删除标签失败");
    }

    /**
     * 批量删除标签
     *
     * @param ids 标签ID列表
     * @return EnhancedResult<String> 批量删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @OperationLog(
            module = "标签管理",
            type = OperationLog.OperationType.DELETE,
            description = "批量删除标签")
    public EnhancedResult<String> batchDeleteTag(@RequestBody List<Long> ids) {
        boolean result = userTagService.removeByIds(ids);
        return result ? EnhancedResult.success("批量删除标签成功") : EnhancedResult.error("批量删除标签失败");
    }

    /**
     * 同步微信标签
     *
     * @param accountId 公众号ID
     * @return EnhancedResult<String> 同步结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/sync")
    @OperationLog(
            module = "标签管理",
            type = OperationLog.OperationType.UPDATE,
            description = "同步微信标签",
            recordParams = true)
    public EnhancedResult<String> syncTags(@RequestParam Long accountId) {
        boolean result = userTagService.syncTagsFromWechat(accountId);
        return result ? EnhancedResult.success("同步标签成功") : EnhancedResult.error("同步标签失败");
    }
}
