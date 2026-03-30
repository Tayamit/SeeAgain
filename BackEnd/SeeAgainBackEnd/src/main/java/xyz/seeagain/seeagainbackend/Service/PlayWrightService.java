package xyz.seeagain.seeagainbackend.Service;

/**
 * PlayWright 图片转盲文服务接口
 */
public interface PlayWrightService {

    /**
     * 处理图片，转换为盲文
     *
     * @param imagePath 要处理的图片路径（服务器本地完整路径）
     * @param resultImagePath 结果图片保存路径（服务器本地完整路径）
     * @return 处理结果
     */
    PlayWrightResult processImage(String imagePath, String resultImagePath);
}
