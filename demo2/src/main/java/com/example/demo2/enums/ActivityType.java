package com.example.demo2.enums;

public enum ActivityType {
    CALL(1, "Cuộc gọi với khách hàng"),
    MEETING(2, "Cuộc gặp"),
    EMAIL_QUOTE(3, "Gửi email báo giá"),
    EMAIL_TRANS(4, "Gửi email giao dịch");
    
    private final int value;
    private final String description;

    ActivityType(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }
}