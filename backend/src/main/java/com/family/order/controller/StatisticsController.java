package com.family.order.controller;

import com.family.order.common.Result;
import com.family.order.dto.StatisticsResponse;
import com.family.order.service.StatisticsService;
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

    @GetMapping("/{familyId}")
    public Result<StatisticsResponse> getStatistics(
            @PathVariable Long familyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        statisticsService.checkOwnerAndFamilyMember(currentUserId, familyId);
        return Result.success(statisticsService.getStatistics(familyId, startDate, endDate));
    }
}
