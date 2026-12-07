
package com.baarsch_bytes.studentRegDemo.ui;

import com.baarsch_bytes.studentRegDemo.ui.pages.CourseListPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.*;

class CourseValidationIT extends UiTestBase {

    private CourseListPage openCourses() {
        return new CourseListPage(driver, wait, BASE_URL).open();
    }

    @Test
    void tc18_maximumCourseNameLength() {
        CourseListPage page = openCourses();
        String name = "C".repeat(255);

        page.submitNewCourse(name, "1", "30", "MCS 339");
        long id = page.waitForCourseNamed(name);

        assertEquals(255, page.nameOf(id).length());
        assertEquals(name, page.nameOf(id));
    }

    @Test
    @Tag("defect")
    void tc19_exceedCourseNameLength() {
        CourseListPage page = openCourses();
        String name = "D".repeat(256);

        page.submitNewCourse(name, "1", "30", "MCS 339");

        assertFalse(
                driver.findElements(By.xpath(
                        "//td[starts-with(@id,'course-name-') and normalize-space(.)='"
                                + name + "']")).stream()
                        .anyMatch(e -> e.isDisplayed()),
                "Course with a 256-character name must not be created");

        assertTrue(
                driver.findElements(By.cssSelector(
                        "[role='alert'], .error, .error-message"))
                        .stream().anyMatch(e -> e.isDisplayed()),
                "The UI must display an error for a course name over 255 characters");
    }

    @Test
    void tc20_courseCapacityOne() {
        CourseListPage page = openCourses();
        String name = unique("Capacity One");

        page.submitNewCourse(name, "1", "1", "MCS 339");
        long id = page.waitForCourseNamed(name);

        assertEquals(name, page.nameOf(id));
        assertEquals("1", page.maxSizeOf(id));
        assertEquals(0, page.enrolledCountOf(id));
    }
}
