package com.ai.cloud.common.file.excel;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;

import com.ai.cloud.common.file.excel.listener.BatchImportListener;
import com.ai.cloud.common.file.excel.listener.ProgressImportListener;

/**
 * Excel 处理工具 基于 EasyExcel 封装，提供防 OOM 的导入导出能力
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
public class ExcelUtil {

    private static final Logger log = LoggerFactory.getLogger(ExcelUtil.class);

    /**
     * 🌟 动态列导出 (基于 Map 数据，更易用) 支持业务系统动态勾选导出列，且无需手动对齐 List 顺序
     *
     * @param response 响应对象
     * @param fileName 文件名
     * @param headers 表头定义 (Key: 字段名/Map Key, Value: 表头显示名称)
     * @param data 数据列表 (List<Map<String, Object>>)
     */
    public static void exportDynamicWithMap(
            HttpServletResponse response,
            String fileName,
            LinkedHashMap<String, String> headers,
            List<Map<String, Object>> data) {
        if (headers == null || headers.isEmpty()) {
            throw new IllegalArgumentException("表头定义不能为空");
        }
        if (data == null) {
            data = new ArrayList<>();
        }
        try {
            initResponse(response, fileName, "xlsx");

            // 1. 构建表头
            List<List<String>> head = new ArrayList<>();
            List<String> keys = new ArrayList<>();
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                head.add(
                        new ArrayList<String>() {
                            {
                                add(entry.getValue());
                            }
                        });
                keys.add(entry.getKey());
            }

            // 2. 构建数据并同时进行安全过滤
            List<List<Object>> dataList =
                    data.stream()
                            .map(
                                    map -> {
                                        List<Object> row = new ArrayList<>();
                                        for (String key : keys) {
                                            row.add(safeValue(map.get(key)));
                                        }
                                        return row;
                                    })
                            .collect(Collectors.toList());

            EasyExcel.write(response.getOutputStream())
                    .head(head)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("Sheet1")
                    .doWrite(dataList);
        } catch (IOException e) {
            throw new RuntimeException("Excel 动态导出失败", e);
        }
    }

    /** 🛡️ Excel 公式注入防御 防止恶意数据 (如 =cmd|' /C calc'!A1) 在打开 Excel 时执行系统命令 */
    private static Object safeValue(Object value) {
        if (value == null) return null;
        String str = value.toString();
        if (str.startsWith("=")
                || str.startsWith("+")
                || str.startsWith("-")
                || str.startsWith("@")) {
            return "'" + str; // 添加单引号转义
        }
        return value;
    }

    /**
     * 导出 Excel (自动适配 Web 响应)
     *
     * @param response 响应对象
     * @param fileName 文件名
     * @param clazz 数据类型 Class
     * @param data 数据列表
     */
    public static <T> void export(
            HttpServletResponse response, String fileName, Class<T> clazz, List<T> data) {
        try {
            initResponse(response, fileName, "xlsx");
            // 注意：基于 Bean 的导出也需要在 Converter 中处理注入问题，这里主要处理动态导出
            EasyExcel.write(response.getOutputStream(), clazz)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("Sheet1")
                    .doWrite(data);
        } catch (IOException e) {
            throw new RuntimeException("Excel 导出失败", e);
        }
    }

    /**
     * 🌟🌟 动态列导出 (无需定义实体类) 支持业务系统动态勾选导出列
     *
     * @param response 响应对象
     * @param fileName 文件名
     * @param headers 表头列表 (例如: ["姓名", "年龄", "地址"])
     * @param data 数据列表 (List<List<Object>>，内部 List 顺序需与 headers 一致)
     */
    public static void exportDynamic(
            HttpServletResponse response,
            String fileName,
            List<String> headers,
            List<List<Object>> data) {
        try {
            initResponse(response, fileName, "xlsx");

            // 将 List<String> 转换为 List<List<String>> 以符合 EasyExcel 要求
            List<List<String>> head = new ArrayList<>();
            for (String h : headers) {
                List<String> column = new ArrayList<>();
                column.add(h);
                head.add(column);
            }

            EasyExcel.write(response.getOutputStream())
                    .head(head)
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                    .sheet("Sheet1")
                    .doWrite(data);
        } catch (IOException e) {
            throw new RuntimeException("Excel 动态导出失败", e);
        }
    }

    /**
     * 导入 Excel (流式读取，绝不 OOM)
     *
     * @param file 上传的文件
     * @param clazz 数据类型 Class
     * @param consumer 逐行处理逻辑
     */
    public static <T> void importSync(
            MultipartFile file, Class<T> clazz, java.util.function.Consumer<T> consumer) {
        try {
            EasyExcel.read(
                            file.getInputStream(),
                            clazz,
                            new AnalysisEventListener<T>() {
                                private int batchCount = 0;

                                @Override
                                public void invoke(T data, AnalysisContext context) {
                                    consumer.accept(data);
                                    batchCount++;
                                }

                                @Override
                                public void doAfterAllAnalysed(AnalysisContext context) {
                                    log.info("Excel 导入完成，共处理 {} 条数据", batchCount);
                                }
                            })
                    .sheet()
                    .doRead();
        } catch (IOException e) {
            throw new RuntimeException("Excel 导入失败", e);
        }
    }

    /**
     * 🌟🌟 导入 Excel 并收集错误 (容错模式) 即使某些行数据格式错误，也不会中断整个导入流程，最后返回错误报告
     *
     * @param file 上传的文件
     * @param clazz 数据类型 Class
     * @param consumer 逐行处理逻辑
     * @return 导入结果 (包含成功数量和错误列表)
     */
    public static <T> ExcelImportResult importWithResult(
            MultipartFile file, Class<T> clazz, java.util.function.Consumer<T> consumer) {
        ExcelImportResult result = new ExcelImportResult();
        try {
            EasyExcel.read(
                            file.getInputStream(),
                            clazz,
                            new AnalysisEventListener<T>() {
                                @Override
                                public void invoke(T data, AnalysisContext context) {
                                    try {
                                        consumer.accept(data);
                                        result.setSuccessCount(result.getSuccessCount() + 1);
                                    } catch (Exception e) {
                                        result.addError(
                                                context.readRowHolder().getRowIndex() + 1,
                                                e.getMessage());
                                    }
                                }

                                @Override
                                public void onException(
                                        Exception exception, AnalysisContext context) {
                                    // 捕获数据转换异常 (如：把字母填到了数字列)
                                    if (exception instanceof ExcelDataConvertException) {
                                        ExcelDataConvertException convertException =
                                                (ExcelDataConvertException) exception;
                                        String msg =
                                                String.format(
                                                        "第 %d 行，第 %d 列数据格式错误: %s",
                                                        convertException.getRowIndex() + 1,
                                                        convertException.getColumnIndex() + 1,
                                                        exception.getMessage());
                                        result.addError(convertException.getRowIndex() + 1, msg);
                                    } else {
                                        result.addError(
                                                context.readRowHolder() != null
                                                        ? context.readRowHolder().getRowIndex() + 1
                                                        : 0,
                                                exception.getMessage());
                                    }
                                }

                                @Override
                                public void doAfterAllAnalysed(AnalysisContext context) {
                                    log.info(
                                            "Excel 导入结束，成功: {} 条，失败: {} 条",
                                            result.getSuccessCount(),
                                            result.getErrorRows().size());
                                }
                            })
                    .sheet()
                    .doRead();
        } catch (IOException e) {
            result.setSuccessCount(0);
            result.addError(0, "文件读取失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 🌟🌟🌟 获取流式写入器 (用于大数据量导出) 业务方通过分页查询数据库，循环调用 writer.append(batch) 追加数据。 组件自动处理分 Sheet 逻辑 (默认
     * 100 万行/Sheet)。
     *
     * @param response 响应对象
     * @param fileName 文件名
     * @param clazz 数据类型 Class
     * @return CommonExcelWriter 实例
     */
    public static CommonExcelWriter getWriter(
            HttpServletResponse response, String fileName, Class<?> clazz) {
        return new CommonExcelWriter(response, fileName, clazz);
    }

    /**
     * 🌟🌟🌟 获取流式写入器 (自定义单 Sheet 最大行数)
     *
     * @param response 响应对象
     * @param fileName 文件名
     * @param clazz 数据类型 Class
     * @param maxRowsPerSheet 单个 Sheet 最大行数
     * @return CommonExcelWriter 实例
     */
    public static CommonExcelWriter getWriter(
            HttpServletResponse response, String fileName, Class<?> clazz, int maxRowsPerSheet) {
        return new CommonExcelWriter(response, fileName, clazz, maxRowsPerSheet);
    }

    /**
     * 🌟🌟🌟 批量导入 (自动攒够 batchSize 条触发批量处理) 适用于：需要批量入库的场景，减少数据库 IO 次数
     *
     * @param file 上传的文件
     * @param clazz 数据类型 Class
     * @param batchSize 批量处理阈值 (建议 500-1000)
     * @param batchConsumer 批量处理逻辑 (例如：saveBatch(list))
     * @return 导入结果
     */
    public static <T> ExcelImportResult importBatch(
            MultipartFile file,
            Class<T> clazz,
            int batchSize,
            java.util.function.Consumer<List<T>> batchConsumer) {
        BatchImportListener<T> listener = new BatchImportListener<>(batchSize, batchConsumer);
        try {
            EasyExcel.read(file.getInputStream(), clazz, listener).sheet().doRead();
        } catch (IOException e) {
            listener.getResult().addError(0, "文件读取失败: " + e.getMessage());
        }
        return listener.getResult();
    }

    /**
     * 🌟🌟🌟 带进度回调的导入 适用于：超大文件导入，需要实时反馈进度给前端
     *
     * @param file 上传的文件
     * @param clazz 数据类型 Class
     * @param progressCallback 进度回调 (例如：websocket 推送进度)
     * @param dataConsumer 逐行处理逻辑
     * @return 导入结果
     */
    public static <T> ExcelImportResult importWithProgress(
            MultipartFile file,
            Class<T> clazz,
            java.util.function.Consumer<ProgressImportListener.ImportProgress> progressCallback,
            java.util.function.Consumer<T> dataConsumer) {
        ProgressImportListener<T> listener =
                new ProgressImportListener<>(progressCallback, dataConsumer);
        try {
            EasyExcel.read(file.getInputStream(), clazz, listener).sheet().doRead();
        } catch (IOException e) {
            listener.getResult().addError(0, "文件读取失败: " + e.getMessage());
        }
        return listener.getResult();
    }

    // ==================== 多 Sheet 导出 ====================

    /**
     * 多 Sheet 导出 (基于实体类) 支持将不同类型的列表导出到不同的 Sheet
     *
     * @param response 响应对象
     * @param fileName 文件名
     * @param sheets 多个 Sheet 数据列表
     */
    public static void exportMultiSheet(
            HttpServletResponse response, String fileName, List<MultiSheetData<?>> sheets) {
        if (sheets == null || sheets.isEmpty()) {
            throw new IllegalArgumentException("Sheet 数据不能为空");
        }
        try (OutputStream os = initResponseAndGetStream(response, fileName)) {
            exportMultiSheetToStream(os, sheets);
        } catch (IOException e) {
            throw new RuntimeException("多 Sheet 导出失败", e);
        }
    }

    /**
     * 多 Sheet 导出 (动态列，基于 Map) 支持将不同类型的列表导出到不同的 Sheet，无需定义实体类
     *
     * @param response 响应对象
     * @param fileName 文件名
     * @param sheets 多个 Sheet 数据列表 (使用 DynamicSheetData)
     */
    public static void exportMultiSheetDynamic(
            HttpServletResponse response, String fileName, List<DynamicSheetData> sheets) {
        if (sheets == null || sheets.isEmpty()) {
            throw new IllegalArgumentException("Sheet 数据不能为空");
        }
        try (OutputStream os = initResponseAndGetStream(response, fileName)) {
            exportMultiSheetDynamicToStream(os, sheets);
        } catch (IOException e) {
            throw new RuntimeException("多 Sheet 动态导出失败", e);
        }
    }

    /**
     * 多 Sheet 导出到输出流 (基于实体类) 适用于非 Web 场景 (如导出到文件、OSS 等)
     *
     * @param os 输出流
     * @param sheets 多个 Sheet 数据列表
     */
    public static void exportMultiSheetToStream(OutputStream os, List<MultiSheetData<?>> sheets) {
        if (sheets == null || sheets.isEmpty()) {
            throw new IllegalArgumentException("Sheet 数据不能为空");
        }
        ExcelWriter excelWriter = null;
        try {
            excelWriter =
                    EasyExcel.write(os)
                            .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                            .build();
            for (int i = 0; i < sheets.size(); i++) {
                MultiSheetData<?> sheetData = sheets.get(i);
                WriteSheet writeSheet =
                        EasyExcel.writerSheet(i, sheetData.getSheetName())
                                .head(sheetData.getDataClass())
                                .build();
                excelWriter.write(sheetData.getData(), writeSheet);
            }
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    }

    /**
     * 多 Sheet 导出到输出流 (动态列，基于 Map) 适用于非 Web 场景 (如导出到文件、OSS 等)
     *
     * @param os 输出流
     * @param sheets 多个 Sheet 数据列表 (使用 DynamicSheetData)
     */
    public static void exportMultiSheetDynamicToStream(
            OutputStream os, List<DynamicSheetData> sheets) {
        if (sheets == null || sheets.isEmpty()) {
            throw new IllegalArgumentException("Sheet 数据不能为空");
        }
        ExcelWriter excelWriter = null;
        try {
            excelWriter =
                    EasyExcel.write(os)
                            .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                            .build();
            for (int i = 0; i < sheets.size(); i++) {
                DynamicSheetData sheetData = sheets.get(i);
                List<List<String>> head = buildDynamicHead(sheetData.getHeaders());
                List<List<Object>> dataList = buildDynamicData(sheetData);
                WriteSheet writeSheet =
                        EasyExcel.writerSheet(i, sheetData.getSheetName()).head(head).build();
                excelWriter.write(dataList, writeSheet);
            }
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    }

    private static List<List<String>> buildDynamicHead(LinkedHashMap<String, String> headers) {
        List<List<String>> head = new ArrayList<>();
        for (String displayName : headers.values()) {
            List<String> column = new ArrayList<>();
            column.add(displayName);
            head.add(column);
        }
        return head;
    }

    private static List<List<Object>> buildDynamicData(DynamicSheetData sheetData) {
        List<String> keys = new ArrayList<>(sheetData.getHeaders().keySet());
        return sheetData.getData().stream()
                .map(
                        map -> {
                            List<Object> row = new ArrayList<>();
                            for (String key : keys) {
                                row.add(safeValue(map.get(key)));
                            }
                            return row;
                        })
                .collect(Collectors.toList());
    }

    private static OutputStream initResponseAndGetStream(
            HttpServletResponse response, String fileName) throws IOException {
        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedName =
                URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader(
                "Content-disposition", "attachment;filename*=utf-8''" + encodedName + ".xlsx");
        return response.getOutputStream();
    }

    private static void initResponse(
            HttpServletResponse response, String fileName, String extension) throws IOException {
        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedName =
                URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader(
                "Content-disposition",
                "attachment;filename*=utf-8''" + encodedName + "." + extension);
    }

    /** 导入结果封装 */
    public static class ExcelImportResult {
        private int successCount = 0;
        private List<ErrorRow> errorRows = new ArrayList<>();

        public int getSuccessCount() {
            return successCount;
        }

        public void setSuccessCount(int successCount) {
            this.successCount = successCount;
        }

        public List<ErrorRow> getErrorRows() {
            return errorRows;
        }

        public void addError(int rowIndex, String message) {
            this.errorRows.add(new ErrorRow(rowIndex, message));
        }

        public static class ErrorRow {
            private int rowIndex;
            private String message;

            public ErrorRow(int rowIndex, String message) {
                this.rowIndex = rowIndex;
                this.message = message;
            }

            public int getRowIndex() {
                return rowIndex;
            }

            public String getMessage() {
                return message;
            }
        }
    }

    /**
     * 多 Sheet 数据封装 (基于实体类) 用于将不同类型的列表导出到不同的 Sheet
     *
     * @param <T> 数据类型
     */
    public static class MultiSheetData<T> {
        private String sheetName;
        private Class<T> dataClass;
        private List<T> data;

        public MultiSheetData(String sheetName, Class<T> dataClass, List<T> data) {
            this.sheetName = sheetName;
            this.dataClass = dataClass;
            this.data = data != null ? data : new ArrayList<>();
        }

        public String getSheetName() {
            return sheetName;
        }

        public Class<T> getDataClass() {
            return dataClass;
        }

        public List<T> getData() {
            return data;
        }
    }

    /** 动态 Sheet 数据封装 (基于 Map) 用于将不同类型的列表导出到不同的 Sheet，无需定义实体类 */
    public static class DynamicSheetData {
        private String sheetName;
        private LinkedHashMap<String, String> headers;
        private List<Map<String, Object>> data;

        public DynamicSheetData(
                String sheetName,
                LinkedHashMap<String, String> headers,
                List<Map<String, Object>> data) {
            this.sheetName = sheetName;
            this.headers = headers;
            this.data = data != null ? data : new ArrayList<>();
        }

        public String getSheetName() {
            return sheetName;
        }

        public LinkedHashMap<String, String> getHeaders() {
            return headers;
        }

        public List<Map<String, Object>> getData() {
            return data;
        }
    }
}
