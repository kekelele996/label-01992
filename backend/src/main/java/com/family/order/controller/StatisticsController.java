package com.family.order.controller;

import com.family.order.common.Result;
import com.family.order.dto.StatisticsOverviewDTO;
import com.family.order.service.StatisticsService;
import com.family.order.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final UserService userService;

    @GetMapping("/weekly/{familyId}")
    public Result<StatisticsOverviewDTO> getWeeklyStatistics(
            @PathVariable Long familyId,
            HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        return Result.success(statisticsService.getWeeklyStatistics(familyId, operatorId));
    }

    @GetMapping("/monthly/{familyId}")
    public Result<StatisticsOverviewDTO> getMonthlyStatistics(
            @PathVariable Long familyId,
            HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        return Result.success(statisticsService.getMonthlyStatistics(familyId, operatorId));
    }

    @GetMapping("/custom/{familyId}")
    public Result<StatisticsOverviewDTO> getCustomStatistics(
            @PathVariable Long familyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        return Result.success(statisticsService.getStatisticsByDateRange(
                familyId, operatorId, startDate, endDate));
    }

}
