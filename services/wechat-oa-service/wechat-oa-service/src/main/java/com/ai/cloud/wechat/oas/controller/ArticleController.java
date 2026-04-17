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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.ai.cloud.common.core.response.EnhancedResult;
import com.ai.cloud.common.log.annotation.OperationLog;
import com.ai.cloud.wechat.oas.api.dto.ArticleDto;
import com.ai.cloud.wechat.oas.converter.ArticleConverter;
import com.ai.cloud.wechat.oas.dao.entity.Article;
import com.ai.cloud.wechat.oas.service.IArticleService;

import lombok.RequiredArgsConstructor;

/**
 * 图文文章控制器
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-17 00:00
 */
@RestController
@RequestMapping("/wechat-oa/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final IArticleService articleService;
    private final ArticleConverter articleConverter;

    /**
     * 分页查询图文列表
     *
     * @param page 页码
     * @param pageSize 每页条数
     * @param accountId 公众号ID
     * @param title 标题（可选）
     * @param status 状态（可选）
     * @return EnhancedResult<List<ArticleDto>> 图文分页列表
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/page")
    public EnhancedResult<List<ArticleDto>> getArticleList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Long accountId,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {

        Page<Article> pageObj = new Page<>(page, pageSize);

        QueryWrapper<Article> wrapper = new QueryWrapper<>();
        wrapper.eq("account_id", accountId);
        if (title != null && !title.isEmpty()) {
            wrapper.like("title", title);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");

        IPage<Article> articlePage = articleService.page(pageObj, wrapper);

        List<ArticleDto> dtoList =
                articleConverter.toDTOList(articlePage.getRecords());

        return EnhancedResult.successPage(
                dtoList,
                articlePage.getTotal(),
                (int) articlePage.getSize(),
                (int) articlePage.getCurrent());
    }

    /**
     * 查询图文详情
     *
     * @param id 图文ID
     * @return EnhancedResult<ArticleDto> 图文详情
     * @author libin
     * @date 2026-04-17 00:00
     */
    @GetMapping("/{id}")
    @OperationLog(module = "图文管理", type = OperationLog.OperationType.QUERY, description = "查询图文详情")
    public EnhancedResult<ArticleDto> getArticleById(@PathVariable Long id) {
        Article article = articleService.getById(id);
        if (article == null) {
            return EnhancedResult.notFound("图文不存在");
        }
        return EnhancedResult.success(articleConverter.toDTO(article));
    }

    /**
     * 保存草稿
     *
     * @param article 图文信息
     * @return EnhancedResult<String> 保存结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/draft")
    @OperationLog(
            module = "图文管理",
            type = OperationLog.OperationType.CREATE,
            description = "保存草稿",
            recordParams = true)
    public EnhancedResult<String> saveDraft(@RequestBody Article article) {
        boolean result = articleService.saveDraft(article);
        return result ? EnhancedResult.success("保存草稿成功") : EnhancedResult.error("保存草稿失败");
    }

    /**
     * 新增/更新图文
     *
     * @param article 图文信息
     * @return EnhancedResult<String> 新增结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping
    @OperationLog(
            module = "图文管理",
            type = OperationLog.OperationType.CREATE,
            description = "新增图文",
            recordParams = true)
    public EnhancedResult<String> addArticle(@Valid @RequestBody Article article) {
        boolean result = articleService.save(article);
        return result ? EnhancedResult.success("新增图文成功") : EnhancedResult.error("新增图文失败");
    }

    /**
     * 更新图文
     *
     * @param id 图文ID
     * @param article 图文更新信息
     * @return EnhancedResult<String> 更新结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PutMapping("/{id}")
    @OperationLog(
            module = "图文管理",
            type = OperationLog.OperationType.UPDATE,
            description = "更新图文",
            recordParams = true)
    public EnhancedResult<String> updateArticle(
            @PathVariable Long id, @RequestBody Article article) {
        Article existing = articleService.getById(id);
        if (existing == null) {
            return EnhancedResult.notFound("图文不存在");
        }
        article.setId(id);
        article.setDataVersion(existing.getDataVersion());
        boolean result = articleService.updateById(article);
        return result ? EnhancedResult.success("更新图文成功") : EnhancedResult.error("更新图文失败");
    }

    /**
     * 发布图文
     *
     * @param id 图文ID
     * @return EnhancedResult<String> 发布结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/{id}/publish")
    @OperationLog(
            module = "图文管理",
            type = OperationLog.OperationType.UPDATE,
            description = "发布图文",
            recordParams = true)
    public EnhancedResult<String> publishArticle(@PathVariable Long id) {
        boolean result = articleService.publishArticle(id);
        return result ? EnhancedResult.success("发布成功") : EnhancedResult.error("发布失败");
    }

    /**
     * 删除图文
     *
     * @param id 图文ID
     * @return EnhancedResult<String> 删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @DeleteMapping("/{id}")
    @OperationLog(
            module = "图文管理",
            type = OperationLog.OperationType.DELETE,
            description = "删除图文",
            recordParams = true)
    public EnhancedResult<String> deleteArticle(@PathVariable Long id) {
        boolean result = articleService.removeById(id);
        return result ? EnhancedResult.success("删除图文成功") : EnhancedResult.error("删除图文失败");
    }

    /**
     * 批量删除图文
     *
     * @param ids 图文ID列表
     * @return EnhancedResult<String> 批量删除结果消息
     * @author libin
     * @date 2026-04-17 00:00
     */
    @PostMapping("/batch-delete")
    @OperationLog(
            module = "图文管理",
            type = OperationLog.OperationType.DELETE,
            description = "批量删除图文")
    public EnhancedResult<String> batchDeleteArticle(@RequestBody List<Long> ids) {
        boolean result = articleService.removeByIds(ids);
        return result ? EnhancedResult.success("批量删除图文成功") : EnhancedResult.error("批量删除图文失败");
    }
}
