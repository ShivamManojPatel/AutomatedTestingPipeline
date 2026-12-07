
package com.baarsch_bytes.studentRegDemo.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class StudentListPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    private static final By TABLE = By.id("student-list-table");
    private static final By NAME_INPUT = By.id("new-student-name");
    private static final By MAJOR_INPUT = By.id("new-student-major");
    private static final By GPA_INPUT = By.id("new-student-gpa");
    private static final By ADD_BUTTON =
            By.cssSelector("#add-student-fields button");

    public StudentListPage(WebDriver driver, WebDriverWait wait,
                           String baseUrl) {
        this.driver = driver;
        this.wait = wait;
        this.baseUrl = baseUrl;
    }

    public StudentListPage open() {
        driver.get(baseUrl + "/students");
        wait.until(ExpectedConditions.visibilityOfElementLocated(TABLE));
        return this;
    }

    public void submitNewStudent(String name, String major, String gpa) {
        type(NAME_INPUT, name);
        type(MAJOR_INPUT, major);
        type(GPA_INPUT, gpa);

        wait.until(ExpectedConditions.elementToBeClickable(ADD_BUTTON))
                .click();
    }

    public long waitForStudentNamed(String name) {
        By nameCell = By.xpath(
                "//td[starts-with(@id,'student-name-') and normalize-space(.)="
                        + xpathLiteral(name) + "]");

        WebElement cell = wait.until(
                ExpectedConditions.visibilityOfElementLocated(nameCell));

        return Long.parseLong(
                cell.getDomAttribute("id")
                        .substring("student-name-".length()));
    }

    public String nameOf(long id) {
        return cellText("student-name-", id);
    }

    public String majorOf(long id) {
        return cellText("student-major-", id);
    }

    public String gpaOf(long id) {
        return cellText("student-gpa-", id);
    }

    public List<WebElement> rows() {
        return driver.findElements(
                By.cssSelector(
                        "#student-list-table tbody tr[id^='student-row-']"));
    }

    public boolean studentExists(long id) {
        return !driver.findElements(
                By.id("student-row-" + id)).isEmpty();
    }

    public boolean studentNamedExists(String name) {
        By locator = By.xpath(
                "//td[starts-with(@id,'student-name-') and normalize-space(.)="
                        + xpathLiteral(name) + "]");

        return !driver.findElements(locator).isEmpty();
    }

    public void beginEdit(long id) {
        studentRow(id)
                .findElement(By.id("edit-student-button"))
                .click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("edit-student-name")));
    }

    public void changeEditName(String name) {
        type(By.id("edit-student-name"), name);
    }

    public void changeEditMajor(String major) {
        type(By.id("edit-student-major"), major);
    }

    public void changeEditGpa(String gpa) {
        type(By.id("edit-student-gpa"), gpa);
    }

    public void saveEdit() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.id("edit-student-save-button"))).click();
    }

    public void cancelEdit() {
        driver.findElement(
                By.id("edit-student-cancel-button")).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("edit-student-name")));
    }

    public void editStudent(long id, String name,
                            String major, String gpa) {
        beginEdit(id);
        changeEditName(name);
        changeEditMajor(major);
        changeEditGpa(gpa);
        saveEdit();

        wait.until(d ->
                name.equals(nameOf(id))
                        && major.equals(majorOf(id))
                        && gpa.equals(gpaOf(id)));
    }

    public void deleteStudent(long id) {
        studentRow(id)
                .findElement(By.id("delete-student-button"))
                .click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("student-row-" + id)));
    }

    public String newNameValue() {
        return driver.findElement(NAME_INPUT).getDomProperty("value");
    }

    public String newMajorValue() {
        return driver.findElement(MAJOR_INPUT).getDomProperty("value");
    }

    public String newGpaValue() {
        return driver.findElement(GPA_INPUT).getDomProperty("value");
    }

    public String editGpaValue() {
        return driver.findElement(
                By.id("edit-student-gpa")).getDomProperty("value");
    }

    private WebElement studentRow(long id) {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("student-row-" + id)));
    }

    private String cellText(String prefix, long id) {
        return driver.findElement(
                By.id(prefix + id)).getText();
    }

    private void type(By locator, String value) {
        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator));

        element.clear();
        element.sendKeys(value);
    }

    private static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }

        return "concat('"
                + value.replace("'", "', \"'\", '")
                + "')";
    }
}
