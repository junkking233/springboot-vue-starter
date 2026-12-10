package com.fullstack.starter.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fullstack.starter.dto.UserQuery;
import com.fullstack.starter.entity.User;
import com.fullstack.starter.exception.BusinessException;
import com.fullstack.starter.mapper.UserMapper;
import com.fullstack.starter.service.UserService;
import com.fullstack.starter.util.PasswordUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    private final PasswordUtils passwordUtils;

    public UserServiceImpl(UserMapper userMapper, PasswordUtils passwordUtils) {
        this.userMapper = userMapper;
        this.passwordUtils = passwordUtils;
    }

    @Override
    public IPage<User> page(UserQuery query) {
        long pageNum = query.getPage() == null ? 1 : query.getPage();
        long pageSize = query.getPageSize() == null ? 10 : query.getPageSize();
        Page<User> page = new Page<>(pageNum, pageSize);
        return userMapper.selectByCondition(page, query);
    }

    @Override
    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    @Override
    public User create(User user) {
        prepareForCreate(user);
        userMapper.insert(user);
        return user;
    }

    @Override
    public User update(Long id, User user) {
        if (userMapper.selectById(id) == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setId(id);
        prepareForUpdate(user);
        int updated = userMapper.updateById(user);
        if (updated == 0) {
            throw new BusinessException(404, "用户不存在");
        }
        return userMapper.selectById(id);
    }

    @Override
    public void delete(Long id) {
        int deleted = userMapper.deleteById(id);
        if (deleted == 0) {
            throw new BusinessException(404, "用户不存在");
        }
    }

    @Override
    public void banUser(Long id) {
        if (userMapper.selectById(id) == null) {
            throw new BusinessException(404, "用户不存在");
        }
        User update = new User();
        update.setId(id);
        update.setStatus("banned");
        userMapper.updateById(update);
    }

    @Override
    public void unbanUser(Long id) {
        if (userMapper.selectById(id) == null) {
            throw new BusinessException(404, "用户不存在");
        }
        User update = new User();
        update.setId(id);
        update.setStatus("active");
        userMapper.updateById(update);
    }

    private void prepareForCreate(User user) {
        prepareBaseFields(user);
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordUtils.encryptIfNeeded(user.getPassword()));
        } else {
            user.setPassword(passwordUtils.encrypt("123456"));
        }
    }

    private void prepareForUpdate(User user) {
        prepareBaseFields(user);
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordUtils.encryptIfNeeded(user.getPassword()));
        } else {
            user.setPassword(null);
        }
    }

    private void prepareBaseFields(User user) {
        if (!StringUtils.hasText(user.getRole())) {
            user.setRole("USER");
        }
        if (!StringUtils.hasText(user.getStatus())) {
            user.setStatus("active");
        }
    }
}
