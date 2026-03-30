package xyz.seeagain.seeagainbackend.Service.Impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import xyz.seeagain.seeagainbackend.Service.PlayWrightResult;
import xyz.seeagain.seeagainbackend.Service.PlayWrightService;

import java.nio.file.Paths;

/**
 * PlayWright 图片转盲文服务实现类
 */
@Service
@Slf4j
public class PlayWrightServiceImpl implements PlayWrightService {

    @Override
    public PlayWrightResult processImage(String imagePath, String resultImagePath) {
        log.info("开始处理图片: {}", imagePath);
        log.info("结果图片保存路径: {}", resultImagePath);

        try (com.microsoft.playwright.Playwright playwright = com.microsoft.playwright.Playwright.create()) {
            com.microsoft.playwright.Browser browser = playwright.chromium().launch();
            com.microsoft.playwright.Page page = browser.newPage();

            // 1. 访问目标网站
            page.navigate("https://angelina-reader.ru/");

            // 2. 点击"我同意"按钮
            com.microsoft.playwright.Locator agreeBtn = page.locator(
                    "body > div.site-wrapper > div.site-wrapper__top > div > main > div.site-block.load-block > div:nth-child(8) > div:nth-child(1) > label"
            );
            agreeBtn.click();
            log.info("已点击同意按钮");

            // 3. 点击"上传文件"按钮
            com.microsoft.playwright.Locator uploadBtn = page.locator("#image_loadphoto_pc > label > div");
            uploadBtn.click();
            log.info("已点击上传按钮");

            // 4. 点击"继续"按钮
            com.microsoft.playwright.Locator confirmBtn = page.locator("#confirm_ok");
            confirmBtn.click();
            log.info("已点击继续按钮");

            // 5. 通过文件输入框上传图片
            com.microsoft.playwright.Locator fileInput = page.locator("//*[@id=\"file-input_load\"]");
            fileInput.setInputFiles(Paths.get(imagePath));
            log.info("已上传图片: {}", imagePath);

            // 6. 等待页面加载完成后截图
            Thread.sleep(2000);

            // 7. 截取盲文图片
            com.microsoft.playwright.Locator imageLocator = page.locator(
                    "body > div.site-wrapper > div.site-wrapper__top > div.site-content.site-content_result_1and2.container > div.site-content__col.site-content__col_fline > div > img"
            );
            imageLocator.screenshot(new com.microsoft.playwright.Locator.ScreenshotOptions().setPath(Paths.get(resultImagePath)));
            log.info("已保存结果图片: {}", resultImagePath);

            // 8. 提取普通文本
            com.microsoft.playwright.Locator textLocator = page.locator(
                    "body > div.site-wrapper > div.site-wrapper__top > div.site-content.site-content_result_1and2.container > div.site-content__col.site-content__col_tline > div > div:nth-child(1) > div > div > tt"
            );
            String textResult = textLocator.innerText();
            log.info("提取到文本: {}", textResult);

            // 9. 提取盲文文本
            com.microsoft.playwright.Locator brailleLocator = page.locator(
                    "body > div.site-wrapper > div.site-wrapper__top > div.site-content.site-content_result_1and2.container > div.site-content__col.site-content__col_tline > div > div:nth-child(2) > div > div > tt"
            );
            String brailleResult = brailleLocator.innerText();
            log.info("提取到盲文: {}", brailleResult);

            browser.close();

            return PlayWrightResult.success(resultImagePath, textResult, brailleResult);

        } catch (Exception e) {
            log.error("图片处理失败: {}", e.getMessage(), e);
            return PlayWrightResult.fail("图片处理失败: " + e.getMessage());
        }
    }
}
