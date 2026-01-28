package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.dto.LoginDTO;
import com.library.dto.RegisterDTO;
import com.library.dto.UpdatePasswordDTO;
import com.library.dto.UpdateProfileDTO;
import com.library.vo.LoginVO;
import com.library.vo.UserVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户服务接口
 */
public interface IUserService {
    
    /**
     * 用户登录
     */
    LoginVO login(LoginDTO dto);
    
    /**
     * 用户注册
     */
    void register(RegisterDTO dto);
    
    /**
     * 获取用户信息
     */
    UserVO getProfile(Long userId);
    
    /**
     * 更新用户信息
     */
    void updateProfile(Long userId, UpdateProfileDTO dto);
    
    /**
     * 修改密码
     */
    void updatePassword(Long userId, UpdatePasswordDTO dto);
    
    /**
     * 上传头像
     */
    String uploadAvatar(Long userId, MultipartFile file);
    
    /**
     * 获取用户列表（管理员）
     */
    IPage<UserVO> getUserList(Integer page, Integer size, String keyword);
    
    /**
     * 更新用户状态（管理员）
     */
    void updateUserStatus(Long userId, Integer status);
}

