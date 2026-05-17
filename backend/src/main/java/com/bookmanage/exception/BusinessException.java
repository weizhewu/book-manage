package com.bookmanage.exception;

import lombok.Getter;

/**
 * 自定义业务异常类
 * <p>
 * 用于在业务逻辑中抛出可预期的异常，例如：
 * <ul>
 *     <li>用户名已存在</li>
 *     <li>密码错误</li>
 *     <li>图书库存不足</li>
 *     <li>借阅数量超过限制</li>
 * </ul>
 * </p>
 *
 * <p>
 * 业务异常会被全局异常处理器（GlobalExceptionHandler）捕获，
 * 并将code和message封装到统一返回结果中返回给前端。
 * </p>
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误状态码，默认500
     */
    private Integer code;

    /**
     * 错误提示信息
     */
    private String message;

    /**
     * 构造方法 - 仅指定错误信息，状态码默认500
     *
     * @param message 错误提示信息
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    /**
     * 构造方法 - 指定状态码和错误信息
     *
     * @param code    错误状态码
     * @param message 错误提示信息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
}
