package com.bookmanage.exception;

import com.bookmanage.utils.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * <p>
 * 使用@RestControllerAdvice注解，拦截所有Controller层抛出的异常，
 * 将异常信息统一封装为Result对象返回给前端，避免直接暴露异常堆栈信息。
 * </p>
 *
 * <p>
 * 处理的异常类型：
 * <ul>
 *     <li>BusinessException - 自定义业务异常，返回业务错误信息</li>
 *     <li>MethodArgumentNotValidException - 参数校验异常，返回校验失败的字段和原因</li>
 *     <li>Exception - 其他所有未预期的异常，返回通用错误信息</li>
 * </ul>
 * </p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理自定义业务异常
     * <p>
     * 业务异常是可预期的，例如"用户名已存在"、"密码错误"等，
     * 直接将异常中的code和message返回给前端即可。
     * </p>
     *
     * @param e 业务异常对象
     * @return 包含错误信息的统一返回结果
     */
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e) {
        log.warn("业务异常：code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常
     * <p>
     * 当Controller方法的参数使用@Valid或@Validated注解进行校验，
     * 且校验不通过时，Spring会抛出MethodArgumentNotValidException异常。
     * 本方法将所有校验失败的字段和原因拼接成字符串返回给前端。
     * </p>
     *
     * @param e 参数校验异常对象
     * @return 包含校验错误信息的统一返回结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        // 获取所有校验失败的字段错误
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();
        // 将所有错误信息拼接成一个字符串，以逗号分隔
        String errorMsg = fieldErrors.stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验异常：{}", errorMsg);
        return Result.error(400, errorMsg);
    }

    /**
     * 处理所有其他未预期的异常
     * <p>
     * 作为兜底的异常处理方法，捕获所有未被上述方法处理的异常。
     * 为了安全起见，不将具体异常信息返回给前端，只返回通用错误提示。
     * 异常的详细信息会记录到日志中，便于排查问题。
     * </p>
     *
     * @param e 异常对象
     * @return 包含通用错误信息的统一返回结果
     */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("系统异常：", e);
        return Result.error(500, "系统繁忙，请稍后再试");
    }
}
