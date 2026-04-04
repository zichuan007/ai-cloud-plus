package com.ai.cloud.common.core.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 多项数据响应封装 - 用于分页或列表接口 数据格式: { data: [], total: 0, size: 10, current: 1, pages: 1 } */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MultiResponse<T> {

    /** 列表数据 */
    private List<T> data;

    /** 总记录数 */
    private long total;

    /** 每页大小 */
    private int size;

    /** 当前页码 */
    private int current;

    /** 总页数 */
    private long pages;

    /** 成功响应 - 无分页信息 */
    public static <T> MultiResponse<T> success(List<T> data) {
        MultiResponse<T> response = new MultiResponse<>();
        response.setData(data);
        response.setTotal(data != null ? data.size() : 0);
        response.setSize(0);
        response.setCurrent(1);
        response.setPages(data != null && !data.isEmpty() ? 1 : 0);
        return response;
    }

    /**
     * 成功响应 - 带分页信息
     *
     * @param data 数据列表
     * @param total 总记录数
     * @param size 每页大小
     * @param current 当前页码
     */
    public static <T> MultiResponse<T> success(List<T> data, long total, int size, int current) {
        MultiResponse<T> response = new MultiResponse<>();
        response.setData(data);
        response.setTotal(total);
        response.setSize(size);
        response.setCurrent(current);
        response.setPages(size > 0 ? (long) Math.ceil((double) total / size) : 0);
        return response;
    }

    /** 空响应 */
    public static <T> MultiResponse<T> empty() {
        MultiResponse<T> response = new MultiResponse<>();
        response.setData(List.of());
        response.setTotal(0);
        response.setSize(10);
        response.setCurrent(1);
        response.setPages(0);
        return response;
    }
}
