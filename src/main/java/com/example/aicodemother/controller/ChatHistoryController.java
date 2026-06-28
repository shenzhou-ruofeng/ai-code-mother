package com.example.aicodemother.controller;

import cn.hutool.core.util.StrUtil;
import com.example.aicodemother.annotation.AuthCheck;
import com.example.aicodemother.common.BaseResponse;
import com.example.aicodemother.common.ResultUtils;
import com.example.aicodemother.constant.UserConstant;
import com.example.aicodemother.exception.BusinessException;
import com.example.aicodemother.exception.ErrorCode;
import com.example.aicodemother.exception.ThrowUtils;
import com.example.aicodemother.model.dto.chathistory.ChatHistoryQueryRequest;
import com.example.aicodemother.model.entity.User;
import com.example.aicodemother.model.vo.ChatHistoryVO;
import com.example.aicodemother.service.ChatHistoryService;
import com.example.aicodemother.service.UserService;
import com.mybatisflex.core.paginate.Page;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 对话历史 控制层。
 *
 * @author <a href="https://github.com/shenzhou_ruofeng">程序员若风</a>
 * @since 2026-06-28
 */
@RestController
@RequestMapping("/chatHistory")
@Slf4j
public class ChatHistoryController {

    @Resource
    private ChatHistoryService chatHistoryService;

    @Resource
    private UserService userService;

    // ==================== 用户操作 ====================

    /**
     * 分页查询应用的对话历史
     * 仅应用创建者和管理员可见
     * 支持游标加载更早的历史记录
     *
     * @param chatHistoryQueryRequest 查询请求
     * @param request                 HTTP请求
     * @return 分页结果
     */
    @PostMapping("/app/list/page/vo")
    public BaseResponse<Page<ChatHistoryVO>> listAppChatHistoryByPage(
            @RequestBody ChatHistoryQueryRequest chatHistoryQueryRequest,
            HttpServletRequest request) {
        ThrowUtils.throwIf(chatHistoryQueryRequest == null, ErrorCode.PARAMS_ERROR);

        // 获取当前登录用户
        User loginUser = userService.getLoginUser(request);

        // 限制每页最多 20 条
        long pageSize = chatHistoryQueryRequest.getPageSize();
        ThrowUtils.throwIf(pageSize > 20, ErrorCode.PARAMS_ERROR, "每页最多查询 20 条对话历史");

        // 调用服务查询
        Page<ChatHistoryVO> chatHistoryVOPage = chatHistoryService.getAppChatHistoryPage(chatHistoryQueryRequest, loginUser);

        return ResultUtils.success(chatHistoryVOPage);
    }

    // ==================== 管理员操作 ====================

    /**
     * 管理员分页查询所有应用的对话历史
     * 按时间降序排序，便于内容监管
     *
     * @param chatHistoryQueryRequest 查询请求
     * @return 分页结果
     */
    @PostMapping("/admin/list/page/vo")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ChatHistoryVO>> listChatHistoryByPageByAdmin(
            @RequestBody ChatHistoryQueryRequest chatHistoryQueryRequest) {
        ThrowUtils.throwIf(chatHistoryQueryRequest == null, ErrorCode.PARAMS_ERROR);

        long pageNum = chatHistoryQueryRequest.getPageNum();
        long pageSize = chatHistoryQueryRequest.getPageSize();

        // 调用服务查询
        Page<ChatHistoryVO> chatHistoryVOPage = chatHistoryService.adminPageChatHistory(chatHistoryQueryRequest);

        return ResultUtils.success(chatHistoryVOPage);
    }
}
