package com.example.aicodemother.ai;

import com.example.aicodemother.ai.model.HtmlCodeResult;
import com.example.aicodemother.ai.model.MultiFileCodeResult;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AiCodeGeneratorServiceTest {

    @Resource
    private AiCodeGeneratorService aiCodeGeneratorService;

    @Test
    void generateHtmlCode() {
        HtmlCodeResult result   =aiCodeGeneratorService.generateHtmlCode(1,"做个程序员若风的个人博客网站，包含首页、关于我、博客列表和联系方式四个页面");
        Assertions.assertNotNull(result);
    }

    @Test
    void generateMultiFileCode() {
        MultiFileCodeResult result   =aiCodeGeneratorService.generateMultiFileCode("做个程序员若风的个人博客网站，包含首页、关于我、博客列表和联系方式四个页面，要求生成多文件代码");
        Assertions.assertNotNull(result);
    }

    @Test
    void testChatMemory() {
        HtmlCodeResult result   =aiCodeGeneratorService.generateHtmlCode("做个程序员若风的个人博客网站，包含首页、关于我、博客列表和联系方式四个页面");
        Assertions.assertNotNull(result);
        result   =aiCodeGeneratorService.generateHtmlCode("不要生成网站，告诉我你刚刚做了什么");
        Assertions.assertNotNull(result);
        result   =aiCodeGeneratorService.generateHtmlCode("做个程序员装机工具网站，总代码量不超过20行");
        Assertions.assertNotNull(result);
        result   =aiCodeGeneratorService.generateHtmlCode("不要生成网站，告诉我你做了什么");
        Assertions.assertNotNull(result);
    }
}