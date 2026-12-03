package com.example.malldemo.controller;

import com.example.malldemo.auth.RequireRole;
import com.example.malldemo.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @RequireRole("ADMIN")
    @GetMapping("/ping")
    public Result<String> ping() {
        return Result.success("管理员访问成功");
    }
}
