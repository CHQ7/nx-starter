package com.yunqi.starter.idempotent.aspect;

import cn.hutool.core.util.StrUtil;
import com.yunqi.starter.core.exception.ServiceException;
import com.yunqi.starter.idempotent.annotation.Idempotent;
import com.yunqi.starter.idempotent.service.IdempotentTokenService;
import com.yunqi.starter.web.utils.ServletUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 * 幂等性切面
 * <p>
 * 拦截带有@Idempotent注解的方法，执行幂等性校验
 *
 * @author nx
 */
@Slf4j
@Aspect
@AutoConfiguration
@RequiredArgsConstructor
public class IdempotentAspect {

    private final IdempotentTokenService tokenService;

    @Before("@annotation(idempotent)")
    public void doBefore(JoinPoint point, Idempotent idempotent) {
        HttpServletRequest request = ServletUtils.getRequest();
        if (request == null) {
            log.warn("无法获取请求对象，跳过幂等性校验");
            return;
        }

        // 获取Token
        String token = extractToken(request, idempotent);
        if (StrUtil.isBlank(token)) {
            log.warn("请求中未找到幂等Token");
            throw new ServiceException("缺少幂等性校验Token，请先获取Token");
        }

        // 校验并消费Token
        boolean valid = tokenService.validateAndConsume(token);
        if (!valid) {
            log.warn("幂等Token校验失败，可能是重复请求: {}", token);
            throw new ServiceException(idempotent.message());
        }

        log.debug("幂等Token校验成功: {}", token);
    }

    /**
     * 从请求中提取Token
     *
     * @param request     请求对象
     * @param idempotent  幂等注解
     * @return Token字符串
     */
    private String extractToken(HttpServletRequest request, Idempotent idempotent) {
        String token = null;

        // 优先从请求头读取
        if (idempotent.fromHeader()) {
            token = request.getHeader(idempotent.headerName());
            if (StrUtil.isNotBlank(token)) {
                return token;
            }
        }

        // 从请求参数读取
        token = request.getParameter(idempotent.paramName());
        if (StrUtil.isNotBlank(token)) {
            return token;
        }

        // 尝试从Header中再次读取（兼容性处理）
        token = request.getHeader(idempotent.paramName());

        return token;
    }
}
