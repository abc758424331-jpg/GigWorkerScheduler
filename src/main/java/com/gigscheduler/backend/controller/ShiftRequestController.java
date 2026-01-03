package com.gigscheduler.backend.controller;

import com.gigscheduler.backend.entity.ShiftRequest;
import com.gigscheduler.backend.mapper.ShiftMapper;
import com.gigscheduler.backend.mapper.ShiftRequestMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/market")
public class ShiftRequestController {

    @Autowired
    private ShiftRequestMapper requestMapper;

    @Autowired
    private ShiftMapper shiftMapper;

    // 1. 我要转让 (发起申请)
    // POST http://localhost:8080/market/apply
    // Body: { "shiftId": 1, "fromUserId": 1, "reason": "急事" }
    @PostMapping("/apply")
    public String applyForTrade(@RequestBody ShiftRequest request) {
        requestMapper.insert(request);
        return "✅ 申请已提交，已挂入交易大厅！";
    }

    // 2. 查看交易大厅 (查看谁在转让班次)
    // GET http://localhost:8080/market/list
    @GetMapping("/list")
    public List<Map<String, Object>> getMarketList() {
        return requestMapper.findAllPending();
    }

    // 3. 我要抢单 (核心业务！)
    // POST http://localhost:8080/market/accept?requestId=1&newUserId=2
    @PostMapping("/accept")
    @Transactional // 【关键】开启事务：下面的操作要么全成，要么全败
    public String acceptTrade(@RequestParam Integer requestId, @RequestParam Integer newUserId) {
        // 第一步：查出这个申请单
        ShiftRequest request = requestMapper.findById(requestId);
        if (request == null || !"PENDING".equals(request.getStatus())) {
            throw new RuntimeException("❌ 手慢了！该订单已被抢走或不存在。");
        }

        // 第二步：更新订单状态为 "APPROVED" (成交)，并记录是谁接的单
        requestMapper.updateStatus(requestId, newUserId, "APPROVED");

        // 第三步：【真正的移交】修改排班表，把这个班的主人改成新用户
        shiftMapper.changeShiftOwner(request.getShiftId(), newUserId);

        return "🎉 抢单成功！排班已自动变更到您名下。";
    }
}