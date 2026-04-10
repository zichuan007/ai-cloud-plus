package com.ai.cloud.common.file.pdf;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import javax.servlet.http.HttpServletResponse;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.util.Matrix;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

/**
 * PDF 处理工具 支持 HTML 转 PDF，加水印等
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
public class PdfUtil {

    private static final Logger log = LoggerFactory.getLogger(PdfUtil.class);

    /** HTML 转 PDF 并下载 */
    public static void exportHtmlToPdf(
            HttpServletResponse response, String fileName, String htmlContent) {

        try {
            response.setContentType("application/pdf");
            response.setCharacterEncoding("utf-8");
            String encodedName =
                    URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader(
                    "Content-disposition", "attachment;filename*=utf-8''" + encodedName + ".pdf");

            OutputStream os = response.getOutputStream();
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(htmlContent, null);
            builder.toStream(os);

            // 🌟 加载中文字体
            loadChineseFont(builder);

            builder.run();
            os.flush();
        } catch (Exception e) {
            log.error("PDF 生成失败", e);
            throw new RuntimeException("PDF 生成失败", e);
        }
    }

    /** 🌟🌟 给 PDF 添加文字水印 (支持中文) */
    public static void addWatermarkAndDownload(
            InputStream sourceIn,
            HttpServletResponse response,
            String fileName,
            String watermarkText) {

        try {
            response.setContentType("application/pdf");
            response.setCharacterEncoding("utf-8");
            String encodedName =
                    URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader(
                    "Content-disposition", "attachment;filename*=utf-8''" + encodedName + ".pdf");

            try (PDDocument document = PDDocument.load(sourceIn)) {
                PDFont font = loadChineseFontForPdfBox(document);

                for (PDPage page : document.getPages()) {
                    float pageWidth = page.getMediaBox().getWidth();
                    float pageHeight = page.getMediaBox().getHeight();

                    try (PDPageContentStream contentStream =
                            new PDPageContentStream(
                                    document,
                                    page,
                                    PDPageContentStream.AppendMode.APPEND,
                                    true,
                                    true)) {
                        contentStream.setFont(font, 40);
                        contentStream.setNonStrokingColor(0.8f, 0.8f, 0.8f);

                        Matrix matrix = new Matrix(1f, 1f, -1f, 1f, pageWidth / 2, pageHeight / 2);
                        contentStream.setTextMatrix(matrix);

                        contentStream.beginText();
                        contentStream.newLineAtOffset(0, 0);
                        contentStream.showText(watermarkText);
                        contentStream.endText();
                    }
                }
                document.save(response.getOutputStream());
            }
        } catch (IOException e) {
            log.error("PDF 添加水印失败", e);
            throw new RuntimeException("PDF 添加水印失败", e);
        }
    }

    private static void loadChineseFont(PdfRendererBuilder builder) {

        String[] fontPaths = {
            "C:/Windows/Fonts/msyh.ttc",
            "C:/Windows/Fonts/simsun.ttc",
            "/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc"
        };

        for (String path : fontPaths) {
            File fontFile = new File(path);
            if (fontFile.exists()) {
                try {
                    builder.useFont(fontFile, "ChineseFont");
                    log.info("成功加载中文字体: {}", path);
                    return;
                } catch (Exception e) {
                    log.warn("字体加载失败: {}", path, e);
                }
            }
        }
        log.warn("未找到系统中文字体，PDF 中文可能显示异常。");
    }

    private static PDFont loadChineseFontForPdfBox(PDDocument document) throws IOException {

        String[] fontPaths = {"C:/Windows/Fonts/msyh.ttc", "C:/Windows/Fonts/simsun.ttc"};

        for (String path : fontPaths) {
            File fontFile = new File(path);
            if (fontFile.exists()) {
                try (InputStream is = Files.newInputStream(Paths.get(path))) {
                    return PDType0Font.load(document, is);
                } catch (Exception e) {
                    log.warn("PDFBox 字体加载失败: {}", path, e);
                }
            }
        }
        log.error("严重：未找到中文字体，PDF 水印将无法正确显示中文！");
        throw new RuntimeException("未找到系统中文字体 (msyh.ttc 或 simsun.ttc)");
    }
}
