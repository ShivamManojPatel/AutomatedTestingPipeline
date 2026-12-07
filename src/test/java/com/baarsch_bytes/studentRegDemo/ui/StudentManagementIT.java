
package com.baarsch_bytes.studentRegDemo.ui;

import com.baarsch_bytes.studentRegDemo.ui.pages.StudentListPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.*;

class StudentManagementIT extends UiTestBase {

    private StudentListPage openStudents() {
        return new StudentListPage(driver, wait, BASE_URL).open();
    }

    private long createStudent(StudentListPage page, String name,
                               String major, String gpa) {
        page.submitNewStudent(name, major, gpa);
        return page.waitForStudentNamed(name);
    }

    @Test
    void tc01_createStudent() {
        StudentListPage page = openStudents();
        String name = unique("Student Create");

        long id = createStudent(page, name, "Computer Science", "3.5");

        assertTrue(page.studentExists(id));
        assertEquals(name, page.nameOf(id));
        assertEquals("Computer Science", page.majorOf(id));
        assertEquals("3.5", page.gpaOf(id));
    }

    @Test
    void tc02_viewStudent() {
        StudentListPage page = openStudents();
        String name = unique("Student View");

        long id = createStudent(page, name, "Mathematics", "3.7");

        assertEquals(name, page.nameOf(id));
        assertEquals("Mathematics", page.majorOf(id));
        assertEquals("3.7", page.gpaOf(id));
    }

    @Test
    void tc03_editStudent() {
        StudentListPage page = openStudents();
        String name = unique("Student Edit");

        long id = createStudent(page, name, "Physics", "3.2");

        page.editStudent(id, name, "Computer Science", "3.2");

        assertEquals("Computer Science", page.majorOf(id));
    }

    @Test
    void tc04_deleteStudent() {
        StudentListPage page = openStudents();
        String name = unique("Student Delete");

        long id = createStudent(page, name, "Chemistry", "3.4");

        page.deleteStudent(id);

        assertFalse(page.studentExists(id));
    }

    @Test
    void tc05_cancelEdit() {
        StudentListPage page = openStudents();
        String name = unique("Student Cancel");

        long id = createStudent(page, name, "Mathematics", "3.5");

        page.beginEdit(id);
        page.changeEditMajor("Physics");
        page.cancelEdit();

        // Reload to verify that cancellation did not save changes.
        page.open();

        long persistedId = page.waitForStudentNamed(name);

        assertEquals(id, persistedId);
        assertEquals("Mathematics", page.majorOf(persistedId));
        assertEquals("3.5", page.gpaOf(persistedId));
    }

    @Test
    void tc06_minimumGpa() {
        StudentListPage page = openStudents();
        String name = unique("Minimum GPA");

        long id = createStudent(page, name, "Mathematics", "0.0");

        assertEquals(0.0, Double.parseDouble(page.gpaOf(id)), 0.001);
    }

    @Test
    void tc07_maximumGpa() {
        StudentListPage page = openStudents();
        String name = unique("Maximum GPA");

        long id = createStudent(page, name, "Physics", "4.0");

        assertEquals(4.0, Double.parseDouble(page.gpaOf(id)), 0.001);
    }

    @Test
    @Tag("defect")
    void tc08_belowMinimumGpa() {
        StudentListPage page = openStudents();
        String name = unique("Below Minimum GPA");

        page.submitNewStudent(name, "Mathematics", "-0.1");

        assertFalse(page.studentNamedExists(name));

        assertTrue(
                driver.findElements(By.cssSelector(
                        "[role='alert'], .error, .error-message"))
                        .stream().anyMatch(e -> e.isDisplayed()),
                "The UI must display an error when GPA is invalid");
    }

    @Test
    @Tag("defect")
    void tc09_aboveMaximumGpa() {
        StudentListPage page = openStudents();
        String name = unique("Above Maximum GPA");

        page.submitNewStudent(name, "Mathematics", "4.1");

        assertFalse(page.studentNamedExists(name));

        assertTrue(
                driver.findElements(By.cssSelector(
                        "[role='alert'], .error, .error-message"))
                        .stream().anyMatch(e -> e.isDisplayed()),
                "The UI must display an error when GPA exceeds 4.0");
    }

    @Test
    void tc10_maximumNameLength() {
        StudentListPage page = openStudents();
        String name = "A".repeat(255);

        long id = createStudent(page, name, "Mathematics", "3.5");

        assertEquals(255, page.nameOf(id).length());
    }

    @Test
    @Tag("defect")
    void tc11_exceedNameLength() {
        StudentListPage page = openStudents();
        String name = "B".repeat(256);

        page.submitNewStudent(name, "Mathematics", "3.5");

        assertFalse(page.studentNamedExists(name));

        assertTrue(
                driver.findElements(By.cssSelector(
                        "[role='alert'], .error, .error-message"))
                        .stream().anyMatch(e -> e.isDisplayed()),
                "The UI must display an error for names longer than 255 characters");
    }

    @Test
    @Tag("defect")
    void tc12_preserveFailedInput() {
        StudentListPage page = openStudents();
        String name = unique("Failed Input");

        page.submitNewStudent(name, "Computer Science", "5.0");

        assertFalse(page.studentNamedExists(name));
        assertEquals(name, page.newNameValue());
        assertEquals("Computer Science", page.newMajorValue());
        assertEquals("5.0", page.newGpaValue());
    }
}
