package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ShowsPage extends BasePage {
    private static final By WELCOME_USER = By.id("welcome-user");
    private static final By LOGOUT_BUTTON = By.id("btn-logout");
    private static final By SUCCESS_MSG = By.id("success-msg");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SHOW_ID_HIDDEN = By.id("show-id");
    private static final By CODE_INPUT = By.id("code");
    private static final By TITLE_INPUT = By.id("title");
    private static final By TICKET_PRICE_INPUT = By.id("ticketPrice");
    private static final By SEATS_INPUT = By.id("seats");
    private static final By GENRE_INPUT = By.id("genre");
    private static final By SAVE_BUTTON = By.id("btn-save");
    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By SEARCH_BUTTON = By.id("btn-search");
    private static final By TABLE_ROWS = By.cssSelector("#show-table tbody tr");

    public ShowsPage(WebDriver driver) {
        super(driver);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/shows");
    }

    public boolean isOnShowsPage() {
        return isPresent(By.id("show-table"));
    }

    public String getWelcomeText() {
        return waitVisible(WELCOME_USER).getText().trim();
    }

    public void logout() {
        click(LOGOUT_BUTTON);
    }

    public String getSuccessMessage() {
        return getTextIfPresent(SUCCESS_MSG);
    }

    public String getErrorMessage() {
        return getTextIfPresent(ERROR_MSG);
    }

    public void fillAndSaveShow(String code, String title, String ticketPrice, String seats, String genre) {
        type(CODE_INPUT, code);
        type(TITLE_INPUT, title);
        type(TICKET_PRICE_INPUT, ticketPrice);
        type(SEATS_INPUT, seats);
        type(GENRE_INPUT, genre);
        click(SAVE_BUTTON);
    }

    public void clickEditByCode(String code) {
        WebElement row = waitVisible(By.cssSelector("tr[data-show-code='" + code + "']"));
        row.findElement(By.cssSelector("button[id^='btn-edit-']")).click();
    }

    public void clickDeleteByCode(String code) {
        WebElement row = waitVisible(By.cssSelector("tr[data-show-code='" + code + "']"));
        row.findElement(By.cssSelector("button[id^='btn-delete-']")).click();
    }

    public String getFormShowIdValue() {
        return driver.findElement(SHOW_ID_HIDDEN).getAttribute("value");
    }

    public void search(String keyword) {
        type(SEARCH_INPUT, keyword);
        click(SEARCH_BUTTON);
    }

    public boolean hasShowCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-show-code='" + code + "']")).isEmpty();
    }

    public String getRowTextByCode(String code) {
        return waitVisible(By.cssSelector("tr[data-show-code='" + code + "']")).getText();
    }

    public List<String> getVisibleShowCodes() {
        return driver.findElements(TABLE_ROWS).stream()
                .map(row -> row.getAttribute("data-show-code"))
                .toList();
    }
}
