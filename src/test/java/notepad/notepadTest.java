package notepad;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.annotations.*;

import java.net.URL;
import java.time.Duration;

public class notepadTest {
    private WebDriver driver;

    @BeforeMethod
    public void setUp() throws Exception {
        // Appium capabilities
        MutableCapabilities caps = new MutableCapabilities();
        caps.setCapability("platformName", "Windows");
        caps.setCapability("appium:automationName", "windows");
        caps.setCapability("appium:app", "C:\\Windows\\System32\\notepad.exe");

        // Appium server (4723 portundan bağlanıyoruz)
        driver = new RemoteWebDriver(new URL("http://127.0.0.1:4723"), caps);
    }

    @Test
    public void typeInNotepad() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Notepad edit alanı
        WebElement edit = wait.until(ExpectedConditions.presenceOfElementLocated(
                AppiumBy.xpath(".//Document")));

        edit.click();
        edit.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        edit.sendKeys(Keys.DELETE);
        edit.sendKeys("Merhaba Appium!");

        edit.sendKeys(Keys.chord(Keys.CONTROL, "s"));

        // 3) Dosya adı kutusu (Save As -> AccessibilityId=1001)
        WebElement fileName = wait.until(
                ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("1001")));

        String fullPath = "notepad_smokeTest";
        fileName.click();
        fileName.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        fileName.sendKeys(fullPath);

        // 4) Enter ile Kaydet
        fileName.sendKeys(Keys.ENTER);

        // 5) Üzerine yaz uyarısı çıkarsa "Evet/Yes" (AutomationId=6)
        try {
            WebElement yes = new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.presenceOfElementLocated(AppiumBy.accessibilityId("6")));
            yes.click();
        } catch (TimeoutException ignored) {}

        // 6) Kapat (ALT+F4). Kaydetme uyarısı gelirse "Kaydetme/Don't Save"
        edit.sendKeys(Keys.chord(Keys.ALT, Keys.F4));
        try {
            WebElement dontSave = new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//Button[@Name=\"Kaydetme\" or @Name=\"Don't Save\" or @AutomationId='CommandButton_7']")));
            dontSave.click();
        } catch (TimeoutException ignored) {}


    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}
