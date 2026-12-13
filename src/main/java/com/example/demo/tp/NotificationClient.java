package com.example.demo.tp;

import org.springframework.stereotype.Component;
@Component
public class NotificationClient {
    private final NotificationService service;
    public NotificationClient(NotificationService service) {
        this.service = service;
        System.out.println("NotificationClient créé");
    }
}
