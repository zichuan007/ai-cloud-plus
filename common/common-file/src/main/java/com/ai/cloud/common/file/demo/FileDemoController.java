package com.ai.cloud.common.file.demo;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.ai.cloud.common.file.excel.CommonExcelWriter;
import com.ai.cloud.common.file.excel.ExcelUtil;
import com.ai.cloud.common.file.word.WordUtil;

/**
 * Common-File 模块使用示例 展示各种文件处理的“最佳实践”
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
@RestController
@RequestMapping("/demo/file")
public class FileDemoController {

    private static final Logger log = LoggerFactory.getLogger(FileDemoController.class);

    // ==========================================
    // 1. Excel 模块示例
    // ==========================================

    /** 场景 1：动态列导出 (Map 版 - 推荐) 适用于：用户在前端勾选了“姓名”和“电话”，后端动态生成表头 */
    @GetMapping("/export/dynamic-map")
    public void exportDynamicMap(HttpServletResponse response) {
        // 1. 定义表头 (LinkedHashMap 保证顺序)
        LinkedHashMap<String, String> headers = new LinkedHashMap<>();
        headers.put("id", "用户 ID");
        headers.put("name", "用户名");
        headers.put("phone", "手机号");
        headers.put("status", "状态");

        // 2. 准备数据
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("id", 1001);
        row1.put("name", "张三");
        row1.put("phone", "13800138000");
        row1.put("status", "正常");
        data.add(row1);

        // 3. 模拟恶意数据 (测试公式注入防御)
        Map<String, Object> row2 = new HashMap<>();
        row2.put("id", 1002);
        row2.put("name", "=cmd|' /C calc'!A1"); // 恶意公式
        row2.put("phone", "13900139000");
        row2.put("status", "冻结");
        data.add(row2);

        // 4. 导出 (内部会自动转义恶意公式)
        ExcelUtil.exportDynamicWithMap(response, "动态用户列表", headers, data);
    }

    /** 场景 2：动态列导出 (List<List<Object>> 版) */
    @GetMapping("/export/dynamic")
    public void exportDynamic(HttpServletResponse response) {
        List<String> headers = Arrays.asList("用户 ID", "用户名", "手机号", "状态");
        List<List<Object>> data = new ArrayList<>();
        data.add(Arrays.asList(1001, "张三", "13800138000", "正常"));
        ExcelUtil.exportDynamic(response, "动态用户列表", headers, data);
    }

    /** 场景 3：🌟🌟 多 Sheet 导出 (基于实体类) 适用于：将用户列表和订单列表导出到同一个 Excel 的不同 Sheet */
    @GetMapping("/export/multi-sheet")
    public void exportMultiSheet(HttpServletResponse response) {
        List<ExcelUtil.MultiSheetData<?>> sheets = new ArrayList<>();

        sheets.add(new ExcelUtil.MultiSheetData<>("用户列表", UserDTO.class, mockData()));

        sheets.add(new ExcelUtil.MultiSheetData<>("订单列表", OrderDTO.class, mockOrders()));

        ExcelUtil.exportMultiSheet(response, "综合报表", sheets);
    }

    /** 场景 4：🌟🌟 多 Sheet 动态导出 (基于 Map，无需实体类) 适用于：动态勾选导出列，不同 Sheet 有不同的表头 */
    @GetMapping("/export/multi-sheet-dynamic")
    public void exportMultiSheetDynamic(HttpServletResponse response) {
        List<ExcelUtil.DynamicSheetData> sheets = new ArrayList<>();

        LinkedHashMap<String, String> userHeaders = new LinkedHashMap<>();
        userHeaders.put("id", "用户 ID");
        userHeaders.put("name", "用户名");
        userHeaders.put("phone", "手机号");
        userHeaders.put("status", "状态");

        List<Map<String, Object>> userData = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("id", 1001);
        row1.put("name", "张三");
        row1.put("phone", "13800138000");
        row1.put("status", "正常");
        userData.add(row1);

        sheets.add(new ExcelUtil.DynamicSheetData("用户信息", userHeaders, userData));

        LinkedHashMap<String, String> orderHeaders = new LinkedHashMap<>();
        orderHeaders.put("orderId", "订单号");
        orderHeaders.put("amount", "金额");
        orderHeaders.put("createTime", "创建时间");

        List<Map<String, Object>> orderData = new ArrayList<>();
        Map<String, Object> row2 = new HashMap<>();
        row2.put("orderId", "ORD001");
        row2.put("amount", 999.99);
        row2.put("createTime", "2026-04-09");
        orderData.add(row2);

        sheets.add(new ExcelUtil.DynamicSheetData("订单信息", orderHeaders, orderData));

        ExcelUtil.exportMultiSheetDynamic(response, "综合报表动态", sheets);
    }

    /** 场景 2：带错误收集的导入 适用于：批量导入，即使某一行错了，也要把正确的入库，最后告诉用户哪几行错了 */
    @PostMapping("/import/smart")
    public Map<String, Object> importSmart(MultipartFile file) {
        // 这里用 Map 接收数据，实际业务中通常使用 DTO Class
        // 为了演示，我们假设导入的是简单的文本行，或者你需要定义一个 DTO
        // 此处仅展示 API 调用方式，实际需配合 DTO 使用
        /*
        ExcelUtil.ExcelImportResult result = ExcelUtil.importWithResult(file, UserDTO.class, user -> {
            userService.save(user);
        });
        */
        Map<String, Object> res = new HashMap<>();
        res.put("code", 200);
        res.put("msg", "演示接口，请参考 ExcelUtil.importWithResult 方法");
        return res;
    }

    // ==========================================
    // 2. Word 模块示例
    // ==========================================

    /**
     * 场景 3：Word 模板渲染 (合同/公文) 模板文件放在 resources/templates/contract.docx 模板中使用 {{title}}, {{date}}
     * 等占位符
     */
    @GetMapping("/word/render")
    public void renderContract(HttpServletResponse response) {
        try {
            // 1. 准备数据
            Map<String, Object> data = new HashMap<>();
            data.put("title", "软件开发服务合同");
            data.put("partyA", "阿里巴巴");
            data.put("partyB", "腾讯科技");
            data.put("amount", "1,000,000");
            data.put("date", "2026 年 4 月 9 日");

            // 2. 加载模板 (实际项目中可能从数据库或 OSS 获取)
            InputStream templateIn =
                    new ClassPathResource("templates/contract.docx").getInputStream();

            // 3. 渲染并下载
            WordUtil.renderAndDownload(response, "开发合同.docx", templateIn, data);
        } catch (Exception e) {
            log.error("Word 渲染失败", e);
        }
    }

    // ==========================================
    // 3. PDF 模块示例
    // ==========================================

    /** 场景 4：PDF 加水印 先读取一个普通 PDF，然后加上“机密”水印后下载 */
    @GetMapping("/pdf/watermark")
    public void pdfWatermark(HttpServletResponse response) {
        try {
            // 1. 模拟获取原始 PDF 流
            String html =
                    "<html><body style='font-family:SimSun; padding:"
                            + " 50px;'><h1>机密文件</h1><p>这是一份非常重要的文件...</p></body></html>";
            // 这里为了演示，我们先生成一个简单的 PDF 字节流，实际中通常是读取已有文件
            // 注意：真实场景应直接读取文件流

            // 2. 调用加水印接口
            // 注意：这里需要一个 InputStream，实际业务中可能是 file.getInputStream()
            // 这里仅展示 API 签名

            // PdfUtil.addWatermarkAndDownload(inputStream, response, "机密文件", "内部资料 严禁外传");

            response.getWriter().write("演示接口：请参考 PdfUtil.addWatermarkAndDownload");
        } catch (Exception e) {
            log.error("PDF 水印失败", e);
        }
    }

    // ==========================================
    // 4. 大数据量流式导出示例
    // ==========================================

    /** 场景 5：🌟🌟🌟 大数据量流式导出 (自动分 Sheet) 适用于：导出 100 万+ 数据，内存不爆炸，自动切分 Sheet */
    @GetMapping("/export/streaming")
    public void exportStreaming(HttpServletResponse response) {
        // 1. 获取流式写入器 (设置每 50 万行分一个 Sheet，方便测试)
        // try-with-resources 确保流会被正确关闭
        try (CommonExcelWriter writer =
                ExcelUtil.getWriter(response, "百万级数据", UserDTO.class, 500_000)) {

            // 2. 模拟业务分页查询 (实际开发中这里是 while(hasNext) { queryDB(); writer.append(); })
            // 这里模拟查询了 120 万条数据，分 12 次，每次 10 万条
            IntStream.range(0, 12)
                    .forEach(
                            page -> {
                                // 模拟从数据库查询 10 万条数据
                                List<UserDTO> batch = mockLargeData(page, 100_000);

                                // 追加写入 (Writer 内部会自动判断是否超过 50 万行，超过则自动切 Sheet)
                                writer.append(batch);

                                log.info("已写入第 {} 页数据", page + 1);
                            });

        } catch (Exception e) {
            log.error("流式导出失败", e);
        }
    }

    // --- Mock Data ---
    static class UserDTO {
        public long id;
        public String username;
        public int gender;
        public Date birthday;
        public String status;

        public void setId(long id) {
            this.id = id;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public void setGender(int gender) {
            this.gender = gender;
        }

        public void setBirthday(Date birthday) {
            this.birthday = birthday;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    private List<UserDTO> mockData() {
        List<UserDTO> list = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            UserDTO dto = new UserDTO();
            dto.setId((long) i);
            dto.setUsername("User_" + i);
            dto.setGender(i % 2);
            dto.setBirthday(new Date());
            dto.setStatus("Active");
            list.add(dto);
        }
        return list;
    }

    private List<OrderDTO> mockOrders() {
        List<OrderDTO> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            OrderDTO dto = new OrderDTO();
            dto.setOrderId("ORD_" + i);
            dto.setUserId((long) i);
            dto.setAmount(100.0 * (i + 1));
            dto.setCreateTime(new Date());
            dto.setStatus("已完成");
            list.add(dto);
        }
        return list;
    }

    static class OrderDTO {
        private String orderId;
        private Long userId;
        private Double amount;
        private Date createTime;
        private String status;

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public void setAmount(Double amount) {
            this.amount = amount;
        }

        public void setCreateTime(Date createTime) {
            this.createTime = createTime;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getOrderId() {
            return orderId;
        }

        public Long getUserId() {
            return userId;
        }

        public Double getAmount() {
            return amount;
        }

        public Date getCreateTime() {
            return createTime;
        }

        public String getStatus() {
            return status;
        }
    }

    /** 模拟大数据量 (分批生成) */
    private List<UserDTO> mockLargeData(int page, int size) {
        // 实际开发中这里是 DAO 层的分页查询
        return IntStream.range(0, size)
                .mapToObj(
                        i -> {
                            UserDTO dto = new UserDTO();
                            dto.setId((long) (page * size + i));
                            dto.setUsername("User_Page" + page + "_" + i);
                            dto.setGender(i % 2);
                            dto.setBirthday(new Date());
                            dto.setStatus("Active");
                            return dto;
                        })
                .collect(Collectors.toList());
    }
}
