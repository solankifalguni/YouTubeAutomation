package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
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

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;


// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation.
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */


    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @Test
    public void testCase01() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            driver.get("https://www.flipkart.com");

            // Close login popup
            try {
                WebElement closeBtn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button._2KpZ6l._2doB4z")));
                closeBtn.click();
            } catch (Exception ignored) {}

            // Search "Washing Machine"
            WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.name("q")));
            searchBox.sendKeys("Washing Machine", Keys.ENTER);

            // Wait for results
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("div._75nlfW")));

            // Sort by Popularity
            try {
                WebElement popularitySort = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='Popularity']")));
                popularitySort.click();
                Thread.sleep(3000); // simple wait
            } catch (Exception e) {
                System.out.println("Popularity sort not found, continuing...");
            }

            // Get ratings and count how many are <= 4
            List<WebElement> ratingElements = driver.findElements(By.cssSelector("div._3LWZlK"));
            int count = 0;
            for (WebElement ratingElement : ratingElements) {
                try {
                    double rating = Double.parseDouble(ratingElement.getText());
                    if (rating <= 4.0) count++;
                } catch (Exception ignored) {}
            }

            System.out.println("Number of Washing Machines with rating ≤ 4★: " + count);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testCase02() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            driver.get("https://www.flipkart.com");

            // Close login popup
            try {
                WebElement closeBtn = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button._2KpZ6l._2doB4z")));
                closeBtn.click();
            } catch (Exception ignored) {}

            // Search "iPhone"
            WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.name("q")));
            searchBox.sendKeys("iPhone", Keys.ENTER);

            // Wait for results
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("div._75nlfW")));

            // Get all products
            List<WebElement> allItems = driver.findElements(By.cssSelector("div._75nlfW"));

            System.out.println("iPhones with > 17% discount:");
            System.out.println("-----------------------------");

            for (WebElement item : allItems) {
                try {
                    WebElement discountElement = item.findElement(By.cssSelector("div._3Ay6Sb span"));
                    String discountText = discountElement.getText(); // e.g. "18% off"
                    int discountValue = Integer.parseInt(discountText.replaceAll("[^0-9]", ""));

                    if (discountValue > 17) {
                        String title = item.findElement(By.cssSelector("div._4rR01T, a.IRpwTa, a.s1Q9rs, a.CGtC98")).getText();
                        System.out.println("Title: " + title);
                        System.out.println("Discount: " + discountValue + "%");
                        System.out.println("-----------------------------");
                    }
                } catch (Exception ignored) {}
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    @Test
    public void testCase03() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // Open Flipkart
        driver.get("https://www.flipkart.com/");

        // Close login popup if it appears
        try {
            WebElement closeBtn = driver.findElement(By.xpath("//button[text()='✕']"));
            closeBtn.click();
        } catch (Exception e) {
            System.out.println("Login popup not displayed");
        }

        // Search Coffee Mug
        driver.findElement(By.name("q")).sendKeys("Coffee Mug", Keys.ENTER);

        // Wait for product grid
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("div._75nlfW")));

        // Collect product containers
        List<WebElement> products = driver.findElements(By.cssSelector("div._75nlfW"));

        List<Map<String, String>> productList = new ArrayList<>();

        for (WebElement product : products) {
            try {
                String title = product.findElement(By.cssSelector("a.IRpwTa, a.s1Q9rs, a.CGtC98")).getAttribute("title");
                String imageUrl = product.findElement(By.cssSelector("img")).getAttribute("src");

                // ⭐ Rating
                String rating = "N/A";
                try {
                    rating = product.findElement(By.cssSelector("div._3LWZlK")).getText();
                } catch (Exception ignored) {}

                // 📝 Reviews
                int reviews = 0;
                try {
                    String reviewsText = product.findElement(By.xpath(".//span[contains(@class,'_2_R_DZ')]")).getText();
                    if (reviewsText.contains("&")) {
                        reviewsText = reviewsText.split("&")[0].trim();
                    }
                    reviewsText = reviewsText.replaceAll("[^0-9]", "");
                    if (!reviewsText.isEmpty()) {
                        reviews = Integer.parseInt(reviewsText);
                    }
                } catch (Exception ignored) {}

                // 💰 Discount
                String discount = "No discount";
                try {
                    discount = product.findElement(By.cssSelector("div._3Ay6Sb span")).getText();
                } catch (Exception ignored) {}

                // Only include rating <= 4
                boolean include = false;
                try {
                    if (!rating.equals("N/A") && Double.parseDouble(rating) <= 4.0) {
                        include = true;
                    }
                } catch (Exception ignored) {}

                if (include) {
                    Map<String, String> map = new HashMap<>();
                    map.put("title", title);
                    map.put("image", imageUrl);
                    map.put("rating", rating);
                    map.put("reviews", String.valueOf(reviews));
                    map.put("discount", discount);
                    productList.add(map);
                }

            } catch (Exception ignored) {}
        }

        // Sort by reviews (descending)
        productList.sort((a, b) -> Integer.parseInt(b.get("reviews")) - Integer.parseInt(a.get("reviews")));

        // Print top 5 products
        System.out.println("Top 5 Coffee Mugs (Rating ≤ 4★):");
        for (int i = 0; i < Math.min(5, productList.size()); i++) {
            Map<String, String> p = productList.get(i);
            System.out.println((i + 1) + ". " + p.get("title"));
            System.out.println("   Image URL: " + p.get("image"));
            System.out.println("   Rating: " + p.get("rating"));
            System.out.println("   Reviews: " + p.get("reviews"));
            System.out.println("   Discount: " + p.get("discount"));
            System.out.println("----------------------------------");
        }
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();

    }


}
