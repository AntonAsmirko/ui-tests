package pages.web;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

abstract class MuseumPage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    MuseumPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    protected static void load(WebDriver driver, String path) {
        String base = System.getProperty("baseUrl", "https://rusmuseum.ru/");
        driver.get(base.replaceFirst("/$", "") + path);
        // Карточки появляются раньше, чем сайт подключает переходы по клику.
        new WebDriverWait(driver, Duration.ofSeconds(25))
                .until(presenceOfElementLocated(By.className("event-card-transition")));
    }

    protected void click(By locator) {
        WebElement element = wait.until(elementToBeClickable(locator));
        // Вверху закреплено меню, внизу может появиться уведомление о cookie.
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block:'center', behavior:'instant'})", element);
        wait.until(d -> (Boolean) js.executeScript("""
                const el = arguments[0], rect = el.getBoundingClientRect();
                const target = document.elementFromPoint(rect.x + rect.width/2, rect.y + rect.height/2);
                return el.contains(target);
                """, element));
        element.click();
    }

    protected List<String> texts(By locator) {
        return wait.until(visibilityOfAllElementsLocatedBy(locator)).stream()
                .map(WebElement::getText).toList();
    }

    public String title() {
        return wait.until(visibilityOfElementLocated(By.cssSelector("main h1"))).getText();
    }
}
