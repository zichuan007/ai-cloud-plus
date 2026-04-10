package com.ai.cloud.common.file.excel.listener;

import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelDataConvertException;

import com.ai.cloud.common.file.excel.ExcelUtil;

/**
 * Excel 进度回调监听器 适用于超大文件导入，实时反馈进度百分比
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
public class ProgressImportListener<T> extends AnalysisEventListener<T> {

    private static final Logger log = LoggerFactory.getLogger(ProgressImportListener.class);

    /** 进度回调接口 */
    private final Consumer<ImportProgress> progressCallback;

    /** 数据处理回调 */
    private final Consumer<T> dataConsumer;

    /** 当前处理行数 */
    private int processedCount = 0;

    /** 总行数 (如果 Excel 中包含总行数信息) */
    private int totalCount = 0;

    /** 导入结果 */
    private final ExcelUtil.ExcelImportResult result = new ExcelUtil.ExcelImportResult();

    public ProgressImportListener(
            Consumer<ImportProgress> progressCallback, Consumer<T> dataConsumer) {
        this.progressCallback = progressCallback;
        this.dataConsumer = dataConsumer;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        processedCount++;

        try {
            dataConsumer.accept(data);
            result.setSuccessCount(result.getSuccessCount() + 1);
        } catch (Exception e) {
            result.addError(processedCount, e.getMessage());
        }

        // 每处理 100 行或 10% 进度触发一次回调
        if (processedCount % 100 == 0
                || (totalCount > 0 && processedCount % (totalCount / 10) == 0)) {
            reportProgress();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 最终进度 100%
        reportProgress();
        log.info(
                "Excel 导入完成，总计 {} 行，成功 {} 行，失败 {} 行",
                processedCount,
                result.getSuccessCount(),
                result.getErrorRows().size());
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        if (exception instanceof ExcelDataConvertException) {
            ExcelDataConvertException convertException = (ExcelDataConvertException) exception;
            String msg =
                    String.format(
                            "第 %d 行，第 %d 列数据格式错误",
                            convertException.getRowIndex() + 1,
                            convertException.getColumnIndex() + 1);
            result.addError(convertException.getRowIndex() + 1, msg);
        }
    }

    /** 上报进度 */
    private void reportProgress() {
        ImportProgress progress = new ImportProgress();
        progress.setProcessedCount(processedCount);
        progress.setTotalCount(totalCount);
        progress.setSuccessCount(result.getSuccessCount());
        progress.setErrorCount(result.getErrorRows().size());

        if (totalCount > 0) {
            progress.setPercentage((int) ((processedCount * 100.0) / totalCount));
        } else {
            // 未知总数时，用已处理行数估算
            progress.setPercentage(Math.min(processedCount, 99));
        }

        progressCallback.accept(progress);
    }

    /** 设置总行数 (如果业务方能提前获取) */
    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public ExcelUtil.ExcelImportResult getResult() {
        return result;
    }

    /** 导入进度信息 */
    public static class ImportProgress {
        /** 已处理行数 */
        private int processedCount;

        /** 总行数 */
        private int totalCount;

        /** 成功行数 */
        private int successCount;

        /** 错误行数 */
        private int errorCount;

        /** 进度百分比 (0-100) */
        private int percentage;

        public int getProcessedCount() {
            return processedCount;
        }

        public void setProcessedCount(int processedCount) {
            this.processedCount = processedCount;
        }

        public int getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
        }

        public int getSuccessCount() {
            return successCount;
        }

        public void setSuccessCount(int successCount) {
            this.successCount = successCount;
        }

        public int getErrorCount() {
            return errorCount;
        }

        public void setErrorCount(int errorCount) {
            this.errorCount = errorCount;
        }

        public int getPercentage() {
            return percentage;
        }

        public void setPercentage(int percentage) {
            this.percentage = percentage;
        }
    }
}
