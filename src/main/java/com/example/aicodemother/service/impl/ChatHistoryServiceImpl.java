package com.example.aicodemother.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.example.aicodemother.constant.AppConstant;
import com.example.aicodemother.constant.UserConstant;
import com.example.aicodemother.exception.BusinessException;
import com.example.aicodemother.exception.ErrorCode;
import com.example.aicodemother.exception.ThrowUtils;
import com.example.aicodemother.mapper.ChatHistoryMapper;
import com.example.aicodemother.model.dto.chathistory.ChatHistoryQueryRequest;
import com.example.aicodemother.model.entity.App;
import com.example.aicodemother.model.entity.ChatHistory;
import com.example.aicodemother.model.entity.User;
import com.example.aicodemother.model.enums.MessageTypeEnum;
import com.example.aicodemother.model.vo.ChatHistoryVO;
import com.example.aicodemother.model.vo.UserVO;
import com.example.aicodemother.service.AppService;
import com.example.aicodemother.service.ChatHistoryService;
import com.example.aicodemother.service.UserService;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.spring.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 对话历史 服务层实现。
 *
 * @author <a href="https://github.com/shenzhou_ruofeng">程序员若风</a>
 * @since 2026-06-28
 */
@Service
@Slf4j
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory> implements ChatHistoryService {

    @Resource
    private UserService userService;

    @Resource
    @Lazy
    private AppService appService;

    @Override
    public Long saveUserMessage(Long appId, Long userId, String message, String value) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用id错误");
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户id错误");
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "消息内容不能为空");

        ChatHistory chatHistory = ChatHistory.builder()
                .appId(appId)
                .userId(userId)
                .message(message)
                .messageType(MessageTypeEnum.USER.getValue())
                .build();

        boolean result = this.save(chatHistory);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "保存用户消息失败");
        return chatHistory.getId();
    }

    @Override
    public Long saveAiMessage(Long appId, Long userId, String message, String value) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用id错误");
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户id错误");
        ThrowUtils.throwIf(StrUtil.isBlank(message), ErrorCode.PARAMS_ERROR, "消息内容不能为空");

        ChatHistory chatHistory = ChatHistory.builder()
                .appId(appId)
                .userId(userId)
                .message(message)
                .messageType(MessageTypeEnum.AI.getValue())
                .build();

        boolean result = this.save(chatHistory);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "保存AI消息失败");
        return chatHistory.getId();
    }

    @Override
    public Long saveErrorMessage(Long appId, Long userId, String errorMsg) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用id错误");
        ThrowUtils.throwIf(userId == null || userId <= 0, ErrorCode.PARAMS_ERROR, "用户id错误");
        ThrowUtils.throwIf(StrUtil.isBlank(errorMsg), ErrorCode.PARAMS_ERROR, "错误信息不能为空");

        ChatHistory chatHistory = ChatHistory.builder()
                .appId(appId)
                .userId(userId)
                .message("AI回复失败：" + errorMsg)
                .messageType(MessageTypeEnum.ERROR.getValue())
                .build();

        boolean result = this.save(chatHistory);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "保存错误消息失败");
        return chatHistory.getId();
    }

    @Override
    public Page<ChatHistoryVO> getAppChatHistoryPage(ChatHistoryQueryRequest chatHistoryQueryRequest, User loginUser) {
        ThrowUtils.throwIf(chatHistoryQueryRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR, "用户未登录");

        Long appId = chatHistoryQueryRequest.getAppId();
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用id错误");

        // 查询应用信息，校验权限
        App app = appService.getById(appId);
        ThrowUtils.throwIf(app == null, ErrorCode.NOT_FOUND_ERROR, "应用不存在");

        // 仅应用创建者和管理员可查看对话历史
        if (!app.getUserId().equals(loginUser.getId())
                && !UserConstant.ADMIN_ROLE.equals(loginUser.getUserRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权限查看该应用的对话历史");
        }

        long pageNum = chatHistoryQueryRequest.getPageNum();
        long pageSize = Math.min(chatHistoryQueryRequest.getPageSize(), AppConstant.MAX_PAGE_SIZE);

        QueryWrapper queryWrapper = getQueryWrapper(chatHistoryQueryRequest);
        // 默认按创建时间降序排序（最新的在前）
        if (StrUtil.isBlank(chatHistoryQueryRequest.getSortField())) {
            queryWrapper.orderBy("createTime", false);
        }

        Page<ChatHistory> chatHistoryPage = this.page(Page.of(pageNum, pageSize), queryWrapper);

        // 数据脱敏
        Page<ChatHistoryVO> chatHistoryVOPage = new Page<>(pageNum, pageSize, chatHistoryPage.getTotalRow());
        List<ChatHistoryVO> chatHistoryVOList = getChatHistoryVOList(chatHistoryPage.getRecords());
        chatHistoryVOPage.setRecords(chatHistoryVOList);

        return chatHistoryVOPage;
    }

    @Override
    public boolean delectByAppID(Long appId) {
        return false;
    }

    @Override
    public Page<ChatHistoryVO> adminPageChatHistory(ChatHistoryQueryRequest chatHistoryQueryRequest) {
        ThrowUtils.throwIf(chatHistoryQueryRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");

        long pageNum = chatHistoryQueryRequest.getPageNum();
        long pageSize = Math.min(chatHistoryQueryRequest.getPageSize(), AppConstant.MAX_PAGE_SIZE);

        QueryWrapper queryWrapper = getQueryWrapper(chatHistoryQueryRequest);
        // 管理员查看所有，默认按创建时间降序
        if (StrUtil.isBlank(chatHistoryQueryRequest.getSortField())) {
            queryWrapper.orderBy("createTime", false);
        }

        Page<ChatHistory> chatHistoryPage = this.page(Page.of(pageNum, pageSize), queryWrapper);

        // 数据脱敏
        Page<ChatHistoryVO> chatHistoryVOPage = new Page<>(pageNum, pageSize, chatHistoryPage.getTotalRow());
        List<ChatHistoryVO> chatHistoryVOList = getChatHistoryVOList(chatHistoryPage.getRecords());
        chatHistoryVOPage.setRecords(chatHistoryVOList);

        return chatHistoryVOPage;
    }

    @Override
    public Boolean deleteByAppId(Long appId) {
        ThrowUtils.throwIf(appId == null || appId <= 0, ErrorCode.PARAMS_ERROR, "应用id错误");

        // 构造删除条件
        QueryWrapper queryWrapper = QueryWrapper.create()
                .eq("appId", appId);

        // 逻辑删除该应用的所有对话历史
        boolean result = this.remove(queryWrapper);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "删除对话历史失败");
        return true;
    }

    @Override
    public ChatHistoryVO getChatHistoryVO(ChatHistory chatHistory) {
        if (chatHistory == null) {
            return null;
        }

        ChatHistoryVO chatHistoryVO = new ChatHistoryVO();
        BeanUtil.copyProperties(chatHistory, chatHistoryVO);

        // 关联查询用户信息
        Long userId = chatHistory.getUserId();
        if (userId != null) {
            User user = userService.getById(userId);
            UserVO userVO = userService.getUserVO(user);
            chatHistoryVO.setUserVO(userVO);
        }

        return chatHistoryVO;
    }

    @Override
    public List<ChatHistoryVO> getChatHistoryVOList(List<ChatHistory> chatHistoryList) {
        if (CollUtil.isEmpty(chatHistoryList)) {
            return new ArrayList<>();
        }

        // 批量获取用户信息，避免 N+1 查询问题
        Set<Long> userIds = chatHistoryList.stream()
                .map(ChatHistory::getUserId)
                .collect(Collectors.toSet());

        Map<Long, UserVO> userVOMap = userService.listByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, userService::getUserVO));

        return chatHistoryList.stream().map(chatHistory -> {
            ChatHistoryVO chatHistoryVO = getChatHistoryVO(chatHistory);
            UserVO userVO = userVOMap.get(chatHistory.getUserId());
            chatHistoryVO.setUserVO(userVO);
            return chatHistoryVO;
        }).collect(Collectors.toList());
    }

    @Override
    public QueryWrapper getQueryWrapper(ChatHistoryQueryRequest chatHistoryQueryRequest) {
        if (chatHistoryQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }

        Long appId = chatHistoryQueryRequest.getAppId();
        String messageType = chatHistoryQueryRequest.getMessageType();
        Long userId = chatHistoryQueryRequest.getUserId();
        String cursorTime = String.valueOf(chatHistoryQueryRequest.getLocalCreateTime());
        String sortField = chatHistoryQueryRequest.getSortField();
        String sortOrder = chatHistoryQueryRequest.getSortOrder();

        QueryWrapper queryWrapper = QueryWrapper.create()
                .eq("appId", appId)
                .eq("messageType", messageType)
                .eq("userId", userId);

        // 游标查询：加载更早的历史记录（createTime 小于游标时间）
        if (StrUtil.isNotBlank(cursorTime)) {
            try {
                LocalDateTime cursor = LocalDateTime.parse(cursorTime);
                queryWrapper.lt("createTime", cursor);
            } catch (Exception e) {
                log.error("游标时间解析失败: {}", cursorTime, e);
            }
        }

        // 排序
        if (StrUtil.isNotBlank(sortField) ) {
            queryWrapper.orderBy(sortField, "ascend".equals(sortOrder));
        }else {
            queryWrapper.orderBy("createTime", false);
        }
        return queryWrapper;
    }
}
