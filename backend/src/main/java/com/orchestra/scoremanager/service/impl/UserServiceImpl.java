package com.orchestra.scoremanager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.orchestra.scoremanager.entity.User;
import com.orchestra.scoremanager.mapper.UserMapper;
import com.orchestra.scoremanager.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}
