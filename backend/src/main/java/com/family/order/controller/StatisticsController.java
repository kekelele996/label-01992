package com.family.order.controller;

import com.family.order.common.Result;
import com.family.order.dto.StatisticsRequest;
import com.family.order.service.StatisticsService;
import com.family.order.service.UserService;
import com.family.order.vo.StatisticsVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final UserService userService;

    public StatisticsController(StatisticsService statisticsService, UserService userService) {
        this.statisticsService = statisticsService;
        this.userService = userService;
    }

    @PostMapping("/family/{familyId}")
    public Result<StatisticsVO> getFamilyStatistics(@PathVariable Long familyId,
                                                    @RequestBody StatisticsRequest request,
                                                    HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("currentUserId");
        userService.checkFamilyMember(currentUserId, familyId);
        request.setFamilyId(familyId);
        return Result.success(statisticsService.getStatistics(request, currentUserId));
    }
}
