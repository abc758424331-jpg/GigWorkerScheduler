package com.gigscheduler.backend.controller;

import com.gigscheduler.backend.dto.AutoScheduleRequest;
import com.gigscheduler.backend.dto.ScheduleConfirmRequest;
import com.gigscheduler.backend.service.AutoScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/schedule")
public class AutoScheduleController {

    @Autowired
    private AutoScheduleService autoScheduleService;

    // 1. 预览接口 (对应 Service 的 previewSchedule)
    @PostMapping("/preview")
    public List<Map<String, Object>> preview(@RequestBody AutoScheduleRequest request) {
        return autoScheduleService.previewSchedule(request);
    }

    // 2. 确认接口 (对应 Service 的 confirmSchedule)
    // 注意：这里接收的是包含 items 清单的新版请求
    @PostMapping("/confirm")
    public String confirm(@RequestBody ScheduleConfirmRequest request) {
        autoScheduleService.confirmSchedule(request);
        return "✅ 排班已根据您的调整发布！";
    }
}