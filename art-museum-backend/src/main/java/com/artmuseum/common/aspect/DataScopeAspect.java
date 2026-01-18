package com.artmuseum.common.aspect;

import com.artmuseum.common.constant.UserRole;
import com.artmuseum.common.utils.DataScopeContext;
import com.artmuseum.common.utils.UserContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 数据范围切面
 * 自动为美术馆管理员和员工添加数据隔离
 */
@Aspect
@Component
@Order(1)  // 确保在事务切面之前执行
public class DataScopeAspect {
    
    /**
     * 拦截所有Service层的方法
     */
    @Around("execution(* com.artmuseum.service..*.*(..))")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        try {
            // 获取当前用户信息
            String role = UserContext.getRole();
            Long museumId = UserContext.getMuseumId();
            
            // 超级管理员可以查看所有数据
            if (UserRole.canViewAllData(role)) {
                DataScopeContext.setSkipFilter(true);
            }
            // 美术馆管理员和员工只能查看本馆数据
            else if (UserRole.needMuseumId(role)) {
                if (museumId == null) {
                    throw new RuntimeException("美术馆管理员/员工必须关联美术馆");
                }
                DataScopeContext.setMuseumId(museumId);
            }
            // 普通用户可以查看所有已发布的数据（在Service层控制）
            else {
                DataScopeContext.setSkipFilter(true);
            }
            
            return point.proceed();
        } finally {
            // 清除数据范围上下文
            DataScopeContext.clear();
        }
    }
}
