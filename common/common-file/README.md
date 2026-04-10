# Common File 模块使用指南

本模块基于 `EasyExcel`、`Poi-TL` 和 `PDFBox` 封装，旨在提供**防 OOM**、**API 极简**的文件处理能力。

## 🚀 快速开始

### 1. 引入依赖
```xml
<dependency>
    <groupId>com.ai.cloud</groupId>
    <artifactId>common-file</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

### 2. Excel 动态导出 (无需实体类)
**🌟 推荐方式 (Map 版)**：支持自动对齐字段，内置**公式注入防御**。
```java
@GetMapping("/export/dynamic")
public void export(HttpServletResponse response) {
    // 1. 定义表头 (Key: 字段名, Value: 显示名)
    LinkedHashMap<String, String> headers = new LinkedHashMap<>();
    headers.put("name", "姓名");
    headers.put("age", "年龄");
    
    // 2. 准备数据
    List<Map<String, Object>> data = new ArrayList<>();
    Map<String, Object> row = new HashMap<>();
    row.put("name", "张三");
    row.put("age", 25);
    data.add(row);
    
    // 3. 导出 (自动防御 Excel 公式注入攻击)
    ExcelUtil.exportDynamicWithMap(response, "员工表", headers, data);
}
```

### 3. Excel 智能导入 (带错误收集)
```java
@PostMapping("/import")
public String importData(MultipartFile file) {
    ExcelUtil.ExcelImportResult result = ExcelUtil.importWithResult(file, UserDTO.class, user -> {
        userService.save(user);
    });
    
    if (result.getErrorRows().isEmpty()) {
        return "全部导入成功";
    } else {
        return "部分成功，失败行：" + result.getErrorRows();
    }
}
```

### 4. Word 模板渲染
模板文件中使用 `{{title}}` 占位符。
```java
@GetMapping("/word/contract")
public void contract(HttpServletResponse response) {
    Map<String, Object> data = new HashMap<>();
    data.put("title", "采购合同");
    data.put("price", "10000");
    
    InputStream template = new ClassPathResource("template.docx").getInputStream();
    WordUtil.renderAndDownload(response, "合同.docx", template, data);
}
```

### 5. PDF 加水印
```java
@GetMapping("/pdf/watermark")
public void watermark(HttpServletResponse response) {
    InputStream source = new FileInputStream("report.pdf");
    PdfUtil.addWatermarkAndDownload(source, response, "报告.pdf", "绝密 - 张三");
}
```

## 📖 完整示例
请参考 `src/main/java/com/ai/cloud/common/file/demo/FileDemoController.java` 查看完整代码。

---

## 🚀 进阶：大数据量流式导出 (百万级数据)

当数据量达到百万级时，**绝不能一次性加载到内存**。请使用 `ExcelWriter` 进行流式追加。

### 场景：分页查询 + 自动分 Sheet
```java
@GetMapping("/export/big-data")
public void exportBigData(HttpServletResponse response) {
    // 1. 获取流式写入器 (设置每 100 万行分一个 Sheet)
    try (ExcelWriter writer = ExcelUtil.getWriter(response, "海量数据", UserDTO.class, 1_000_000)) {
        
        // 2. 循环分页查询
        int page = 0;
        while (true) {
            // 模拟每次从数据库查 1 万条
            List<UserDTO> batch = userService.queryByPage(page, 10000);
            if (batch.isEmpty()) break;
            
            // 3. 追加写入 (组件自动判断是否超过 100 万行，超过自动切 Sheet2, Sheet3...)
            writer.append(batch);
            page++;
        }
    }
}
```
**优势**：
1.  **内存恒定**：无论导出 100 万还是 1000 万数据，内存占用始终保持在极低水平（仅缓存当前批次）。
2.  **自动分表**：内置计数器，达到阈值自动创建新 Sheet，防止 Excel 报错。
3.  **异常安全**：使用 `try-with-resources` 确保文件流正确关闭。
