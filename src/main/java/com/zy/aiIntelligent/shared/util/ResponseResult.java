package com.zy.aiIntelligent.shared.util;

import com.zy.aiIntelligent.shared.constant.CommonConstant;
import lombok.Data;

/**
 * 统一响应结果
 */
@Data
public class ResponseResult<T> {

    private Integer code;
    private String message;
    private T data;

    public static <T> ResponseResult<T> success() {
        ResponseResult<T> result = new ResponseResult<>();
        result.setCode(CommonConstant.SUCCESS_CODE);
        result.setMessage("操作成功");
        return result;
    }

    public static <T> ResponseResult<T> success(T data) {
        ResponseResult<T> result = new ResponseResult<>();
        result.setCode(CommonConstant.SUCCESS_CODE);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    public static <T> ResponseResult<T> success(String message, T data) {
        ResponseResult<T> result = new ResponseResult<>();
        result.setCode(CommonConstant.SUCCESS_CODE);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    public static <T> ResponseResult<T> error(String message) {
        ResponseResult<T> result = new ResponseResult<>();
        result.setCode(CommonConstant.ERROR_CODE);
        result.setMessage(message);
        return result;
    }

    public static <T> ResponseResult<T> error(Integer code, String message) {
        ResponseResult<T> result = new ResponseResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
