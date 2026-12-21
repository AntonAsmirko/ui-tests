package pages.web;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class PalacePage extends MuseumPage {
    private final By address = By.cssSelector("main .detail-info .building-address");
    private static final String ARCHITECTURE = "//button[normalize-space()='Архитектура']";
    private final By architecture = By.xpath(ARCHITECTURE);
    private final By description = By.xpath(ARCHITECTURE + "/following-sibling::div[@class='accordion-body']");

    PalacePage(WebDriver driver) {
        super(driver);
        wait.until(visibilityOfElementLocated(By.id("time")));
    }

    public static PalacePage openMikhailovsky(WebDriver driver) {
        load(driver, "/museums/mikhailovsky-palace/");
        PalacePage palace = new PalacePage(driver);
        palace.wait.until(presenceOfElementLocated(By.cssSelector("main .swiper-initialized")));
        return palace;
    }

    public String address() {
        return wait.until(visibilityOfElementLocated(address)).getText();
    }

    public List<String> hours() {
        return texts(By.cssSelector("#time + .paraflex li"));
    }

    public String expandArchitecture() {
        wait.until(elementToBeClickable(architecture)).sendKeys(Keys.ENTER);
        return wait.until(visibilityOfElementLocated(description)).getText();
    }

    public boolean collapseArchitecture() {
        wait.until(elementToBeClickable(architecture)).sendKeys(Keys.ENTER);
        return wait.until(invisibilityOfElementLocated(description));
    }
}
