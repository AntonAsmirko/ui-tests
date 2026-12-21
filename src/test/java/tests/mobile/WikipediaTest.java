package tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.mobile.WikipediaPage;

import java.net.MalformedURLException;
import java.net.URI;

import static org.testng.Assert.assertEquals;

public class WikipediaTest {
    private AndroidDriver driver;
    private WikipediaPage wiki;

    @BeforeMethod
    public void startWikipedia() throws MalformedURLException {
        String server = System.getProperty("appiumUrl", "http://127.0.0.1:4723");
        UiAutomator2Options options = new UiAutomator2Options()
                .setUdid(System.getProperty("udid", "emulator-5554"))
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setAppWaitActivity("org.wikipedia.*")
                .setNoReset(false);

        driver = new AndroidDriver(URI.create(server).toURL(), options);
        wiki = new WikipediaPage(driver);
        wiki.openSearchOnFirstLaunch();
    }

    @AfterMethod(alwaysRun = true)
    public void quit() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test(description = "Ищем статью и сверяем заголовок открытой страницы")
    public void searchOpensArticle() {
        wiki.openArticle("Mount Everest");
        assertEquals(wiki.articleTitle(), "Mount Everest");
    }

    @Test(description = "Очищаем запрос и вводим другой в той же строке")
    public void clearSearch() {
        wiki.search("Mars");
        assertEquals(wiki.query(), "Mars");
        wiki.clearSearch();
        assertEquals(wiki.query(), "Search Wikipedia");
        wiki.search("Venus");
        assertEquals(wiki.query(), "Venus");
    }

    @Test(description = "Меняем размер текста и проверяем его после повторного открытия настроек")
    public void textSizePersists() {
        wiki.openArticle("Moon");
        wiki.openTheme();
        int initial = wiki.fontSize();
        wiki.increaseFont();
        int increased = wiki.fontSize();
        assertEquals(increased, initial + 10);
        wiki.closeTheme();
        wiki.openTheme();
        assertEquals(wiki.fontSize(), increased);
    }

    @Test(description = "Добавляем немецкий язык, переключаем поиск и находим Berlin")
    public void searchInGerman() {
        wiki.addLanguage("Deutsch");
        assertEquals(wiki.selectedLanguage(), "EN");
        wiki.selectLanguage("DE");
        assertEquals(wiki.selectedLanguage(), "DE");
        wiki.search("Berlin");
        assertEquals(wiki.result("Berlin"), "Berlin");
    }
}
