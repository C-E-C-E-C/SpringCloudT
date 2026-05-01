package org.example.common.pojo;

import lombok.Data;

/**
 * 统一返回结果。
 *
 * @param <T> 数据类型
 */
@Data
public class Result<T> {

    /**
     * 状态码。
     */
    private Integer code;

    /**
     * 提示信息。
     */
    private String message;

    /**
     * 响应数据。
     */
    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("成功");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    public static <T> Result<T> fail(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }
}