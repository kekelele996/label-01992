package com.family.order.service;

import com.family.order.common.BusinessException;
import com.family.order.entity.Dish;
import com.family.order.entity.WishDish;
import com.family.order.mapper.DishMapper;
import com.family.order.mapper.WishDishMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WishDishService {

    private final WishDishMapper wishDishMapper;
    private final DishMapper dishMapper;
    private final UserService userService;

    public WishDish submit(WishDish wishDish) {
        if (wishDish.getFamilyId() == null || wishDish.getUserId() == null) {
            throw new BusinessException("家庭ID和用户ID不能为空");
        }
        if (wishDish.getName() == null || wishDish.getName().isBlank()) {
            throw new BusinessException("菜品名称不能为空");
        }
        // 校验用户属于该家庭
        userService.checkFamilyMember(wishDish.getUserId(), wishDish.getFamilyId());

        wishDish.setStatus(0);
        wishDishMapper.insert(wishDish);
        log.info("提交心愿菜品: userId={}, familyId={}, dishName={}", wishDish.getUserId(), wishDish.getFamilyId(), wishDish.getName());
        return wishDish;
    }

    public List<WishDish> getByFamily(Long familyId) {
        return wishDishMapper.selectByFamilyWithUser(familyId);
    }

    /** 审批心愿菜品 — 仅主人可操作 */
    @Transactional
    public Dish approve(Long wishId, String category, Long operatorId) {
        WishDish wish = wishDishMapper.selectById(wishId);
        if (wish == null) {
            throw new BusinessException("心愿不存在");
        }
        if (wish.getStatus() != 0) {
            throw new BusinessException("该心愿已被处理");
        }
        userService.checkOwner(operatorId, wish.getFamilyId());

        Dish dish = new Dish();
        dish.setFamilyId(wish.getFamilyId());
        dish.setName(wish.getName());
        dish.setCategory(category != null && !category.isBlank() ? category : "家常菜");
        dish.setDescription("来自家人的心愿");
        dishMapper.insert(dish);

        wish.setStatus(1);
        wishDishMapper.updateById(wish);

        log.info("审批通过心愿菜品: operatorId={}, wishId={}, dishName={}, newDishId={}", operatorId, wishId, wish.getName(), dish.getId());
        return dish;
    }

    /** 拒绝心愿菜品 — 仅主人可操作 */
    public void reject(Long wishId, Long operatorId) {
        WishDish wish = wishDishMapper.selectById(wishId);
        if (wish == null) {
            throw new BusinessException("心愿不存在");
        }
        if (wish.getStatus() != 0) {
            throw new BusinessException("该心愿已被处理");
        }
        userService.checkOwner(operatorId, wish.getFamilyId());

        wish.setStatus(2);
        wishDishMapper.updateById(wish);
        log.info("拒绝心愿菜品: operatorId={}, wishId={}, dishName={}", operatorId, wishId, wish.getName());
    }

    public void delete(Long id, Long operatorId) {
        WishDish wish = wishDishMapper.selectById(id);
        if (wish == null) {
            throw new BusinessException("心愿不存在");
        }
        // 本人可删除自己的心愿，主人可删除任意心愿
        if (!wish.getUserId().equals(operatorId)) {
            userService.checkOwner(operatorId, wish.getFamilyId());
        }
        wishDishMapper.deleteById(id);
        log.info("删除心愿菜品: operatorId={}, wishId={}", operatorId, id);
    }
}
