package com.xiay.blog.admin.service;

import com.xiay.blog.admin.model.vo.user.UpdateAdminUserPasswordReqVO;
import com.xiay.blog.common.utils.Response;

/**
 * @version 1.0
 * @Author xiay
 * @Date 2024/9/1 16:06
 * @Description
 */
public interface AdminUserService {
    /**
     * 修改密码
     * @param updateAdminUserPasswordReqVO
     * @return
     */
    Response updatePassword(UpdateAdminUserPasswordReqVO updateAdminUserPasswordReqVO);

    /**
     * 获取当前登录用户信息
     * @return
     */
    Response findUserInfo();
}
