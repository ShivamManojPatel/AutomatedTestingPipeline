
package com.baarsch_bytes.studentRegDemo.ui;

import com.baarsch_bytes.studentRegDemo.ui.pages.StudentListPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

class StudentEditValidationIT extends UiTestBase {

    @Test
    @Tag("defect")
    void tc30_invalidGpaEdit() {
        StudentListPage page =
                new StudentListPage(driver, wait, BASE_URL).open();

        String name = unique("Invalid Edit Student");

        page.submitNewStudent(name, "Computer Science", "3.5");
        long id = page.waitForStudentNamed(name);

        page.beginEdit(id);
        page.changeEditGpa("4.1");
        page.saveEdit();

        // The original record must remain unchanged.
        assertEquals("3.5", page.gpaOf(id));

        // Invalid input must remain available for correction.
        assertEquals("4.1", page.editGpaValue());

        // A failed update must display an error message.
        By errorMessage = By.cssSelector(
                "[role='alert'], .error, .error-message");

        assertTrue(
                driver.findElements(errorMessage)
                        .stream()
                        .anyMatch(e -> e.isDisplayed()),
                "The UI must display an error for an invalid GPA update");
    }
}
