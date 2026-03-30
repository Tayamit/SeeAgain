package xyz.seeagain.seeagainbackend.Service;

import lombok.Data;

/**
 * PlayWright 图片转盲文服务返回结果
 */
@Data
public class PlayWrightResult {
    /**
     * 盲文图片路径
     */
    private String resultImagePath;

    /**
     * 普通文本识别结果
     */
    private String textResult;

    /**
     * 盲文识别结果
     */
    private String brailleResult;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;

    public static PlayWrightResult success(String resultImagePath, String textResult, String brailleResult) {
        PlayWrightResult result = new PlayWrightResult();
        result.success = true;
        result.resultImagePath = resultImagePath;
        result.textResult = textResult;
        result.brailleResult = brailleResult;
        return result;
    }

    public static PlayWrightResult fail(String errorMessage) {
        PlayWrightResult result = new PlayWrightResult();
        result.success = false;
        result.errorMessage = errorMessage;
        return result;
    }
}
