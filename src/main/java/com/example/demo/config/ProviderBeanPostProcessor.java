package com.example.demo.config;

import com.example.demo.tp.EmailNotificationService;
import com.example.demo.tp.NotificationService;
import com.example.demo.tp.SmsNotificationService;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.cglib.proxy.Proxy;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class ProviderBeanPostProcessor implements BeanPostProcessor {
    private final Environment environment;

    public ProviderBeanPostProcessor(Environment environment) {
        this.environment = environment;
    }

    @Override
public Object postProcessBeforeInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException{
    if(bean instanceof EmailNotificationService mailService){
        String provider = environment.getProperty("notification.provider", "DefaultProvider");
        mailService.setProvider(provider);
    }
    if(bean instanceof SmsNotificationService smsService){
        String gateway = environment.getProperty("notification.gateway", "DefaultGateway");
        smsService.setGateway(gateway);
    }
    return bean;
}
@Override
public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException{
    if (bean instanceof NotificationService target) {
        return Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (proxy, method, args) -> {
                    long start = System.currentTimeMillis();
                    System.out.println("[PROXY - BEFORE] bean=" + beanName
                            + ", method=" + method.getName()
                            + ", args=" + Arrays.toString(args));
                    try {
                        return method.invoke(target, args);
                    } finally {
                        long duration = System.currentTimeMillis() - start;
                        System.out.println("[PROXY - AFTER] bean=" + beanName
                                + ", method=" + method.getName()
                                + " (" + duration + " ms)");
                    }
                }
        );
    }
    return bean;
}
}
