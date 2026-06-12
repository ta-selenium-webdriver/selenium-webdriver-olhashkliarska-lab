package com.softserve.academy;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class GreenCityNegativeRegistrationTest {
    private static WebDriver driver;

    @BeforeAll
    static void setUp() {
        ChromeOptions options = new ChromeOptions();
        // Check if we are running in CI (GitHub Actions)
        if (System.getenv("GITHUB_ACTIONS") != null) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        }

        driver = WebDriverManager.chromedriver().capabilities(options).create();
        driver.manage().window().maximize();
        // At this stage, we are not using complex waits, so we just maximize the window
    }

    @BeforeEach
    void openRegistrationForm() throws InterruptedException {
        // 1. Open the main page
        driver.navigate().to("https://www.greencity.cx.ua/#/greenCity");

        // Bad practice: using a delay to allow the page to load completely.
        // This is necessary because the site may load slowly.
        Thread.sleep(5000);

        // 2. Click the "Sign Up" button to open the modal window
        driver.findElement(By.cssSelector(".header_sign-up-btn > span")).click();

        // Bad practice: using a delay to allow the modal window to open.
        Thread.sleep(2000);
    }

    // --- TESTS ---

    @Test
    @DisplayName("Invalid email format (without @) → email error")
    void shouldShowErrorForInvalidEmail() throws InterruptedException {
        // One test = one reason for failure. Other fields must be valid.
        typeEmail("invalid-email");
        typeUsername("ValidUsername");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");

        // Give the system some time to validate and display the error
        Thread.sleep(1000);

        // Check that the error for email appeared
        assertEmailWrongErrorVisible();
        // Check that the registration button is disabled (or registration did not occur)
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Email is empty → email error")
    void shouldShowErrorForEmptyEmail() throws InterruptedException {
        typeEmail("");
        typeUsername("ValidUsername");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");

        Thread.sleep(1000);
        assertEmailRequiredErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Invalid email format (without .com) → email error")
    void shouldShowErrorForNoDomain() throws InterruptedException {
        typeEmail("invalid@");
        typeUsername("ValidUsername");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");

        Thread.sleep(1000);

        assertEmailWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Invalid email format (with spaces) → email error")
    void shouldShowErrorForEmailWithSpaces() throws InterruptedException {
        typeEmail("test user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");

        Thread.sleep(1000);

        assertEmailWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("All fields empty → required errors shown")
    void shouldShowErrorsForAllEmptyFields() throws InterruptedException {
        driver.findElement(By.id("firstName")).click();
        driver.findElement(By.id("email")).click();
        driver.findElement(By.id("password")).click();
        driver.findElement(By.id("repeatPassword")).click();
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);

        assertEmailRequiredErrorVisible();
        assertUsernameRequiredErrorVisible();
        assertPasswordWrongErrorVisible();
        assertRepeatPasswordRequiredErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Empty username → username required")
    void shouldShowErrorForEmptyUsername() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");
        Thread.sleep(1000);
        assertUsernameRequiredErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Username > 30 characters → username invalid")
    void shouldShowErrorForLongerUsername() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("abcdefghijklmnopqrstuvwxyz12345");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");
        Thread.sleep(1000);
        assertUsernameWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Username starts with dot → username invalid")
    void shouldShowErrorForStartsWithDotUsername() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername(".testuser");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");
        Thread.sleep(1000);
        assertUsernameWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Username ends with dot → username invalid")
    void shouldShowErrorForEndsWithDotUsername() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("testuser.");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");
        Thread.sleep(1000);
        assertUsernameWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Consecutive dots → username invalid")
    void shouldShowErrorForConsecutiveDotsUsername() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("tes..tuser");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");
        Thread.sleep(1000);
        assertUsernameWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Double hyphen → username invalid")
    void shouldShowErrorForDoubleHyphenUsername() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("test--user");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");
        Thread.sleep(1000);
        assertUsernameWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Double apostrophe → username invalid")
    void shouldShowErrorForDoubleApostropheUsername() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("test''user");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");
        Thread.sleep(1000);
        assertUsernameWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Invalid characters → username invalid")
    void shouldShowErrorForInvalidCharactersUsername() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("test@user");
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");
        Thread.sleep(1000);
        assertUsernameWrongErrorVisible();
        assertSignUpButtonDisabled();
    }


    @Test
    @DisplayName("Empty password → password rule error -> repeat password error")
    void shouldShowErrorForEmptyPassword() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("");
        typeConfirm("ValidPass123!");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertPasswordWrongErrorVisible();
        assertPasswordFirstErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Short password (<8) → password rule error")
    void shouldShowErrorForShortPassword() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("Test1!");
        typeConfirm("Test1!");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertPasswordWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Too long password (>20) → password rule error")
    void shouldShowErrorForLongPassword() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("TestPassword1234567890!");
        typeConfirm("TestPassword1234567890!");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertPasswordWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("No uppercase → password rule error")
    void shouldShowErrorForNoUppercasePassword() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("test1234!");
        typeConfirm("test1234!");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertPasswordWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("No lowercase → password rule error")
    void shouldShowErrorForNoLowercasePassword() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("TEST1234!");
        typeConfirm("TEST1234!");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertPasswordWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("No digit → password rule error")
    void shouldShowErrorForNoDigitPassword() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("TestPass!");
        typeConfirm("TestPass!");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertPasswordWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("No special character → password rule error")
    void shouldShowErrorForNoCharacterPassword() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("Test1234");
        typeConfirm("Test1234");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertPasswordWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Contains spaces → password rule error")
    void shouldShowErrorForSpacesPassword() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("Test 1234!");
        typeConfirm("Test 1234!");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertPasswordWrongErrorVisible();
        assertSignUpButtonDisabled();
    }
    @Test
    @DisplayName("Empty field → repeat password error")
    void shouldShowErrorForEmptyRepeatPassword() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("Test1234!");
        typeConfirm("");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertRepeatPasswordRequiredErrorVisible();
        assertSignUpButtonDisabled();
    }

    @Test
    @DisplayName("Confirm password mismatch → confirm error")
    void shouldShowErrorForPasswordMismatch() throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername("ValidUsername");
        typePassword("Test1234!");
        typeConfirm("Test12345!");
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertRepeatPasswordWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

// --- HELPERS (Helper methods) ---
// This is the first step towards structuring code before learning Page Object

    private void typeEmail(String value) {
        WebElement field = driver.findElement(By.id("email"));
        field.clear();
        field.sendKeys(value);
    }

    private void typeUsername(String value) {
        WebElement field = driver.findElement(By.id("firstName"));
        field.clear();
        field.sendKeys(value);
    }

    private void typePassword(String value) {
        WebElement field = driver.findElement(By.id("password"));
        field.clear();
        field.sendKeys(value);
    }

    private void typeConfirm(String value) {
        WebElement field = driver.findElement(By.id("repeatPassword"));
        field.clear();
        field.sendKeys(value);
    }

    private void clickSignUp() {
        driver.findElement(By.cssSelector("button[type='submit'].greenStyle")).click();
    }

    private void assertEmailWrongErrorVisible() {
        WebElement error = driver.findElement(By.id("email-err-msg"));
        assertTrue(error.isDisplayed(), "Email error message should be visible");
        assertTrue(error.getText().toLowerCase().contains("check") || error.getText().toLowerCase().contains("correctly"));
    }

    private void assertEmailRequiredErrorVisible() {
        WebElement error = driver.findElement(By.id("email-err-msg"));
        assertTrue(error.isDisplayed(), "Email error message should be visible");
        assertTrue(error.getText().toLowerCase().contains("email") || error.getText().toLowerCase().contains("required"));
    }

    private void assertUsernameWrongErrorVisible() {
        WebElement error = driver.findElement(By.id("firstname-err-msg"));
        assertTrue(error.isDisplayed(), "Username error message should be visible");
        assertTrue(error.getText().toLowerCase().contains("name") || error.getText().toLowerCase().contains("must be"));
    }

    private void assertUsernameRequiredErrorVisible() {
        WebElement error = driver.findElement(By.id("firstname-err-msg"));
        assertTrue(error.isDisplayed(), "Username error message should be visible");
        assertTrue(error.getText().toLowerCase().contains("name") || error.getText().toLowerCase().contains("required"));
    }

    private void assertPasswordWrongErrorVisible() {
        WebElement error = driver.findElement(By.cssSelector(".password-not-valid"));
        assertTrue(error.isDisplayed(), "Password error message should be visible");
        assertTrue(error.getText().toLowerCase().contains("password") || error.getText().toLowerCase().contains("contain"));
    }

    private void assertRepeatPasswordRequiredErrorVisible() {
        WebElement error = driver.findElement(By.id("confirm-err-msg"));
        assertTrue(error.isDisplayed(), "Password error message should be visible");
        assertTrue(error.getText().toLowerCase().contains("field") || error.getText().toLowerCase().contains("required"));
    }

    private void assertRepeatPasswordWrongErrorVisible() {
        WebElement error = driver.findElement(By.id("confirm-err-msg"));
        assertTrue(error.isDisplayed(), "Password error message should be visible");
        assertTrue(error.getText().toLowerCase().contains("passwords") || error.getText().toLowerCase().contains("match"));
    }

    private void assertPasswordFirstErrorVisible() {
        WebElement error = driver.findElement(By.id("confirm-err-msg"));
        assertTrue(error.isDisplayed(), "Password error message should be visible");
        assertTrue(error.getText().toLowerCase().contains("password") || error.getText().toLowerCase().contains("first"));
    }

    private void assertSignUpButtonDisabled() {
        WebElement btn = driver.findElement(By.cssSelector("button[type='submit'].greenStyle"));
        assertFalse(btn.isEnabled(), "The 'Sign Up' button should be disabled with invalid data");
    }

    @AfterAll
    static void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
