package pages.web;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

public class PalacesPage extends MuseumPage {
    private final By names = By.cssSelector("main .museums-page .tile.build h3");

    PalacesPage(WebDriver driver) {
        super(driver);
        wait.until(visibilityOfElementLocated(names));
    }

    public static PalacesPage open(WebDriver driver) {
        load(driver, "/museums/");
        return new PalacesPage(driver);
    }

    public List<String> names() {
        return texts(names);
    }

    public PalacePage openPalace(String name) {
        click(By.xpath("//main//h3[normalize-space()='" + name + "']"));
        return new PalacePage(driver);
    }
}
