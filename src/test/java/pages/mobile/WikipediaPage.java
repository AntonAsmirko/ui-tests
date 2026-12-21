package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

public class WikipediaPage {
    private static final By FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By SEARCH_CARD = id("search_card");
    private static final By INPUT = id("search_src_text");
    private static final By CLEAR = id("search_close_btn");
    private static final By HEADING = By.xpath("//android.webkit.WebView//android.view.View[@heading='true']");
    private static final By PERCENT = id("text_size_percent");

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaPage(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    private static By id(String name) {
        return AppiumBy.id("org.wikipedia:id/" + name);
    }

    private static By text(String value) {
        return By.xpath("//android.widget.TextView[@text='" + value + "']");
    }

    private void tap(By locator) {
        wait.until(elementToBeClickable(locator)).click();
    }

    private WebElement visible(By locator) {
        return wait.until(visibilityOfElementLocated(locator));
    }

    public void openSearchOnFirstLaunch() {
        // На первых трёх экранах одинаковая стрелка. Ждём смены страницы перед следующим нажатием.
        tap(FORWARD);
        visible(text("Data & Privacy"));
        tap(FORWARD);
        visible(text("Add or edit your languages"));
        tap(FORWARD);
        tap(text("Skip"));
        tap(text("Search"));
        tap(AppiumBy.accessibilityId("Close"));
        tap(SEARCH_CARD);
        visible(INPUT);
    }

    public void search(String query) {
        visible(INPUT).sendKeys(query);
    }

    public String query() {
        return visible(INPUT).getText();
    }

    public void clearSearch() {
        tap(CLEAR);
        wait.until(invisibilityOfElementLocated(CLEAR));
    }

    public String result(String title) {
        return visible(text(title)).getText();
    }

    public void openArticle(String title) {
        search(title);
        tap(text(title));
        visible(HEADING);
    }

    public String articleTitle() {
        return visible(HEADING).getText();
    }

    public void openTheme() {
        tap(id("page_theme"));
        visible(PERCENT);
    }

    public void closeTheme() {
        driver.navigate().back();
        wait.until(invisibilityOfElementLocated(PERCENT));
    }

    public int fontSize() {
        String label = visible(PERCENT).getText();
        return Integer.parseInt(label.substring(0, label.indexOf('%')));
    }

    public void increaseFont() {
        int before = fontSize();
        tap(id("buttonIncreaseTextSize"));
        wait.until(d -> fontSize() != before);
    }

    public void addLanguage(String language) {
        tap(id("search_lang_button"));
        tap(text("Add language"));
        tap(text(language));
        visible(id("wikipedia_languages_recycler"));
        visible(text(language));
        driver.navigate().back();
        visible(INPUT);
    }

    public void selectLanguage(String code) {
        tap(text(code));
    }

    public String selectedLanguage() {
        By selected = By.xpath("//*[@resource-id='org.wikipedia:id/langCodeText' and @selected='true']");
        return visible(selected).getText();
    }
}
