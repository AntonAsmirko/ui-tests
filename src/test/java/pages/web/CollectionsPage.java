package pages.web;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

public class CollectionsPage extends MuseumPage {
    private final By numismatics = By.xpath("//main//h3[normalize-space()='Нумизматика']");

    private CollectionsPage(WebDriver driver) {
        super(driver);
        wait.until(visibilityOfElementLocated(numismatics));
    }

    public static CollectionsPage open(WebDriver driver) {
        load(driver, "/collections/");
        return new CollectionsPage(driver);
    }

    public List<String> openNumismatics() {
        click(numismatics);
        return texts(By.cssSelector("main .detail-items-list h3"));
    }
}
