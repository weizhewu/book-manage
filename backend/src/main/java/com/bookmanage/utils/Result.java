package com.bookmanage.utils;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回结果类
 * <p>
 * 用于封装所有接口的返回数据，保证前后端数据交互格式统一。
 * 包含状态码（code）、提示信息（message）和返回数据（data）三个字段。
 * </p>
 *
 * 常用状态码说明：
 * <ul>
 *     <li>200 - 操作成功</li>
 *     <li>400 - 参数错误</li>
 *     <li>401 - 未登录或登录已过期</li>
 *     <li>403 - 无权限访问</li>
 *     <li>500 - 服务器内部错误</li>
 * </ul>
 */
@Data
public class Result implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 状态码 */
    private Integer code;

    /** 提示信息 */
    private String message;

    /** 返回数据 */
    private Object data;

    /**
     * 私有构造方法，防止外部直接实例化，强制使用静态工厂方法
     */
    private Result() {
    }

    /**
     * 操作成功，不返回数据
     *
     * @return 成功的Result对象
     */
    public static Result success() {
        Result result = new Result();
        result.setCode(200);
        result.setMessage("操作成功");
        return result;
    }

    /**
     * 操作成功，返回数据
     *
     * @param data 返回的数据对象
     * @return 成功的Result对象
     */
    public static Result success(Object data) {
        Result result = new Result();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 操作成功，自定义提示信息并返回数据
     *
     * @param message 自定义提示信息
     * @param data    返回的数据对象
     * @return 成功的Result对象
     */
    public static Result success(String message, Object data) {
        Result result = new Result();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /**
     * 操作失败，使用默认错误信息
     *
     * @return 失败的Result对象
     */
    public static Result error() {
        Result result = new Result();
        result.setCode(500);
        result.setMessage("操作失败");
        return result;
    }

    /**
     * 操作失败，自定义错误信息
     *
     * @param message 自定义错误信息
     * @return 失败的Result对象
     */
    public static Result error(String message) {
        Result result = new Result();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }

    /**
     * 操作失败，自定义状态码和错误信息
     *
     * @param code    自定义状态码
     * @param message 自定义错误信息
     * @return 失败的Result对象
     */
    public static Result error(Integer code, String message) {
        Result result = new Result();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
