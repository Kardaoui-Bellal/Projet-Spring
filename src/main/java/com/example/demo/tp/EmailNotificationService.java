package com.example.demo.tp;

public class EmailNotificationService implements NotificationService {
    private String provider;
    public void setProvider(String provider) {
        this.provider = provider;
    }
    @Override
    public void notify(String message) {
        System.out.println("[" + provider + "] " + message);
    }
}
