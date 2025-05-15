package com.example.my_backend_1.utils;

import lombok.Data;

/**
 * API响应工具类
 */
public class ResponseUtils {
    
    /**
     * 构建成功响应
     * @param data 响应数据
     * @param message 响应消息
     * @return 标准API响应
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(200, message, data);
    }
    
    /**
     * 构建成功响应（默认消息）
     * @param data 响应数据
     * @return 标准API响应
     */
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "操作成功");
    }
    
    /**
     * 构建无数据的成功响应
     * @param message 响应消息
     * @return 标准API响应
     */
    public static <T> ApiResponse<T> success(String message) {
        return success(null, message);
    }
    
    /**
     * 构建失败响应
     * @param code 错误码
     * @param message 错误消息
     * @return 标准API响应
     */
    public static <T> ApiResponse<T> error(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
    
    /**
     * 构建失败响应（默认错误码400）
     * @param message 错误消息
     * @return 标准API响应
     */
    public static <T> ApiResponse<T> error(String message) {
        return error(400, message);
    }
    
    /**
     * API响应对象
     * @param <T> 响应数据类型
     */
    @Data
    public static class ApiResponse<T> {
        private final int code;
        private final String message;
        private final T data;
    }
} 