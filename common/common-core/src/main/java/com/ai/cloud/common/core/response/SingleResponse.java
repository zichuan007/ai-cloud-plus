package com.ai.cloud.common.core.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 单项数据响应封装 - 用于单个实体或操作结果接口 数据格式: { data: {} 或操作结果 } */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SingleResponse<T> {

    /** 单个数据对象或操作结果 */
    private T data;

    /** 成功响应 */
    public static <T> SingleResponse<T> success(T data) {
        SingleResponse<T> response = new SingleResponse<>();
        response.setData(data);
        return response;
    }

    /** 空响应 */
    public static <T> SingleResponse<T> empty() {
        return new SingleResponse<>();
    }
}
