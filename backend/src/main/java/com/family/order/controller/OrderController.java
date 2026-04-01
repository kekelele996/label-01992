package com.family.order.controller;

import com.family.order.common.Result;
import com.family.order.dto.OrderCreateRequest;
import com.family.order.entity.OrderItem;
import com.family.order.entity.OrderRecord;
import com.family.order.service.OrderService;
import com.family.order.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    @PostMapping("/create")
    public Result<OrderRecord> create(@Valid @RequestBody OrderCreateRequest req,
                                      HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        userService.checkFamilyMember(currentUserId, req.getFamilyId());
        return Result.success(orderService.createOrder(
                req.getFamilyId(), currentUserId, req.getMealDate(),
                req.getMealType(), req.getDishIds()));
    }

    @GetMapping("/list/{familyId}")
    public Result<List<OrderRecord>> getList(
            @PathVariable Long familyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        userService.checkFamilyMember(currentUserId, familyId);
        return Result.success(orderService.getByFamilyAndDate(familyId, date));
    }

    @GetMapping("/items/{orderId}")
    public Result<List<OrderItem>> getItems(@PathVariable Long orderId,
                                            HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        orderService.checkOrderFamilyMember(orderId, currentUserId);
        return Result.success(orderService.getOrderItems(orderId));
    }

    @GetMapping("/today/{familyId}")
    public Result<Map<String, Object>> getTodayOrders(@PathVariable Long familyId,
                                                       HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        userService.checkFamilyMember(currentUserId, familyId);
        return Result.success(orderService.getTodayOrders(familyId));
    }

    @PutMapping("/status/{orderId}")
    public Result<Void> updateStatus(@PathVariable Long orderId,
                                     @RequestParam Integer status,
                                     HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        orderService.checkOrderFamilyMember(orderId, operatorId);
        orderService.updateStatus(orderId, status, operatorId);
        return Result.success();
    }

}
