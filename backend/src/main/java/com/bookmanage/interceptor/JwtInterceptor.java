package com.bookmanage.interceptor;

import com.bookmanage.utils.JwtUtils;
import com.bookmanage.utils.ThreadLocalUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.bookmanage.utils.Result;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT拦截器
 * <p>
 * 实现Spring的HandlerInterceptor接口，在请求到达Controller之前进行token验证。
 * 从请求头Authorization中获取JWT令牌，验证其有效性，
 * 并将用户信息存入ThreadLocal供后续业务逻辑使用。
 * </p>
 *
 * <p>
 * 工作流程：
 * <ol>
 *     <li>从请求头获取Authorization字段</li>
 *     <li>检查是否为Bearer格式的token</li>
 *     <li>解析token获取用户信息</li>
 *     <li>将用户信息存入ThreadLocal</li>
 *     <li>请求结束后清除ThreadLocal</li>
 * </ol>
 * </p>
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用于将对象序列化为JSON字符串
     */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 请求预处理方法
     * <p>
     * 在请求到达Controller之前执行，验证JWT令牌的有效性。
     * 如果token有效，将用户信息存入ThreadLocal并放行请求；
     * 如果token无效或缺失，返回401未登录的错误响应。
     * </p>
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  处理器对象
     * @return true-放行请求，false-拦截请求
     * @throws Exception 处理过程中可能抛出的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS预检请求直接放行（CORS跨域预检）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头中获取Authorization字段
        String authHeader = request.getHeader("Authorization");

        // 检查Authorization是否为空或不是Bearer格式
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("请求未携带token，URI: {}", request.getRequestURI());
            // 返回401未登录错误
            sendErrorResponse(response, 401, "未登录或登录已过期，请重新登录");
            return false;
        }

        // 提取token（去掉"Bearer "前缀）
        String token = authHeader.substring(7);

        try {
            // 解析token，获取用户信息
            Claims claims = jwtUtils.parseToken(token);

            // 将用户信息存入ThreadLocal，供后续业务使用
            Map<String, Object> userInfo = new HashMap<>(4);
            userInfo.put("id", claims.get("id"));
            userInfo.put("username", claims.get("username"));
            userInfo.put("role", claims.get("role"));
            ThreadLocalUtils.set(userInfo);

            // 同时存入request属性，方便在某些场景下使用
            request.setAttribute("userId", claims.get("id"));
            request.setAttribute("username", claims.get("username"));
            request.setAttribute("role", claims.get("role"));

            log.debug("token验证通过，用户: {}, 角色: {}", claims.get("username"), claims.get("role"));
            return true;

        } catch (Exception e) {
            log.warn("token验证失败: {}", e.getMessage());
            // token无效或已过期，返回401错误
            sendErrorResponse(response, 401, "登录已过期，请重新登录");
            return false;
        }
    }

    /**
     * 请求完成后的回调方法
     * <p>
     * 在整个请求处理完成后（包括视图渲染）执行，
     * 清除ThreadLocal中的用户信息，防止内存泄漏。
     * </p>
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     * @param handler  处理器对象
     * @param ex       异常对象（如果有的话）
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清除ThreadLocal，防止内存泄漏
        ThreadLocalUtils.remove();
    }

    /**
     * 向客户端发送错误响应
     * <p>
     * 将错误信息封装为统一返回结果的JSON格式，写入响应体。
     * </p>
     *
     * @param response HTTP响应对象
     * @param code     错误状态码
     * @param message  错误提示信息
     * @throws Exception 写入响应时可能抛出的异常
     */
    private void sendErrorResponse(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        Result result = Result.error(code, message);
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(result));
    }
}
