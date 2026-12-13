package com.example.demo.tp;

public class SmsNotificationService  implements NotificationService {
    private String gateway;
    public void setGateway(String gateway) {
        this.gateway = gateway;
    }
    @Override
    public void notify(String message) {
        System.out.println("[" + gateway + "] " + message);
    }
}
