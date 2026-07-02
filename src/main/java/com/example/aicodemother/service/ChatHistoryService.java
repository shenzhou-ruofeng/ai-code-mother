package com.example.aicodemother.service;

import com.example.aicodemother.model.dto.chathistory.ChatHistoryQueryRequest;
import com.example.aicodemother.model.entity.ChatHistory;
import com.example.aicodemother.model.entity.User;
import com.example.aicodemother.model.vo.ChatHistoryVO;
import com.mybatisflex.core.paginate.Page;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;

import java.util.List;

/**
 * 对话历史 服务层。
 *
 * @author <a href="https://github.com/shenzhou_ruofeng">程序员若风</a>
 * @since 2026-06-28
 */
public interface ChatHistoryService extends IService<ChatHistory> {

    /**
     * 保存用户消息
     *
     * @param appId   应用id
     * @param userId  用户id
     * @param message 消息内容
     * @param value
     * @return 保存的对话历史id
     */
    Long saveUserMessage(Long appId, Long userId, String message, String value);

    /**
     * 保存 AI 消息
     *
     * @param appId   应用id
     * @param userId  用户id
     * @param message 消息内容
     * @param value
     * @return 保存的对话历史id
     */
    Long saveAiMessage(Long appId, Long userId, String message, String value);

    /**
     * 保存错误消息
     *
     * @param appId     应用id
     * @param userId    用户id
     * @param errorMsg  错误信息
     * @return 保存的对话历史id
     */
    Long saveErrorMessage(Long appId, Long userId, String errorMsg);

    /**
     * 分页查询应用的对话历史（支持游标加载）
     * 仅应用创建者和管理员可见
     *
     * @param chatHistoryQueryRequest 查询请求
     * @param loginUser               当前登录用户
     * @return 分页结果
     */
    Page<ChatHistoryVO> getAppChatHistoryPage(ChatHistoryQueryRequest chatHistoryQueryRequest, User loginUser);

    /**
     * 根据应用id删除对话历史
     *
     * @param appId 应用id
     * @return 删除结果
     */
    boolean delectByAppID(Long appId);


    /**
     * 管理员分页查询所有应用的对话历史
     *
     * @param chatHistoryQueryRequest 查询请求
     * @return 分页结果
     */
    Page<ChatHistoryVO> adminPageChatHistory(ChatHistoryQueryRequest chatHistoryQueryRequest);

    /**
     * 根据应用id删除对话历史
     *
     * @param appId 应用id
     * @return 删除结果
     */
    Boolean deleteByAppId(Long appId);

    /**
     * 获取脱敏后的对话历史
     *
     * @param chatHistory 对话历史实体
     * @return 脱敏后的对话历史
     */
    ChatHistoryVO getChatHistoryVO(ChatHistory chatHistory);

    /**
     * 获取脱敏后的对话历史列表
     *
     * @param chatHistoryList 对话历史列表
     * @return 脱敏后的对话历史列表
     */
    List<ChatHistoryVO> getChatHistoryVOList(List<ChatHistory> chatHistoryList);

    /**
     * 获取脱敏后的对话历史列表
     *
     * @param appId
     * @param chatMemory
     * @param maxCount
     * @return 加载成功的条数
     */
    int loadChatHisdtoryToMemory(Long appId, MessageWindowChatMemory chatMemory, int maxCount);

    /**
     * 根据查询条件构造查询包装器
     *
     * @param chatHistoryQueryRequest 查询请求
     * @return 查询包装器
     */
    QueryWrapper getQueryWrapper(ChatHistoryQueryRequest chatHistoryQueryRequest);
}
