package com.ai.cloud.common.file.excel.listener;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelDataConvertException;

import com.ai.cloud.common.file.excel.ExcelUtil;

/**
 * Excel 批量导入监听器 自动攒够 batchSize 条数据后触发批量处理，避免频繁 IO
 *
 * @author libin
 * @version V1.0
 * @since 2026-04-09
 */
public class BatchImportListener<T> extends AnalysisEventListener<T> {

    private static final Logger log = LoggerFactory.getLogger(BatchImportListener.class);

    /** 缓存的数据列表 */
    private final List<T> cachedDataList = new ArrayList<>();

    /** 批量处理阈值 */
    private final int batchSize;

    /** 批量处理回调 */
    private final Consumer<List<T>> batchConsumer;

    /** 导入结果 */
    private final ExcelUtil.ExcelImportResult result = new ExcelUtil.ExcelImportResult();

    /** 当前行号 */
    private int currentRowIndex = 0;

    public BatchImportListener(int batchSize, Consumer<List<T>> batchConsumer) {
        if (batchSize <= 0) {
            throw new IllegalArgumentException("batchSize 必须大于 0");
        }
        if (batchConsumer == null) {
            throw new IllegalArgumentException("batchConsumer 不能为空");
        }
        this.batchSize = batchSize;
        this.batchConsumer = batchConsumer;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        currentRowIndex++;
        cachedDataList.add(data);

        // 达到批次阈值，触发批量处理
        if (cachedDataList.size() >= batchSize) {
            doBatchProcess();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 处理剩余不足 batchSize 的数据
        if (!cachedDataList.isEmpty()) {
            doBatchProcess();
        }
        log.info(
                "Excel 导入完成，总计处理 {} 行，成功 {} 行，失败 {} 行",
                currentRowIndex,
                result.getSuccessCount(),
                result.getErrorRows().size());
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        if (exception instanceof ExcelDataConvertException) {
            ExcelDataConvertException convertException = (ExcelDataConvertException) exception;
            String msg =
                    String.format(
                            "第 %d 行，第 %d 列数据格式错误: %s",
                            convertException.getRowIndex() + 1,
                            convertException.getColumnIndex() + 1,
                            exception.getMessage());
            result.addError(convertException.getRowIndex() + 1, msg);
        } else {
            result.addError(currentRowIndex, exception.getMessage());
        }
    }

    /** 执行批量处理 */
    private void doBatchProcess() {
        try {
            batchConsumer.accept(new ArrayList<>(cachedDataList));
            result.setSuccessCount(result.getSuccessCount() + cachedDataList.size());
        } catch (Exception e) {
            log.error("批量处理数据失败，批次大小: {}", cachedDataList.size(), e);
            // 记录批次错误
            result.addError(currentRowIndex, "批量处理失败: " + e.getMessage());
        } finally {
            // 清空缓存
            cachedDataList.clear();
        }
    }

    public ExcelUtil.ExcelImportResult getResult() {
        return result;
    }
}
