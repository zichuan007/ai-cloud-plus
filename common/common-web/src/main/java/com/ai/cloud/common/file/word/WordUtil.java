package com.ai.cloud.common.file.word;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.deepoove.poi.XWPFTemplate;

/**
 * Word 处理工具 基于 poi-tl 实现强大的 Word 模板渲染
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
public class WordUtil {

    private static final Logger log = LoggerFactory.getLogger(WordUtil.class);

    /** 🌟🌟 渲染 Word 模板并下载 支持文本替换、图片插入、表格循环等复杂场景 */
    public static void renderAndDownload(
            HttpServletResponse response,
            String fileName,
            InputStream templateIn,
            Map<String, Object> data) {
        XWPFTemplate template = null;
        try {
            response.setContentType(
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
            response.setCharacterEncoding("utf-8");
            String encodedName =
                    URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader(
                    "Content-disposition", "attachment;filename*=utf-8''" + encodedName + ".docx");

            // 使用 poi-tl 渲染
            template = XWPFTemplate.compile(templateIn).render(data);
            template.write(response.getOutputStream());
        } catch (IOException e) {
            log.error("Word 模板渲染失败", e);
            throw new RuntimeException("Word 模板渲染失败", e);
        } finally {
            // 确保模板对象被关闭，释放底层资源
            if (template != null) {
                try {
                    template.close();
                } catch (IOException e) {
                    log.warn("Word 模板关闭异常", e);
                }
            }
            // 注意：templateIn 输入流应由调用者负责关闭
        }
    }
}
