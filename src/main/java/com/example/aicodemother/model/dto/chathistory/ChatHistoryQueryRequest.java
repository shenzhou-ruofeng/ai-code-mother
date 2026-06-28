package com.example.aicodemother.model.dto.chathistory;

import com.example.aicodemother.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 对话历史查询请求
 *
 * @author <a href="https://github.com/shenzhou_ruofeng">程序员若风</a>
 * @since 2026-06-28
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatHistoryQueryRequest extends PageRequest implements Serializable {

    /**
     * 应用id
     */
    private Long appId;

    /**
     * 消息类型（user/ai/error）
     */
    private String messageType;

    /**
     * 创建用户id
     */
    private Long userId;

    /**
     * 游标：用于加载更早的历史记录（localCreateTime）
     * 用于分页查询，获取早于此时间的记录
     */
    private LocalDateTime localCreateTime;

    private static final long serialVersionUID = 1L;
}
