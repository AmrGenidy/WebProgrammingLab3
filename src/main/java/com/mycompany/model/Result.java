package com.mycompany.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Result implements Serializable {

    private Long id;
    private Double x;
    private Double y;
    private Double r;
    private Boolean hitStatus;
    private LocalDateTime attemptTime;
    private Long executionTime;

    public Result() {
    }

    public Result(Double x, Double y, Double r, Boolean hitStatus, LocalDateTime attemptTime, Long executionTime) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hitStatus = hitStatus;
        this.attemptTime = attemptTime;
        this.executionTime = executionTime;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }

    public Double getR() {
        return r;
    }

    public void setR(Double r) {
        this.r = r;
    }

    public Boolean getHitStatus() {
        return hitStatus;
    }

    public void setHitStatus(Boolean hitStatus) {
        this.hitStatus = hitStatus;
    }

    public LocalDateTime getAttemptTime() {
        return attemptTime;
    }

    public void setAttemptTime(LocalDateTime attemptTime) {
        this.attemptTime = attemptTime;
    }

    public Long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(Long executionTime) {
        this.executionTime = executionTime;
    }

    @Override
    public String toString() {
        return "Result{" +
                "x=" + x +
                ", y=" + y +
                ", r=" + r +
                ", hitStatus=" + hitStatus +
                '}';
    }
}