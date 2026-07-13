package com.example.aicodemother.service;

import com.example.aicodemother.model.dto.app.AppAddRequest;
import com.example.aicodemother.model.dto.app.AppEditRequest;
import com.example.aicodemother.model.dto.app.AppQueryRequest;
import com.example.aicodemother.model.dto.app.AppUpdateRequest;
import com.example.aicodemother.model.entity.App;
import com.example.aicodemother.model.entity.User;
import com.example.aicodemother.model.vo.AppVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 应用 服务层。
 *
 * @author <a href="https://github.com/shenzhou_ruofeng">程序员若风</a>
 * @since yyyy-MM-dd
 */
public interface AppService extends IService<App> {

    /**
     *通过聊天生成应用代码
     *
     * @param appId 应用id
     * @param userMessage 用户提示词
     * @param loginUser 当前登录用户
     */
    Flux<String> chatToGenCode(Long appId, String userMessage, User loginUser);

    /**
     * 创建应用
     * @param appAddRequest
     * @param loginUser
     * @return
     */
    Long createApp(AppAddRequest appAddRequest, User loginUser);

    /**
     * 应用部署
     * @param appId 应用id
     * @param loginUser 当前登录用户
     * @return 可访问的部署地址
     */
    String deployApp(Long appId,User loginUser);

    void generateAppScreenshotAsync(Long appId, String appUrl);

    /**
     * 创建应用
     *
     * @param appAddRequest 应用创建请求
     * @param userId        创建用户id
     * @return 新应用 id
     */
    Long createApp(AppAddRequest appAddRequest, Long userId);

    /**
     * 用户修改自己的应用
     *
     * @param appUpdateRequest 应用更新请求
     * @param userId           当前用户id
     * @return 更新结果
     */
    Boolean updateMyApp(AppUpdateRequest appUpdateRequest, Long userId);

    /**
     * 用户删除自己的应用
     *
     * @param appId  应用id
     * @param userId 当前用户id
     * @return 删除结果
     */
    Boolean deleteMyApp(Long appId, Long userId);

    /**
     * 获取脱敏后的应用信息
     *
     * @param app 应用实体
     * @return 脱敏后的应用信息
     */
    AppVO getAppVO(App app);

    /**
     * 获取脱敏后的应用信息列表
     *
     * @param appList 应用列表
     * @return 脱敏后的应用信息列表
     */
    List<AppVO> getAppVOList(List<App> appList);

    /**
     * 分页查询用户自己的应用（脱敏）
     *
     * @param appQueryRequest 查询请求
     * @param userId          当前用户id
     * @return 分页结果
     */
    Page<AppVO> getMyAppVOPage(AppQueryRequest appQueryRequest, Long userId);

    /**
     * 分页查询精选应用列表（脱敏）
     *
     * @param appQueryRequest 查询请求
     * @return 分页结果
     */
    Page<AppVO> getFeaturedAppVOPage(AppQueryRequest appQueryRequest);

    /**
     * 管理员删除任意应用
     *
     * @param id 应用id
     * @return 删除结果
     */
    Boolean adminDeleteApp(Long id);

    /**
     * 管理员更新任意应用
     *
     * @param appEditRequest 应用编辑请求
     * @return 更新结果
     */
    Boolean adminUpdateApp(AppEditRequest appEditRequest);

    /**
     * 管理员分页查询应用列表
     *
     * @param appQueryRequest 查询请求
     * @return 分页结果
     */
    Page<App> adminPageApps(AppQueryRequest appQueryRequest);

    /**
     * 根据查询条件构造数据查询参数
     *
     * @param appQueryRequest 查询请求
     * @return 查询包装器
     */
    QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest);


}
