package com.example.aicodemother.core.saver;

import cn.hutool.core.util.StrUtil;
import com.example.aicodemother.ai.model.HtmlCodeResult;
import com.example.aicodemother.exception.BusinessException;
import com.example.aicodemother.exception.ErrorCode;
import com.example.aicodemother.model.enums.CodeGenTypeEnum;

public class HtmlCodeFileSaverTemplate extends CodeFileSaverTemplate<HtmlCodeResult>{
    @Override
    protected CodeGenTypeEnum getCodeType() {
        return CodeGenTypeEnum.HTML;
    }

    @Override
    protected void saveFiles(HtmlCodeResult codeResult, String baseDirPath) {
        writeToFile(baseDirPath, "index.html", codeResult.getHtmlCode());
    }

    /**
     * 验证输入参数
     * @param codeResult
     */
    protected void validateInput(HtmlCodeResult codeResult) {
        super.validateInput(codeResult);
        //HTML代码不能为空
        if(StrUtil.isBlank(codeResult.getHtmlCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "HTML代码不能为空");
        }
    }
}
