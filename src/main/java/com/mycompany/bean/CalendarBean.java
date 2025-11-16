package com.mycompany.bean;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Named
@ApplicationScoped
public class CalendarBean implements Serializable {

    private LocalDateTime currentTime;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public CalendarBean() {
        this.currentTime = LocalDateTime.now();
    }

    public void updateTime() {
        this.currentTime = LocalDateTime.now();
    }

    public String getCurrentTimeString() {
        return currentTime.format(FORMATTER);
    }
}
