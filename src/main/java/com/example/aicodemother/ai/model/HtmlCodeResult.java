package com.example.aicodemother.ai.model;


import dev.langchain4j.model.output.structured.Description;
import lombok.Data;

/**
 * AI生成的HTML代码结果
 */
@Data
@Description("生成HTML代码文件的结果")
public class HtmlCodeResult {
    /**
     * 生成的HTML代码
     */
    @Description("生成的HTML代码")
    private String htmlCode;
    /**
     * 代码描述
     */
    @Description("代码描述")
    private String description;

}
