package com.family.order.controller;

import com.family.order.common.Result;
import com.family.order.common.TokenUtil;
import com.family.order.dto.FamilyCreateRequest;
import com.family.order.dto.FamilyJoinRequest;
import com.family.order.dto.LoginRequest;
import com.family.order.entity.Family;
import com.family.order.entity.User;
import com.family.order.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest req) {
        User user = userService.login(req.getPhone());
        Family family = userService.getFamilyByUser(user.getId());
        String token = TokenUtil.generate(user.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("family", family);
        data.put("token", token);

        return Result.success(data);
    }

    @GetMapping("/{id}")
    public Result<User> getUser(@PathVariable Long id, HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        userService.checkSameFamily(currentUserId, id);
        return Result.success(userService.getById(id));
    }

    @PutMapping("/update")
    public Result<User> updateUser(@RequestBody User user, HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        user.setId(currentUserId);
        return Result.success(userService.update(user));
    }

    @PostMapping("/family/create")
    public Result<Family> createFamily(@Valid @RequestBody FamilyCreateRequest req,
                                       HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        return Result.success(userService.createFamily(currentUserId, req.getFamilyName()));
    }

    @PostMapping("/family/join")
    public Result<Family> joinFamily(@Valid @RequestBody FamilyJoinRequest req,
                                     HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        return Result.success(userService.joinFamily(currentUserId, req.getInviteCode()));
    }

    @GetMapping("/family/{userId}")
    public Result<Map<String, Object>> getFamilyInfo(@PathVariable Long userId,
                                                      HttpServletRequest request) {
        Long currentUserId = (Long) request.getAttribute("currentUserId");
        userService.checkSameFamily(currentUserId, userId);

        Family family = userService.getFamilyByUser(userId);
        if (family == null) {
            return Result.success(null);
        }

        List<User> members = userService.getFamilyMembers(family.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("family", family);
        data.put("members", members);

        return Result.success(data);
    }
}
