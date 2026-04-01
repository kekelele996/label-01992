package com.family.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.family.order.common.BusinessException;
import com.family.order.entity.Dish;
import com.family.order.mapper.DishMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DishService {

    private final DishMapper dishMapper;
    private final UserService userService;

    public List<Dish> getByFamily(Long familyId) {
        return dishMapper.selectList(
                new LambdaQueryWrapper<Dish>()
                        .eq(Dish::getFamilyId, familyId)
                        .orderByAsc(Dish::getCategory)
                        .orderByDesc(Dish::getCreatedAt)
        );
    }

    public List<Dish> getByCategory(Long familyId, String category) {
        if (category == null || category.isBlank()) {
            throw new BusinessException("分类不能为空");
        }
        return dishMapper.selectList(
                new LambdaQueryWrapper<Dish>()
                        .eq(Dish::getFamilyId, familyId)
                        .eq(Dish::getCategory, category)
                        .orderByDesc(Dish::getCreatedAt)
        );
    }

    /** 添加菜品 — 仅主人可操作 */
    public Dish add(Dish dish, Long operatorId) {
        if (dish.getFamilyId() == null) {
            throw new BusinessException("家庭ID不能为空");
        }
        if (dish.getName() == null || dish.getName().isBlank()) {
            throw new BusinessException("菜品名称不能为空");
        }
        userService.checkOwner(operatorId, dish.getFamilyId());

        dishMapper.insert(dish);
        log.info("添加菜品: operatorId={}, familyId={}, dishName={}", operatorId, dish.getFamilyId(), dish.getName());
        return dish;
    }

    /** 更新菜品 — 仅主人可操作 */
    public Dish update(Dish dish, Long operatorId) {
        if (dish.getId() == null) {
            throw new BusinessException("菜品ID不能为空");
        }
        Dish existing = dishMapper.selectById(dish.getId());
        if (existing == null) {
            throw new BusinessException("菜品不存在");
        }
        userService.checkOwner(operatorId, existing.getFamilyId());

        dishMapper.updateById(dish);
        log.info("更新菜品: operatorId={}, dishId={}", operatorId, dish.getId());
        return dishMapper.selectById(dish.getId());
    }

    /** 删除菜品 — 仅主人可操作 */
    public void delete(Long id, Long operatorId) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException("菜品不存在");
        }
        userService.checkOwner(operatorId, dish.getFamilyId());

        dishMapper.deleteById(id);
        log.info("删除菜品: operatorId={}, dishId={}, dishName={}", operatorId, id, dish.getName());
    }

    public Dish getById(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException("菜品不存在");
        }
        return dish;
    }
}
