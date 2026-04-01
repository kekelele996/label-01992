package com.family.order.controller;

import com.family.order.common.Result;
import com.family.order.entity.Dish;
import com.family.order.service.DishService;
import com.family.order.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dish")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;
    private final UserService userService;

    @GetMapping("/list/{familyId}")
    public Result<List<Dish>> getList(@PathVariable Long familyId, HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        userService.checkFamilyMember(currentUserId, familyId);
        return Result.success(dishService.getByFamily(familyId));
    }

    @GetMapping("/category/{familyId}")
    public Result<List<Dish>> getByCategory(@PathVariable Long familyId,
                                            @RequestParam String category,
                                            HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        userService.checkFamilyMember(currentUserId, familyId);
        return Result.success(dishService.getByCategory(familyId, category));
    }

    @PostMapping("/add")
    public Result<Dish> add(@RequestBody Dish dish, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        return Result.success(dishService.add(dish, operatorId));
    }

    @PutMapping("/update")
    public Result<Dish> update(@RequestBody Dish dish, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        return Result.success(dishService.update(dish, operatorId));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long operatorId = (Long) request.getAttribute("currentUserId");
        dishService.delete(id, operatorId);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Dish> getById(@PathVariable Long id, HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        Dish dish = dishService.getById(id);
        userService.checkFamilyMember(currentUserId, dish.getFamilyId());
        return Result.success(dish);
    }
}
