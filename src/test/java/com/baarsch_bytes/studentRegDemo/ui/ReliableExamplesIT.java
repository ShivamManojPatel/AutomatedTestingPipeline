package com.baarsch_bytes.studentRegDemo.ui;

import com.baarsch_bytes.studentRegDemo.ui.pages.StudentListPage;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ReliableExamplesIT extends UiTestBase {

    @Test
    void createStudent() {
        StudentListPage page =
                new StudentListPage(driver, wait, BASE_URL).open();

        String name = unique("Grace Hopper");

        page.submitNewStudent(name, "Computer Science", "3.8");

        long id = page.waitForStudentNamed(name);

        assertEquals(name, page.nameOf(id));
        assertEquals("Computer Science", page.majorOf(id));
        assertEquals("3.8", page.gpaOf(id));
    }

    @Test
    void editStudent() {
        StudentListPage page =
                new StudentListPage(driver, wait, BASE_URL).open();

        String name = unique("Edit Student");

        page.submitNewStudent(name, "Computer Science", "3.5");
        long id = page.waitForStudentNamed(name);

        By row = By.id("student-row-" + id);

        wait.until(ExpectedConditions.visibilityOfElementLocated(row))
                .findElement(By.id("edit-student-button"))
                .click();

        By majorInput = By.id("edit-student-major");

        WebElement major = wait.until(
                ExpectedConditions.visibilityOfElementLocated(majorInput));

        major.clear();
        major.sendKeys("Mathematics");

        driver.findElement(By.id("edit-student-save-button")).click();

        wait.until(d ->
                "Mathematics".equals(page.majorOf(id)));

        assertEquals("Mathematics", page.majorOf(id));
        assertEquals(name, page.nameOf(id));
        assertEquals("3.5", page.gpaOf(id));
    }

    @Test
    void studentTableHasData() {
        StudentListPage page =
                new StudentListPage(driver, wait, BASE_URL).open();

        String name = unique("Table Student");

        page.submitNewStudent(name, "Physics", "3.2");
        long id = page.waitForStudentNamed(name);

        assertEquals(name, page.nameOf(id));
        assertEquals("Physics", page.majorOf(id));
        assertEquals("3.2", page.gpaOf(id));
    }

    @Test
    void deleteStudent() {
        StudentListPage page =
                new StudentListPage(driver, wait, BASE_URL).open();

        String name = unique("Delete Student");

        page.submitNewStudent(name, "Chemistry", "3.4");
        long id = page.waitForStudentNamed(name);

        By row = By.id("student-row-" + id);

        wait.until(ExpectedConditions.visibilityOfElementLocated(row))
                .findElement(By.id("delete-student-button"))
                .click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(row));

        assertFalse(driver.findElements(row).stream()
                .anyMatch(WebElement::isDisplayed));
    }
}
