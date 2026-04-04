package com.ai.cloud.common.core.pagination;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 通用分页对象 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Page<T> {

    /** 当前页 */
    private long current = 1;

    /** 每页显示条数 */
    private long size = 10;

    /** 总数 */
    private long total;

    /** 数据列表 */
    private List<T> records;

    /** 总页数 */
    private long pages;

    public Page(long current, long size) {
        this.current = current;
        this.size = size;
    }

    public Page(long current, long size, long total) {
        this.current = current;
        this.size = size;
        this.total = total;
        if (size > 0) {
            this.pages = (total + size - 1) / size;
        }
    }

    /** 是否有下一页 */
    public boolean hasNext() {
        return current < pages;
    }

    /** 是否有上一页 */
    public boolean hasPrevious() {
        return current > 1;
    }

    /** 计算偏移量 */
    public long offset() {
        return (current - 1) * size;
    }

    /** 是否为第一页 */
    public boolean isFirst() {
        return current == 1;
    }

    /** 是否为最后一页 */
    public boolean isLast() {
        return current == pages;
    }
}
