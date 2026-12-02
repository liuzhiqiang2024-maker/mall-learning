package com.example.malldemo.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LoginFail {
    private String username;
    private Integer failCount;
    private LocalDateTime lockUntil;
    private LocalDateTime updateTime;

}
