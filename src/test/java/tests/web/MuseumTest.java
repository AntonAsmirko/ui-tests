package tests.web;

import java.util.List;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;
import pages.web.*;

import static org.testng.Assert.*;

public class MuseumTest {
    private WebDriver driver;
    private static final String MIKHAILOVSKY = "Михайловский дворец";

    @BeforeClass
    public void startChrome() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1020", "--lang=ru-RU");
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        driver = new ChromeDriver(options);
    }

    @Test
    public void filterShowsOnlyExhibitions() {
        List<String> types = HomePage.open(driver).showExhibitions();
        assertFalse(types.isEmpty(), "В афише нет выставок");
        for (String type : types) {
            assertEquals(type, "#выставки", "После фильтрации осталась карточка другого типа");
        }
    }

    @Test
    public void footerOpensPalaceList() {
        List<String> names = HomePage.open(driver).openPalaces().names();
        assertTrue(names.contains(MIKHAILOVSKY), names.toString());
        assertTrue(names.contains("Мраморный дворец"), names.toString());
    }

    @DataProvider
    public Object[][] palaces() {
        return new Object[][] {
                {MIKHAILOVSKY, "Инженерная ул., 4"},
                {"Мраморный дворец", "Миллионная ул., 5/1"}
        };
    }

    @Test(dataProvider = "palaces")
    public void palaceHasCorrectAddress(String name, String street) {
        PalacePage palace = PalacesPage.open(driver).openPalace(name);
        assertEquals(palace.title(), name);
        String address = palace.address();
        assertTrue(address.replaceFirst("[.]$", "").endsWith(street), "Ожидали " + street + ", получили " + address);
    }

    @Test
    public void scheduleCoversWholeWeek() {
        List<String> hours = PalacePage.openMikhailovsky(driver).hours();
        List<String> days = List.of("Понедельник", "Вторник", "Среда", "Четверг",
                "Пятница", "Суббота", "Воскресенье");
        assertEquals(hours.size(), days.size());
        for (int i = 0; i < days.size(); i++) {
            String[] entry = hours.get(i).split(":", 2);
            assertEquals(entry[0], days.get(i));
            assertTrue(entry.length == 2 && !entry[1].isBlank(), hours.get(i));
        }
    }

    @Test
    public void architectureOpensAndClosesWithEnter() {
        PalacePage palace = PalacePage.openMikhailovsky(driver);
        String text = palace.expandArchitecture();
        assertTrue(text.contains("фасад"), text);
        assertTrue(palace.collapseArchitecture());
    }

    @Test
    public void numismaticsIncludesUshakovMedal() {
        CollectionsPage collections = CollectionsPage.open(driver);
        List<String> items = collections.openNumismatics();
        assertEquals(collections.title(), "Нумизматика");
        assertTrue(items.contains("Медаль Ушакова"), items.toString());
    }

    @AfterClass(alwaysRun = true)
    public void closeChrome() {
        if (driver != null) {
            driver.quit();
        }
    }
}
