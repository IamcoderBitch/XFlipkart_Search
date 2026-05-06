package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import demo.wrappers.Wrappers;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class TestCases {

    ChromeDriver driver;
    Wrappers wrappers;

    @Test
    public void testCase01() throws InterruptedException {

        Wrappers wp = new Wrappers(driver);

        // closing the login pop-up
        wp.click(By.xpath("//span[@role='button']"));

        // searching washing machine
        wp.enterText(By.name("q"), "Washing Machine");
        wp.click(By.xpath("//button[@type='submit']"));

        wp.click(By.xpath("//div[normalize-space()='Popularity']"));

        Thread.sleep(3000); // wait for sorting to apply
        By ratingLocator = By.xpath("//div[@class='MKiFS6']");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(ratingLocator));
        int count = 0;

        List<WebElement> ratings = driver.findElements(ratingLocator);

        for (int i = 0; i < ratings.size(); i++) {
            try {
                String text = driver.findElements(ratingLocator).get(i).getText();
                double rating = Double.parseDouble(text);

                if (rating >= 4.0) {
                    count++;
                }
            } catch (StaleElementReferenceException e) {
                i--;
            }
        }

        System.out.println("number of products with rating >= 4.0: " + count);
    }

    @Test
    public void testCase02() throws InterruptedException {
        wrappers = new Wrappers(driver);
        driver.get("https://www.flipkart.com");

        // close login popup again
        // wrappers.click(By.xpath("//span[@role='button']"));
        wrappers.enterText(By.name("q"), "Iphone"); // searching for iphone
        wrappers.click(By.xpath("//button[@type='submit']")); // searching for iphone
        Thread.sleep(2000);
        wrappers.click(By.xpath("//div[@title='20% or more']//div[@class='ybaCDx']")); // under discount filter 20% or
                                                                                       // more
        Thread.sleep(2000);
        List<WebElement> discountList = wrappers.getElements(By.xpath("//div[@class='HQe8jr']"));
        int count = 0;
        for (WebElement discount : discountList) {
            String discountText = discount.getText().replaceAll("[^0-9]", ""); // Extract numeric part
            if (!discountText.isEmpty()) {
                int discountValue = Integer.parseInt(discountText);
                if (discountValue >= 17) {
                    count++;
                }
            }
        }
        System.out.println("number of products with discount 17% or more: " + count);
    }

    @Test
    public void testCase03() throws InterruptedException {
        wrappers = new Wrappers(driver);
        driver.get("https://www.flipkart.com");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        // close login popup again
        // wrappers.click(By.xpath("//span[@role='button']"));
        wrappers.enterText(By.name("q"), "Coffe Mug"); // searching for iphone
        wrappers.click(By.xpath("//button[@type='submit']")); // searching for iphone

        Thread.sleep(4000); // wait for results to load

        WebElement fourStarFilter = driver.findElement(By.xpath("//div[contains(text(),'4') and contains(text(),'above')]"));
        wait.until(ExpectedConditions.elementToBeClickable(fourStarFilter));
        fourStarFilter.click(); // filter by 4 stars & above

        // Wait for results to refresh
        Thread.sleep(3000);

        By productCard = By.xpath("//div[contains(@class,'RGLWAk')]");

        wait.until(ExpectedConditions.presenceOfElementLocated(productCard));

        List<WebElement> products = driver.findElements(productCard);

        // Store data
        class Product {
            String title;
            String image;
            int reviews;

            Product(String t, String i, int r) {
                title = t;
                image = i;
                reviews = r;
            }
        }

        List<Product> productList = new ArrayList<>();

        for (int i = 0; i < products.size(); i++) {
            try {
                List<WebElement> cards = driver.findElements(productCard);
                WebElement card = cards.get(i);

                // Title
                String title = "";
                try {
                    title = card.findElement(By.xpath(".//a")).getText();
                } catch (Exception ignored) {
                }

                // Image URL
                String image = "";
                try {
                    image = card.findElement(By.xpath(".//img")).getAttribute("src");
                } catch (Exception ignored) {
                }

                // Reviews count
                int reviews = 0;
                try {
                    String reviewText = card.findElement(By.xpath(".//span[contains(text(),'(')]"))
                            .getText(); // e.g. (1,234)

                    reviewText = reviewText.replaceAll("[^0-9]", "");
                    if (!reviewText.isEmpty()) {
                        reviews = Integer.parseInt(reviewText);
                    }
                } catch (Exception ignored) {
                }

                if (!title.isEmpty() && reviews > 0) {
                    productList.add(new Product(title, image, reviews));
                }

            } catch (StaleElementReferenceException e) {
                i--; // retry
            }
        }

        // Sort by reviews (descending)
        productList.sort((a, b) -> b.reviews - a.reviews);

        // Print top 5
        System.out.println("Top 5 Coffee Mugs (by reviews):");
        for (int i = 0; i < Math.min(5, productList.size()); i++) {
            Product p = productList.get(i);
            System.out.println("Title: " + p.title);
            System.out.println("Image URL: " + p.image);
            System.out.println("Reviews: " + p.reviews);
            System.out.println("---------------------------");
        }

    }

    // ─── Setup & Teardown ─────────────────────────────────────────
    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);
        driver.get("https://www.flipkart.com");
        driver.manage().window().maximize();

    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();
    }
}