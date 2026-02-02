package com.hsxy.dessert.Util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;

    // 成功（无数据）
    public static <T> Result<T> success() {
        return new Result<>(1, "success", null);
    }

    // 成功（带数据）
    public static <T> Result<T> success(T data) {
        return new Result<>(1, "success", data);
    }

    // 失败
    public static <T> Result<T> error(String msg) {
        return new Result<>(0, msg, null);
    }

    public Result<T> code(Integer code) {
        this.code = code;
        return this;
    }

}