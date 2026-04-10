package com.ai.cloud.common.file.util;

import java.io.IOException;
import java.io.InputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件类型校验工具 基于文件头 Magic Number 进行校验，防止恶意文件伪装
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
public class FileTypeValidator {

    private static final Logger log = LoggerFactory.getLogger(FileTypeValidator.class);

    /** 校验是否为有效的 Excel 文件 */
    public static boolean isValidExcelFile(MultipartFile file) {
        return isValidExcelFile(file, false);
    }

    /**
     * 校验是否为有效的 Excel 文件
     *
     * @param strict 是否严格模式 (仅允许 .xlsx)
     */
    public static boolean isValidExcelFile(MultipartFile file, boolean strict) {
        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[4];
            int read = is.read(header);
            if (read < 4) return false;

            // .xlsx (ZIP 格式): 50 4B 03 04
            if (header[0] == 0x50 && header[1] == 0x4B && header[2] == 0x03 && header[3] == 0x04) {
                return true;
            }

            if (!strict) {
                // .xls (OLE2 格式): D0 CF 11 E0
                if (header[0] == (byte) 0xD0
                        && header[1] == (byte) 0xCF
                        && header[2] == 0x11
                        && header[3] == (byte) 0xE0) {
                    return true;
                }
            }
        } catch (IOException e) {
            log.error("文件流读取失败", e);
        }
        return false;
    }

    /** 校验是否为有效的 PDF 文件 */
    public static boolean isValidPdfFile(MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[4];
            int read = is.read(header);
            if (read < 4) return false;
            // PDF: 25 50 44 46 (%PDF)
            return header[0] == 0x25 && header[1] == 0x50 && header[2] == 0x44 && header[3] == 0x46;
        } catch (IOException e) {
            log.error("文件流读取失败", e);
        }
        return false;
    }
}
