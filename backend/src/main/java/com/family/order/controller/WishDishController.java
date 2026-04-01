package com.family.order.controller;

import com.family.order.common.Result;
import com.family.order.dto.WishDishSubmitRequest;
import com.family.order.entity.Dish;
import com.family.order.entity.WishDish;
import com.family.order.service.UserService;
import com.family.order.service.WishDishService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wish")
@RequiredArgsConstructor
public class WishDishController {

    private final WishDishService wishDishService;
    private final UserService userService;

    @PostMapping("/submit")
    public Result<WishDish> submit(@Valid @RequestBody WishDishSubmitRequest req,
                                   HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        WishDish wishDish = new WishDish();
        wishDish.setFamilyId(req.getFamilyId());
        wishDish.setUserId(currentUserId);
        wishDish.setName(req.getName());
        wishDish.setReason(req.getReason());
        return Result.success(wishDishService.submit(wishDish));
    }

    @GetMapping("/list/{familyId}")
    public Result<List<WishDish>> getList(@PathVariable Long familyId, HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        userService.checkFamilyMember(currentUserId, familyId);
        return Result.success(wishDishService.getByFamily(familyId));
    }

    @PostMapping("/approve/{wishId}")
    public Result<Dish> approve(@PathVariable Long wishId,
                                @RequestBody(required = false) Map<String, String> params,
                                HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        String category = params != null ? params.get("category") : null;
        return Result.success(wishDishService.approve(wishId, category, operatorId));
    }

    @PostMapping("/reject/{wishId}")
    public Result<Void> reject(@PathVariable Long wishId, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        wishDishService.reject(wishId, operatorId);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        wishDishService.delete(id, operatorId);
        return Result.success();
    }
}
