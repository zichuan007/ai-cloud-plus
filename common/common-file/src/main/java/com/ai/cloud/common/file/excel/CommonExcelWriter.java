package com.ai.cloud.common.file.excel;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;

/**
 * Excel 流式写入器 专为大数据量导出设计，支持流式追加和自动分 Sheet
 *
 * <p>使用场景： 1. 数据库分页查询，每次查询 1 万条，循环写入 Excel。 2. 数据量超过 100 万，自动切分到 Sheet2, Sheet3...
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
public class CommonExcelWriter implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(CommonExcelWriter.class);

    private final HttpServletResponse response;
    private final String fileName;
    private final Class<?> clazz;
    private final int maxRowsPerSheet;

    private com.alibaba.excel.ExcelWriter excelWriter;
    private WriteSheet currentWriteSheet;
    private int currentSheetIndex = 1;
    private int currentSheetRowCount = 0;

    /**
     * 构造函数
     *
     * @param response HTTP 响应对象
     * @param fileName 文件名
     * @param clazz 数据类型 Class
     * @param maxRowsPerSheet 单个 Sheet 最大行数 (默认 1,000,000)
     */
    public CommonExcelWriter(
            HttpServletResponse response, String fileName, Class<?> clazz, int maxRowsPerSheet) {
        this.response = response;
        this.fileName = fileName;
        this.clazz = clazz;
        this.maxRowsPerSheet = maxRowsPerSheet;
        init();
    }

    /** 构造函数 (使用默认 100 万行/Sheet) */
    public CommonExcelWriter(HttpServletResponse response, String fileName, Class<?> clazz) {
        this(response, fileName, clazz, 1_000_000);
    }

    /** 初始化响应流和 Writer */
    private void init() {
        try {
            response.setContentType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedName =
                    URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader(
                    "Content-disposition", "attachment;filename*=utf-8''" + encodedName + ".xlsx");

            this.excelWriter =
                    EasyExcel.write(response.getOutputStream(), clazz)
                            .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                            .build();

            this.currentWriteSheet = EasyExcel.writerSheet(currentSheetIndex, "Sheet1").build();
        } catch (IOException e) {
            throw new RuntimeException("Excel 流式写入初始化失败", e);
        }
    }

    /**
     * 🌟 追加数据 (核心方法) 业务方循环调用此方法，组件自动处理分 Sheet 逻辑
     *
     * @param data 数据列表 (通常是从数据库分页查询出来的一批数据)
     */
    public void append(List<?> data) {
        if (data == null || data.isEmpty()) {
            return;
        }

        int dataSize = data.size();

        // 检查是否需要切分 Sheet
        if (currentSheetRowCount + dataSize > maxRowsPerSheet) {
            // 如果当前 Sheet 还能写一部分
            int remainingSpace = maxRowsPerSheet - currentSheetRowCount;
            if (remainingSpace > 0) {
                List<?> subList = data.subList(0, remainingSpace);
                excelWriter.write(subList, currentWriteSheet);
                currentSheetRowCount += remainingSpace;
                // 剩余数据进入新 Sheet
                List<?> remainingData = data.subList(remainingSpace, dataSize);
                createNewSheetAndWrite(remainingData);
            } else {
                // 当前 Sheet 已满，直接写新 Sheet
                createNewSheetAndWrite(data);
            }
        } else {
            // 直接写入当前 Sheet
            excelWriter.write(data, currentWriteSheet);
            currentSheetRowCount += dataSize;
        }
    }

    /** 创建新 Sheet 并写入数据 */
    private void createNewSheetAndWrite(List<?> data) {
        currentSheetIndex++;
        currentSheetRowCount = 0;
        String sheetName = "Sheet" + currentSheetIndex;
        currentWriteSheet = EasyExcel.writerSheet(currentSheetIndex, sheetName).build();

        System.out.println("[CommonExcelWriter] >>> 自动创建新 Sheet: " + sheetName);
        log.info("数据量过大，自动创建新 Sheet: {}", sheetName);
        excelWriter.write(data, currentWriteSheet);
        currentSheetRowCount += data.size();
    }

    /** 🌟 结束写入 必须调用此方法以关闭流和释放资源 */
    public void finish() {
        if (excelWriter != null) {
            excelWriter.finish();
            log.info("Excel 流式导出完成，共 {} 个 Sheet", currentSheetIndex);
        }
    }

    @Override
    public void close() {
        finish();
    }
}
