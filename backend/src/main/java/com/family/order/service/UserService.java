package com.family.order.service;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.family.order.common.BusinessException;
import com.family.order.common.ForbiddenException;
import com.family.order.entity.Family;
import com.family.order.entity.User;
import com.family.order.mapper.FamilyMapper;
import com.family.order.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final FamilyMapper familyMapper;

    public User login(String phone) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
        );
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setNickname("用户" + phone.substring(7));
            user.setRole(0);
            user.setFamilyId(0L);
            userMapper.insert(user);
            log.info("新用户注册: phone={}, userId={}", phone, user.getId());
        } else {
            log.info("用户登录: phone={}, userId={}", phone, user.getId());
        }
        return user;
    }

    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    public User update(User user) {
        if (user.getId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        User existing = userMapper.selectById(user.getId());
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        userMapper.updateById(user);
        log.info("用户信息更新: userId={}", user.getId());
        return userMapper.selectById(user.getId());
    }

    @Transactional
    public Family createFamily(Long userId, String familyName) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getFamilyId() != null && user.getFamilyId() > 0) {
            throw new BusinessException("您已加入家庭，不能重复创建");
        }

        Family family = new Family();
        family.setName(familyName);
        family.setOwnerId(userId);
        family.setInviteCode(RandomUtil.randomString(6).toUpperCase());
        familyMapper.insert(family);

        user.setFamilyId(family.getId());
        user.setRole(1);
        userMapper.updateById(user);

        log.info("创建家庭: userId={}, familyId={}, familyName={}", userId, family.getId(), familyName);
        return family;
    }

    @Transactional
    public Family joinFamily(Long userId, String inviteCode) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getFamilyId() != null && user.getFamilyId() > 0) {
            throw new BusinessException("您已加入家庭，请先退出当前家庭");
        }

        Family family = familyMapper.selectOne(
                new LambdaQueryWrapper<Family>().eq(Family::getInviteCode, inviteCode)
        );
        if (family == null) {
            throw new BusinessException("邀请码无效");
        }

        user.setFamilyId(family.getId());
        user.setRole(0);
        userMapper.updateById(user);

        log.info("加入家庭: userId={}, familyId={}, inviteCode={}", userId, family.getId(), inviteCode);
        return family;
    }

    public Family getFamilyByUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || user.getFamilyId() == null || user.getFamilyId() == 0) {
            return null;
        }
        return familyMapper.selectById(user.getFamilyId());
    }

    public List<User> getFamilyMembers(Long familyId) {
        return userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getFamilyId, familyId)
        );
    }

    /**
     * 校验两个用户是否为同一人或同家庭成员
     */
    public void checkSameFamily(Long currentUserId, Long targetUserId) {
        if (currentUserId.equals(targetUserId)) {
            return;
        }
        User current = userMapper.selectById(currentUserId);
        User target = userMapper.selectById(targetUserId);
        if (current == null || target == null) {
            throw new BusinessException("用户不存在");
        }
        if (current.getFamilyId() == null || current.getFamilyId() == 0
                || !current.getFamilyId().equals(target.getFamilyId())) {
            throw new ForbiddenException("无权访问该用户信息");
        }
    }

    /**
     * 校验用户是否为指定家庭的主人
     */
    public void checkOwner(Long userId, Long familyId) {
        Family family = familyMapper.selectById(familyId);
        if (family == null) {
            throw new BusinessException("家庭不存在");
        }
        if (!family.getOwnerId().equals(userId)) {
            throw new com.family.order.common.ForbiddenException();
        }
    }

    /**
     * 校验用户是否属于指定家庭
     */
    public void checkFamilyMember(Long userId, Long familyId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!familyId.equals(user.getFamilyId())) {
            throw new com.family.order.common.ForbiddenException("您不属于该家庭");
        }
    }
}
