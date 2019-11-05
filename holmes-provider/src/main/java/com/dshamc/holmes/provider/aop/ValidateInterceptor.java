package com.dshamc.holmes.provider.aop;

import com.dshamc.holmes.Holmes;
import com.google.common.collect.Lists;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.ui.Model;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.util.List;

/**
 * @author lynn
 * @date 2019/11/4 14:11
 * @since v1.0.0
 */
@Aspect
public class ValidateInterceptor implements Ordered {


    @Around(value = "@annotation(holmes)")
    public Object around(ProceedingJoinPoint joinPoint, Holmes holmes) throws Throwable {

        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        if (AnnotationUtils.findAnnotation(method, Holmes.class) == null) {
            return joinPoint.proceed();
        }


        // 校验策略 key
        String strategy = holmes.strategyKey();






        List<Object> argumentList = getArguments(joinPoint.getArgs());

        for (Object obj : argumentList) {
            Class<?> aClass = obj.getClass();


        }


        return joinPoint.proceed();
    }

    private List<Object> getArguments(Object[] arguments) {
        List<Object> args = Lists.newArrayList();
        for (Object arg : arguments) {
            if (arg == null) {
                continue;
            }
            if (!isExclude(arg)) {
                args.add(arg);
            }
        }
        return args;
    }


    /**
     * 全局定义过滤哪些参数
     *
     * @param arg 入参
     * @return 是否过滤
     * @author lynn
     * @date 2019/11/4 14:24
     * @since v1.0.0
     */
    private boolean isExclude(Object arg) {
        if (HttpServletRequest.class.isAssignableFrom(arg.getClass())) {
            return true;
        }
        if (HttpServletResponse.class.isAssignableFrom(arg.getClass())) {
            return true;
        }
        if (HttpSession.class.isAssignableFrom(arg.getClass())) {
            return true;
        }
        if (Model.class.isAssignableFrom(arg.getClass())) {
            return true;
        }
        // ...


        return false;
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
