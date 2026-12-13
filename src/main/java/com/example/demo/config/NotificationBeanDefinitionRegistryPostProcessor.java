package com.example.demo.config;

import com.example.demo.tp.EmailNotificationService;
import com.example.demo.tp.SmsNotificationService;
import com.example.demo.tp.NotificationService;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class NotificationBeanDefinitionRegistryPostProcessor
        implements BeanDefinitionRegistryPostProcessor, EnvironmentAware {

    private Environment environment;

    @Override
    public void setEnvironment(@NonNull Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
        String type = environment.getProperty("notification.type", "sms").trim().toLowerCase();

        String[] existingNames = registry.getBeanDefinitionNames();
        for (String name : existingNames) {
            BeanDefinition bd = registry.getBeanDefinition(name);
            String beanClassName = bd.getBeanClassName();
            if (beanClassName != null) {
                try {
                    Class<?> clazz = Class.forName(beanClassName);
                    if (NotificationService.class.isAssignableFrom(clazz)) {
                        registry.removeBeanDefinition(name);
                    }
                } catch (ClassNotFoundException ignored) {
                }
            }
        }

        Class<? extends NotificationService> targetClass = switch (type) {
            case "email" -> EmailNotificationService.class;
            case "sms" -> SmsNotificationService.class;
            default -> throw new IllegalArgumentException("Unsupported notification.type: " + type);
        };

        RootBeanDefinition beanDefinition = new RootBeanDefinition(targetClass);
        registry.registerBeanDefinition("notificationService", beanDefinition);
    }

}