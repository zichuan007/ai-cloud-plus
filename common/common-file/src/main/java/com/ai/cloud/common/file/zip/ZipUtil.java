package com.ai.cloud.common.file.zip;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 压缩包处理工具 支持多文件流式压缩下载，不占用磁盘临时空间
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
public class ZipUtil {

    private static final Logger log = LoggerFactory.getLogger(ZipUtil.class);
    private static final int BUFFER_SIZE = 2048;

    /**
     * 流式压缩多个文件并下载
     *
     * @param response 响应对象
     * @param fileName 压缩包文件名
     * @param files 文件映射 (Key: 文件名, Value: 输入流)
     */
    public static void streamZipDownload(
            HttpServletResponse response, String fileName, Map<String, InputStream> files) {
        try {
            response.setContentType("application/zip");
            response.setCharacterEncoding("utf-8");
            String encodedName =
                    URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader(
                    "Content-disposition", "attachment;filename*=utf-8''" + encodedName + ".zip");

            try (ZipArchiveOutputStream zous =
                    new ZipArchiveOutputStream(response.getOutputStream())) {
                for (Map.Entry<String, InputStream> entry : files.entrySet()) {
                    String entryName = entry.getKey();
                    InputStream is = entry.getValue();

                    // 使用 try-with-resources 确保每个文件流在处理完后关闭
                    try (InputStream safeIs = is) {
                        ZipArchiveEntry zipEntry = new ZipArchiveEntry(entryName);
                        zous.putArchiveEntry(zipEntry);

                        byte[] buffer = new byte[BUFFER_SIZE];
                        int len;
                        while ((len = safeIs.read(buffer)) != -1) {
                            zous.write(buffer, 0, len);
                        }
                        zous.closeArchiveEntry();
                    } catch (IOException e) {
                        log.error("压缩文件失败: {}", entryName, e);
                        // 继续处理下一个文件，或者抛出异常中断
                        // 这里选择记录日志并继续，保证其他文件能下载
                    }
                }
                zous.finish();
            }
        } catch (IOException e) {
            log.error("Zip 压缩下载失败", e);
            throw new RuntimeException("Zip 压缩下载失败", e);
        }
    }
}
