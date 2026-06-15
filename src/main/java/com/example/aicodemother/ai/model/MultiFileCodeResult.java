package com.example.aicodemother.ai.model;

import dev.langchain4j.model.output.structured.Description;
import lombok.Data;
/**
 * AI生成的多文件代码结果
 */
@Data
@Description("生成多文件代码的结果，包含HTML、CSS和JS代码")
public class MultiFileCodeResult {
    /**
     * HYML代码
     */
    @Description("生成的HTML代码")
    private String htmlCode;
    /**
     * CSS代码
     */
    @Description("生成的CSS代码")
    private String cssCode;
    /**
     * JS代码
     */
    @Description("生成的JS代码")
    private String jsCode;
    /**
     * 描述
     */
    @Description("生成的代码描述")
    private String description;
}
