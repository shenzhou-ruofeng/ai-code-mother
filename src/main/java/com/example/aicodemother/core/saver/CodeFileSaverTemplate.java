package com.example.aicodemother.core.saver;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.example.aicodemother.constant.AppConstant;
import com.example.aicodemother.exception.BusinessException;
import com.example.aicodemother.exception.ErrorCode;
import com.example.aicodemother.model.enums.CodeGenTypeEnum;

import java.io.File;
import java.nio.charset.StandardCharsets;


/**
 * 抽象代码文件保存器-模板方法模式
 * @param <T>
 */
public abstract class CodeFileSaverTemplate<T> {
    private static final String FILE_SAVE_ROOT_DIR = AppConstant.CODE_OUTPUT_ROOT_DIR;

    /**
     * 模板方法：保存代码的标准流程
     * @param codeResult 代码结果对象
     * @param appId 应用ID
     * @return 保存后的文件目录对象
     */
    public final File saveCode(T codeResult,Long appId) {
        //1.验证输入
        validateInput(codeResult);
        //2.构建唯一目录
        String baseDirPath=buildUniqueDir(appId);
        //3.保存文件（具体实现交给子类）
        saveFiles(codeResult,baseDirPath);
        // 4.返回文件目录对象
        return new File(baseDirPath);
    }


    /**
     * 验证输入参数（可由子类覆盖）
     * @param codeResult
     */
    protected void validateInput(T codeResult) {
            if (codeResult == null) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR,"代码结果对象不能为空");
            }
    }

    /**
     * 构建唯一目录路径：tmp/code_output/bizType_雪花ID
     * @param appId 应用ID
     * @return 目录路径
     */
    protected   String buildUniqueDir(Long appId) {
        if(appId==null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"应用ID不能为空");
        }
        String codeType=getCodeType().getValue();
        String uniqueDirName = StrUtil.format("{}_{}", codeType, appId);
        String dirPath = FILE_SAVE_ROOT_DIR + File.separator + uniqueDirName;
        FileUtil.mkdir(dirPath);
        return dirPath;
    }

    /**
     * 保存文件（由子类实现具体保存逻辑）
     * @param codeResult 代码结果对象
     * @param baseDirPath 基础目录路径
     */
    protected  abstract void saveFiles(T codeResult, String baseDirPath);

    /**
     * 获取代码生成类型
     * @return 代码生成类型枚举
     */
    protected abstract CodeGenTypeEnum getCodeType();

    /**
     * 写入单个文件的工具方法
     * @param dirPath 目录路径
     * @param filename 文件名
     * @param content 文件内容
     */
    public final void writeToFile(String dirPath, String filename, String content) {
        if (StrUtil.isNotBlank(content)){
            String filePath = dirPath + File.separator + filename;
            FileUtil.writeString(content, filePath, StandardCharsets.UTF_8);

        }
    }
}
