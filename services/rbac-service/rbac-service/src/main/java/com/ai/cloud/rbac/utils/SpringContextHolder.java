package com.ai.cloud.rbac.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/** Spring容器上下文持有者 */
@Component
public class SpringContextHolder implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {

        SpringContextHolder.applicationContext = applicationContext;
    }

    /** 获取Spring容器上下文 */
    public static ApplicationContext getApplicationContext() {

        return applicationContext;
    }

    /** 从Spring容器中获取Bean */
    @SuppressWarnings("unchecked")
    public static <T> T getBean(String name) {

        return (T) applicationContext.getBean(name);
    }

    /** 从Spring容器中获取Bean */
    public static <T> T getBean(Class<T> clazz) {

        return applicationContext.getBean(clazz);
    }

    /** 从Spring容器中获取Bean */
    public static <T> T getBean(String name, Class<T> clazz) {

        return applicationContext.getBean(name, clazz);
    }
}
