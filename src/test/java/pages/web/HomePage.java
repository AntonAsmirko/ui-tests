package pages.web;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class HomePage extends MuseumPage {
    private final By exhibitions = By.xpath("//button[normalize-space()='Выставки']");
    private final By activeFilter = By.cssSelector(".today-section .event-type-filter button.active");
    private final By eventTypes = By.cssSelector(".today-section .tile .event-type");

    private HomePage(WebDriver driver) {
        super(driver);
    }

    public static HomePage open(WebDriver driver) {
        load(driver, "/");
        return new HomePage(driver);
    }

    public List<String> showExhibitions() {
        click(exhibitions);
        wait.until(textToBe(activeFilter, "Выставки"));
        return texts(eventTypes);
    }

    public PalacesPage openPalaces() {
        click(By.xpath("//footer//a[normalize-space()='Дворцы и сады']"));
        return new PalacesPage(driver);
    }
}
