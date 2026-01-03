package com.gigscheduler.backend.controller;

import com.gigscheduler.backend.dto.ShiftDTO;
import com.gigscheduler.backend.entity.Shift;
import com.gigscheduler.backend.mapper.ShiftMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/shift")
public class ShiftController {

    @Autowired
    private ShiftMapper shiftMapper;

    // 窗口1：查看所有排班 (保持 List<ShiftDTO> 不动)
    @GetMapping("/list")
    public List<ShiftDTO> list() {
        return shiftMapper.findAllWithNames();
    }

    // 窗口2：发布新排班 (【重点修改这里】增加防撞车逻辑)
    @GetMapping("/add")
    public String add(
            @RequestParam("userId") Integer userId,
            @RequestParam("date") String date,
            @RequestParam("start") String start,
            @RequestParam("end") String end
    ) {
        // 1. 先把字符串转成时间对象
        LocalDate workDate = LocalDate.parse(date);
        LocalTime startTime = LocalTime.parse(start);
        LocalTime endTime = LocalTime.parse(end);

        // 2. 【核心升级】呼叫侦察兵，检查有没有冲突
        int count = shiftMapper.countConflict(userId, workDate, startTime, endTime);

        if (count > 0) {
            // 3. 如果有冲突，直接驳回！
            return "❌ 失败：该员工在 " + date + " 的 " + start + "-" + end + " 时段已有 " + count + " 个排班！";
        }

        // 4. 如果没冲突，才执行插入逻辑
        Shift s = new Shift();
        s.setUserId(userId);
        s.setWorkDate(workDate);
        s.setStartTime(startTime);
        s.setEndTime(endTime);

        shiftMapper.insert(s); // 存入数据库
        return "✅ 成功给用户 " + userId + " 排班！日期：" + date;
    }
}