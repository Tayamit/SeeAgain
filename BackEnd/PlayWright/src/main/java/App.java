import com.microsoft.playwright.*;

import java.nio.file.Paths;

public class App {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(
//                    new BrowserType.LaunchOptions()
//                    .setHeadless(false)     //无头模式
//                    .setSlowMo(1000)        //设置操作延迟
            );
            Page page = browser.newPage();
            page.navigate("https://angelina-reader.ru/");
            //"我同意"
            Locator locator = page.locator("body > div.site-wrapper > div.site-wrapper__top > div > main > div.site-block.load-block > div:nth-child(8) > div:nth-child(1) > label");
            locator.click();
            //"上传文件"
            locator = page.locator("#image_loadphoto_pc > label > div");
            locator.click();
            System.out.println(page.title());
            //"继续"
            locator = page.locator("#confirm_ok");
            locator.click();
            locator = page.locator("//*[@id=\"file-input_load\"]");
            locator.setInputFiles(Paths.get("test.png"));
            locator = page.locator("body > div.site-wrapper > div.site-wrapper__top > div.site-content.site-content_result_1and2.container > div.site-content__col.site-content__col_fline > div > img");
            locator.screenshot(new Locator.ScreenshotOptions().setPath(Paths.get("result.png")));
            locator = page.locator("body > div.site-wrapper > div.site-wrapper__top > div.site-content.site-content_result_1and2.container > div.site-content__col.site-content__col_tline > div > div:nth-child(1) > div > div > tt");
            String translate = locator.innerText();
            System.out.println(translate);
            locator = page.locator("body > div.site-wrapper > div.site-wrapper__top > div.site-content.site-content_result_1and2.container > div.site-content__col.site-content__col_tline > div > div:nth-child(2) > div > div > tt");
            String translateBraille  = locator.innerText();
            System.out.println(translateBraille);
        }
    }
}