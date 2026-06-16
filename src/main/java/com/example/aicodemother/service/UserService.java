package com.example.aicodemother.service;

import com.example.aicodemother.model.dto.user.UserQueryRequest;
import com.example.aicodemother.model.entity.User;
import com.example.aicodemother.model.vo.LoginUserVO;
import com.example.aicodemother.model.vo.UserVO;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * 用户 服务层。
 *
 * @author <a href="https://github.com/shenzhou_ruofeng">程序员若风</a>
 * @since yyyy-MM-dd
 */
public interface UserService extends IService<User> {
    /**
     * 用户注册
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @return 新用户 id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword);

    /**
     * 获取加密后的密码
     *
     * @param userPassword 用户密码
     * @return 加密后的密码
     */
    String getEncryptPassword(String userPassword);

    /**
     * 获取脱敏的以登录用户信息
     *
     */
    LoginUserVO getLoginUserVO(User user);
    /**
     * 用户登录接口方法
     * 该方法用于处理用户登录请求，验证用户账户和密码，并返回脱敏后的用户信息

 *
     * @param userAccount  用户账户，用于标识用户的唯一账号
     * @param userPassword 用户密码，用于验证用户身份的密文
     * @param request      请求对象
     * @return 脱敏的以登录用户信息
     */
    LoginUserVO userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**获取当前登录用户信息
     *
     * @param request 请求对象
     * @return 当前登录用户信息
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 获取当前登录用户脱敏信息
     * @param user 当前登录用户信息
     * @return 当前登录用户脱敏信息
     *
     */
    UserVO getUserVO(User user);

    /**
     * 获取多个脱敏后的用户信息
     * @param userList 用户列表
     * @return 当前登录用户脱敏信息
     *
     */
    List<UserVO> getUserVOList(List<User> userList);

    /**
     *根据查询条件构造数据查询参数
     */
    QueryWrapper getQueryWrapper(UserQueryRequest userQueryRequest);

    /**
     * 用户注销接口方法
     * 该方法用于处理用户注销请求，清除用户的登录状态
     *
     * @param request 请求对象
     * @return 注销结果，成功返回 true，失败返回 false
     */
    boolean userLogout(HttpServletRequest request);


}
