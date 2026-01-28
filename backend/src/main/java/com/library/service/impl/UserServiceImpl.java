package com.library.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.config.AiConfigProperties;
import com.library.dto.LoginDTO;
import com.library.dto.RegisterDTO;
import com.library.dto.UpdatePasswordDTO;
import com.library.dto.UpdateProfileDTO;
import com.library.entity.AiConfig;
import com.library.entity.User;
import com.library.mapper.AiConfigMapper;
import com.library.mapper.UserMapper;
import com.library.service.IUserService;
import com.library.util.JwtUtil;
import com.library.vo.LoginVO;
import com.library.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${file.upload-path}")
    private String uploadPath;
    @Autowired
    private AiConfigProperties aiConfigProperties;
    @Autowired
    private AiConfigMapper aiConfigMapper;

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() == Constants.USER_STATUS_DISABLED) {
            throw new BusinessException("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserInfo(convertToVO(user));

        return vo;
    }

    @Override
    public void register(RegisterDTO dto) {
        User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));

        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        if (dto.getEmail() != null && !dto.getEmail().isEmpty()) {
            User emailUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getEmail, dto.getEmail()));
            if (emailUser != null) {
                throw new BusinessException("邮箱已被使用");
            }
        }

        if (dto.getPhone() != null && !dto.getPhone().isEmpty()) {
            User phoneUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, dto.getPhone()));
            if (phoneUser != null) {
                throw new BusinessException("手机号已被使用");
            }
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(Constants.ROLE_USER);
        user.setStatus(Constants.USER_STATUS_ENABLED);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);
        AiConfig aiConfig = new AiConfig();
        aiConfig.setUserId(user.getId());
        aiConfig.setApiKey(aiConfigProperties.getApiKey());
        aiConfig.setApiUrl(aiConfigProperties.getApiUrl());
        aiConfig.setModelName(aiConfigProperties.getModelName());
        aiConfig.setMaxTokens(aiConfigProperties.getMaxTokens());
        aiConfig.setTemperature(aiConfigProperties.getTemperature());
        aiConfig.setIsEnabled(1);
        aiConfigMapper.insert(aiConfig);
    }

    @Override
    public UserVO getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToVO(user);
    }

    @Override
    public void updateProfile(Long userId, UpdateProfileDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (dto.getEmail() != null && !dto.getEmail().isEmpty()) {
            User emailUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getEmail, dto.getEmail())
                    .ne(User::getId, userId));
            if (emailUser != null) {
                throw new BusinessException("邮箱已被使用");
            }
        }

        if (dto.getPhone() != null && !dto.getPhone().isEmpty()) {
            User phoneUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, dto.getPhone())
                    .ne(User::getId, userId));
            if (phoneUser != null) {
                throw new BusinessException("手机号已被使用");
            }
        }

        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.updateById(user);
    }

    @Override
    public void updatePassword(Long userId, UpdatePasswordDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!BCrypt.checkpw(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        user.setPassword(BCrypt.hashpw(dto.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.updateById(user);
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));

        if (!extension.matches("\\.(jpg|jpeg|png|gif)")) {
            throw new BusinessException("只支持jpg、jpeg、png、gif格式的图片");
        }

        String filename = UUID.randomUUID().toString() + extension;
        String avatarPath = "avatars/" + filename;

        File dir = new File(uploadPath + "avatars");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            file.transferTo(new File(uploadPath + avatarPath));
        } catch (IOException e) {
            throw new BusinessException("文件上传失败");
        }

        User user = userMapper.selectById(userId);
        user.setAvatar("/uploads/" + avatarPath);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        return user.getAvatar();
    }

    @Override
    public IPage<UserVO> getUserList(Integer page, Integer size, String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword)
                    .or().like(User::getPhone, keyword));
        }

        wrapper.orderByDesc(User::getCreatedAt);
        IPage<User> userPage = userMapper.selectPage(pageParam, wrapper);

        return userPage.convert(this::convertToVO);
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (Constants.ROLE_ADMIN.equals(user.getRole())) {
            throw new BusinessException("不能禁用管理员账号");
        }

        user.setStatus(status);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        return vo;
    }
}

