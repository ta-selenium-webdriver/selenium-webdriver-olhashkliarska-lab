package com.softserve.academy;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.chrome.ChromeOptions;

import java.util.stream.Stream;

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
    @ParameterizedTest(name = "{index} => empty value=''{0}''")
    @DisplayName("All fields empty → required errors shown")
    @ValueSource(strings = {"", " ", "   ", "\t"})
    void shouldShowErrorsForAllEmptyFields(String emptyValues) throws InterruptedException {
        typeEmail(emptyValues);
        typeUsername(emptyValues);
        typePassword(emptyValues);
        typeConfirm(emptyValues);
        clickSignUp();
        Thread.sleep(1000);
        assertEmailRequiredErrorVisible();
        assertUsernameRequiredErrorVisible();
        assertPasswordWrongErrorVisible();
        assertRepeatPasswordRequiredErrorVisible();
        assertSignUpButtonDisabled();
    }

    @ParameterizedTest(name = "{index} => email={0}")
    @DisplayName("Email is invalid → email error")
    @MethodSource("emailValue")
    void shouldShowErrorForInvalidEmail(String emailValue, String userName, String password, String confirmPassword) throws InterruptedException {
        typeEmail(emailValue);
        typeUsername(userName);
        typePassword(password);
        typeConfirm(confirmPassword);
        Thread.sleep(1000);
        assertEmailWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    static Stream<Arguments> emailValue() {
        return Stream.of(
                Arguments.of("invalid-email", "ValidUsername", "ValidPass123!", "ValidPass123!"),
                Arguments.of("invalid@", "ValidUsername", "ValidPass123!", "ValidPass123!"),
                Arguments.of("test user@gmail.com", "ValidUsername", "ValidPass123!", "ValidPass123!")
        );
    }


    @ParameterizedTest(name = "{index} => username={0}")
    @DisplayName("Invalid username values → username error")
    @ValueSource(strings = {"abcdefghijklmnopqrstuvwxyz12345", ".testuser", "testuser.", "tes..tuser", "test--user", "test''user", "test@user",})
    void shouldShowErrorForInvalidUsername(String userName) throws InterruptedException {
        typeEmail("user@gmail.com");
        typeUsername(userName);
        typePassword("ValidPass123!");
        typeConfirm("ValidPass123!");
        Thread.sleep(1000);
        assertUsernameWrongErrorVisible();
        assertSignUpButtonDisabled();
    }


    @ParameterizedTest(name = "{index} => password={3}")
    @DisplayName("Invalid password → password rule error")
    @CsvSource({"user@gmail.com, ValidUsername, Test1!, Test1!", "user@gmail.com, ValidUsername, TestPassword1234567890!, TestPassword1234567890!", "user@gmail.com, ValidUsername, test1234!, test1234!", "user@gmail.com, ValidUsername, TEST1234!, TEST1234!", "user@gmail.com, ValidUsername, TestPass!, TestPass!", "user@gmail.com, ValidUsername, Test1234, Test1234", "user@gmail.com, ValidUsername, Test 1234!, Test 1234!",})
    void shouldShowErrorForInvalidPassword(String email, String userName, String password, String confirmPassword) throws InterruptedException {
        typeEmail(email);
        typeUsername(userName);
        typePassword(password);
        typeConfirm(confirmPassword);
        driver.findElement(By.tagName("body")).click();

        Thread.sleep(1000);
        assertPasswordWrongErrorVisible();
        assertSignUpButtonDisabled();
    }

    @ParameterizedTest(name = "{index} => password={2}, confirm={3}")
    @DisplayName("Confirm password mismatch → confirm error")
    @CsvFileSource(
            resources = "/confirm-password-errors.csv",
            numLinesToSkip = 1
    )
    void shouldShowErrorForConfirmPassword(String email, String userName, String password, String confirmPassword) throws InterruptedException {
        typeEmail(email);
        typeUsername(userName);
        typePassword(password);
        typeConfirm(confirmPassword);
        clickSignUp();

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
        assertTrue(error.getText().toLowerCase().contains("first") || error.getText().toLowerCase().contains("match"));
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
