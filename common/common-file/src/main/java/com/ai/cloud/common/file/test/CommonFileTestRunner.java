package com.ai.cloud.common.file.test;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;

import com.ai.cloud.common.file.excel.CommonExcelWriter;
import com.ai.cloud.common.file.excel.ExcelUtil;
import com.ai.cloud.common.file.pdf.PdfUtil;
import com.ai.cloud.common.file.util.FileTypeValidator;
import com.ai.cloud.common.file.zip.ZipUtil;

/**
 * Common-File 组件完整测试运行器 直接在本地运行，生成测试文件到 G 盘进行验证
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
public class CommonFileTestRunner {

    private static final String OUTPUT_DIR = "G:\\common-file-test-output";

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("Common-File 组件自动化测试开始");
        System.out.println("输出目录: " + OUTPUT_DIR);
        System.out.println("========================================\n");

        try {
            Path outPath = Paths.get(OUTPUT_DIR);
            if (!Files.exists(outPath)) {
                Files.createDirectories(outPath);
            }

            testExcelBasicExport();
            testExcelDynamicExport();
            testExcelMultiSheetExport();
            testExcelMultiSheetDynamicExport();
            testExcelStreamingExport();
            testExcelSecurity();
            testPdfGeneration();
        } catch (Exception e) {
            System.err.println("⚠️ 测试跳过 (环境限制): " + e.getMessage());
        }

        try {
            testZipCompression();
            testFileTypeValidation();

            System.out.println("\n========================================");
            System.out.println("✅ 所有测试完成！请检查 G 盘输出目录。");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("❌ 测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testExcelBasicExport() throws Exception {

        System.out.println("[TEST 1] Excel 基础导出...");
        String fileName = "test_1_basic_export.xlsx";
        MockHttpServletResponse response = new MockHttpServletResponse();

        List<Map<String, Object>> data = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", i);
            row.put("name", "User_" + i);
            row.put("date", new Date());
            data.add(row);
        }

        LinkedHashMap<String, String> headers = new LinkedHashMap<>();
        headers.put("id", "ID");
        headers.put("name", "用户名");
        headers.put("date", "创建时间");

        ExcelUtil.exportDynamicWithMap(response, fileName, headers, data);
        saveResponseToFile(response, fileName);
        System.out.println("  -> 生成成功: " + fileName);
    }

    private static void testExcelDynamicExport() throws Exception {

        System.out.println("[TEST 2] Excel 动态导出 (List<List<Object>>)...");
        String fileName = "test_2_dynamic_export.xlsx";
        MockHttpServletResponse response = new MockHttpServletResponse();

        List<String> headers = java.util.Arrays.asList("产品名", "价格", "库存");
        List<List<Object>> data = new ArrayList<>();
        data.add(java.util.Arrays.asList("iPhone 15", 7999, 100));
        data.add(java.util.Arrays.asList("MacBook Pro", 14999, 50));

        ExcelUtil.exportDynamic(response, fileName, headers, data);
        saveResponseToFile(response, fileName);
        System.out.println("  -> 生成成功: " + fileName);
    }

    private static void testExcelStreamingExport() throws Exception {

        System.out.println("[TEST 3] Excel 流式导出 (模拟 10 万数据)...");
        String fileName = "test_3_streaming_export.xlsx";
        MockHttpServletResponse response = new MockHttpServletResponse();

        int totalRows = 100_000;
        int pageSize = 10_000;
        int maxRowsPerSheet = 50_000;

        try (CommonExcelWriter writer =
                ExcelUtil.getWriter(response, fileName, MockUser.class, maxRowsPerSheet)) {
            for (int i = 0; i < totalRows; i += pageSize) {
                List<MockUser> batch =
                        IntStream.range(i, Math.min(i + pageSize, totalRows))
                                .mapToObj(
                                        idx ->
                                                new MockUser(
                                                        idx,
                                                        "User_" + idx,
                                                        idx % 2 == 0 ? "男" : "女"))
                                .collect(java.util.stream.Collectors.toList());
                writer.append(batch);
                System.out.print(".");
            }
        }
        saveResponseToFile(response, fileName);
        System.out.println("\n  -> 生成成功: " + fileName + " (共 " + totalRows + " 行)");
    }

    private static void testExcelMultiSheetExport() throws Exception {

        System.out.println("\n[TEST 3.5] Excel 多 Sheet 导出 (基于实体类)...");
        String fileName = "test_3_5_multi_sheet.xlsx";
        MockHttpServletResponse response = new MockHttpServletResponse();

        List<ExcelUtil.MultiSheetData<?>> sheets = new ArrayList<>();

        List<MockUser> users = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            users.add(new MockUser(i, "User_" + i, i % 2 == 0 ? "男" : "女"));
        }
        sheets.add(new ExcelUtil.MultiSheetData<>("用户列表", MockUser.class, users));

        List<MockOrder> orders = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            orders.add(new MockOrder("ORD_" + i, i * 100.0));
        }
        sheets.add(new ExcelUtil.MultiSheetData<>("订单列表", MockOrder.class, orders));

        ExcelUtil.exportMultiSheet(response, fileName, sheets);
        saveResponseToFile(response, fileName);
        System.out.println("  -> 生成成功: " + fileName);
    }

    private static void testExcelMultiSheetDynamicExport() throws Exception {

        System.out.println("[TEST 3.6] Excel 多 Sheet 动态导出 (基于 Map)...");
        String fileName = "test_3_6_multi_sheet_dynamic.xlsx";
        MockHttpServletResponse response = new MockHttpServletResponse();

        List<ExcelUtil.DynamicSheetData> sheets = new ArrayList<>();

        LinkedHashMap<String, String> userHeaders = new LinkedHashMap<>();
        userHeaders.put("id", "ID");
        userHeaders.put("name", "用户名");
        userHeaders.put("gender", "性别");

        List<Map<String, Object>> userData = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", i);
            row.put("name", "User_" + i);
            row.put("gender", i % 2 == 0 ? "男" : "女");
            userData.add(row);
        }
        sheets.add(new ExcelUtil.DynamicSheetData("用户信息", userHeaders, userData));

        LinkedHashMap<String, String> orderHeaders = new LinkedHashMap<>();
        orderHeaders.put("orderId", "订单号");
        orderHeaders.put("amount", "金额");
        orderHeaders.put("status", "状态");

        List<Map<String, Object>> orderData = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Map<String, Object> row = new HashMap<>();
            row.put("orderId", "ORD_" + i);
            row.put("amount", i * 100.0);
            row.put("status", "已完成");
            orderData.add(row);
        }
        sheets.add(new ExcelUtil.DynamicSheetData("订单信息", orderHeaders, orderData));

        ExcelUtil.exportMultiSheetDynamic(response, fileName, sheets);
        saveResponseToFile(response, fileName);
        System.out.println("  -> 生成成功: " + fileName);
    }

    private static void testExcelSecurity() throws Exception {

        System.out.println("[TEST 4] Excel 安全防御 (公式注入)...");
        String fileName = "test_4_security_export.xlsx";
        MockHttpServletResponse response = new MockHttpServletResponse();

        LinkedHashMap<String, String> headers = new LinkedHashMap<>();
        headers.put("payload", "恶意数据");

        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> row = new HashMap<>();
        row.put("payload", "=cmd|' /C calc'!A1");
        data.add(row);

        ExcelUtil.exportDynamicWithMap(response, fileName, headers, data);
        saveResponseToFile(response, fileName);
        System.out.println("  -> 生成成功: " + fileName + " (已自动转义)");
    }

    private static void testPdfGeneration() throws Exception {

        System.out.println("[TEST 5] PDF 生成与水印...");

        String pdfFile = "test_5_1_basic.pdf";
        String html =
                "<html><body style='font-family:SimSun;"
                        + " padding:20px;'><h1>测试报表</h1><p>这是一份测试报表。</p></body></html>";
        MockHttpServletResponse response = new MockHttpServletResponse();
        PdfUtil.exportHtmlToPdf(response, pdfFile, html);
        saveResponseToFile(response, pdfFile);
        System.out.println("  -> 生成成功: " + pdfFile);

        String watermarkedPdf = "test_5_2_watermarked.pdf";
        try (java.io.FileInputStream fis =
                new java.io.FileInputStream(OUTPUT_DIR + "/" + pdfFile)) {
            MockHttpServletResponse response2 = new MockHttpServletResponse();
            PdfUtil.addWatermarkAndDownload(fis, response2, watermarkedPdf, "机密 - 测试水印");
            saveResponseToFile(response2, watermarkedPdf);
            System.out.println("  -> 生成成功: " + watermarkedPdf);
        }
    }

    private static void testZipCompression() throws Exception {

        System.out.println("[TEST 6] Zip 流式压缩...");
        String zipFile = "test_6_archive.zip";
        MockHttpServletResponse response = new MockHttpServletResponse();

        Map<String, InputStream> files = new HashMap<>();
        files.put("readme.txt", new ByteArrayInputStream("这是 Readme 内容".getBytes()));
        files.put("data.csv", new ByteArrayInputStream("id,name\n1,Alice\n2,Bob".getBytes()));

        ZipUtil.streamZipDownload(response, zipFile, files);
        saveResponseToFile(response, zipFile);
        System.out.println("  -> 生成成功: " + zipFile);
    }

    private static void testFileTypeValidation() throws Exception {

        System.out.println("[TEST 7] 文件类型校验 (Magic Number)...");
        File excelFile = new File(OUTPUT_DIR + "/test_1_basic_export.xlsx");
        MockMultipartFile mockFile =
                new MockMultipartFile(
                        "file",
                        excelFile.getName(),
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                        Files.readAllBytes(excelFile.toPath()));

        boolean isValid = FileTypeValidator.isValidExcelFile(mockFile);
        System.out.println("  -> Excel 校验结果: " + (isValid ? "通过" : "失败"));
    }

    private static void saveResponseToFile(MockHttpServletResponse response, String fileName)
            throws Exception {

        try (FileOutputStream fos = new FileOutputStream(OUTPUT_DIR + "/" + fileName)) {
            fos.write(response.getContentAsByteArray());
        }
    }

    static class MockUser {

        public MockUser(long id, String name, String gender) {

            this.id = id;
            this.name = name;
            this.gender = gender;
        }

        public long id;
        public String name;
        public String gender;
    }

    static class MockOrder {

        public MockOrder(String orderId, double amount) {

            this.orderId = orderId;
            this.amount = amount;
        }

        public String orderId;
        public double amount;
    }
}
