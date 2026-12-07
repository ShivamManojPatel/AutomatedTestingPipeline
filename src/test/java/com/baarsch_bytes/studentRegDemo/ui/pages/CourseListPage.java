
package com.baarsch_bytes.studentRegDemo.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.Keys;

public class CourseListPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    private static final By TABLE = By.id("course-list-table");

    public CourseListPage(WebDriver driver, WebDriverWait wait, String baseUrl) {
        this.driver = driver;
        this.wait = wait;
        this.baseUrl = baseUrl;
    }

    public CourseListPage open() {
        driver.get(baseUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(TABLE));
        return this;
    }

    public void submitNewCourse(String name, String instructor,
                                String maxSize, String room) {
        type(By.id("new-course-name"), name);
        type(By.id("new-course-instructor"), instructor);
        type(By.id("new-course-max-size"), maxSize);
        type(By.id("new-course-room"), room);

        driver.findElement(
                By.cssSelector("#new-course-fields button")).click();
    }

    public long waitForCourseNamed(String name) {
        By locator = By.xpath(
                "//td[starts-with(@id,'course-name-') and normalize-space(.)="
                        + xpathLiteral(name) + "]");

        WebElement cell = wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator));

        return Long.parseLong(
                cell.getDomAttribute("id")
                        .substring("course-name-".length()));
    }

    public String nameOf(long id) {
        return cellText("course-name-", id);
    }

    public String instructorOf(long id) {
        return cellText("course-instructor-", id);
    }

    public String maxSizeOf(long id) {
        return cellText("course-max-size-", id);
    }

    public String roomOf(long id) {
        return cellText("course-room-", id);
    }

    public int enrolledCountOf(long id) {
        return Integer.parseInt(cellText("course-roster-", id));
    }

    public String rosterOf(long id) {
        return courseRow(id).findElements(By.tagName("td"))
                .get(5).getText();
    }

    public void editCourse(long id, String name, String instructor,
                           String maxSize, String room) {
        clickInRow(id, "edit-course-button");

        By editName = By.id("edit-course-name");
        wait.until(ExpectedConditions.visibilityOfElementLocated(editName));

        type(editName, name);
        type(By.id("edit-course-instructor"), instructor);
        type(By.id("edit-course-max-size"), maxSize);
        type(By.id("edit-course-room"), room);

        driver.findElement(By.id("edit-course-save-button")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(editName));
    }

    public void beginEdit(long id) {
        clickInRow(id, "edit-course-button");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("edit-course-name")));
    }

    public void changeEditName(String name) {
        type(By.id("edit-course-name"), name);
    }

    public void cancelEdit() {
        driver.findElement(By.id("edit-course-cancel-button")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("edit-course-name")));
    }

    public void deleteCourse(long id) {
        clickInRow(id, "delete-course-button");
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("course-row-" + id)));
    }

    public void addStudent(long courseId, String studentName) {
        WebElement row = courseRow(courseId);

        Select select = new Select(
                row.findElement(By.id("select-student")));

        select.selectByVisibleText(studentName);

        row.findElement(By.id("add-student-button")).click();
    }

    public void removeStudent(long courseId, String studentName) {
        beginEdit(courseId);

        Select select = new Select(wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("remove-student-select"))));

        select.selectByVisibleText(studentName);

        driver.findElement(By.id("remove-student-button")).click();
    }

    public void waitForEnrolledCount(long id, int expected) {
        wait.until(driver ->
                enrolledCountOf(id) == expected);
    }

    public boolean courseExists(long id) {
        return !driver.findElements(
                By.id("course-row-" + id)).isEmpty();
    }

    private WebElement courseRow(long id) {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("course-row-" + id)));
    }

    private void clickInRow(long id, String buttonId) {
        courseRow(id).findElement(By.id(buttonId)).click();
    }

    private String cellText(String prefix, long id) {
        return driver.findElement(By.id(prefix + id)).getText();
    }

    private void type(By locator, String value) {
    WebElement element = wait.until(
            ExpectedConditions.elementToBeClickable(locator));

    element.click();
    element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
    element.sendKeys(Keys.BACK_SPACE);

    wait.until(d -> "".equals(
            d.findElement(locator).getDomProperty("value")));

    element = driver.findElement(locator);
    element.sendKeys(value);

    wait.until(d -> value.equals(
            d.findElement(locator).getDomProperty("value")));
}

    private static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        return "concat('" + value.replace("'", "', \"'\", '") + "')";
    }
}
