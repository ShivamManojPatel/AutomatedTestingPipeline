
package com.baarsch_bytes.studentRegDemo.ui;

import com.baarsch_bytes.studentRegDemo.ui.pages.CourseListPage;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.*;

class CourseManagementIT extends UiTestBase {

    private CourseListPage openCourses() {
        return new CourseListPage(driver, wait, BASE_URL).open();
    }

    private long createCourse(CourseListPage page, String name) {
        page.submitNewCourse(name, "1", "30", "MCS 339");
        return page.waitForCourseNamed(name);
    }

    @Test
    void tc13_createCourse() {
        CourseListPage page = openCourses();
        String name = unique("Software Testing");

        long id = createCourse(page, name);

        assertTrue(page.courseExists(id));
        assertEquals(name, page.nameOf(id));

        // Verify that successful creation clears every form field.
        wait.until(d ->
                "".equals(d.findElement(
                        By.id("new-course-name")).getDomProperty("value"))
                && "".equals(d.findElement(
                        By.id("new-course-instructor")).getDomProperty("value"))
                && "".equals(d.findElement(
                        By.id("new-course-max-size")).getDomProperty("value"))
                && "".equals(d.findElement(
                        By.id("new-course-room")).getDomProperty("value")));

        assertEquals("", driver.findElement(
                By.id("new-course-name")).getDomProperty("value"));
        assertEquals("", driver.findElement(
                By.id("new-course-instructor")).getDomProperty("value"));
        assertEquals("", driver.findElement(
                By.id("new-course-max-size")).getDomProperty("value"));
        assertEquals("", driver.findElement(
                By.id("new-course-room")).getDomProperty("value"));
    }

    @Test
    void tc14_viewCourse() {
        CourseListPage page = openCourses();
        String name = unique("Database Systems");

        long id = createCourse(page, name);

        assertEquals(name, page.nameOf(id));
        assertEquals("1", page.instructorOf(id));
        assertEquals("30", page.maxSizeOf(id));
        assertEquals("MCS 339", page.roomOf(id));
    }

    @Test
    void tc15_editCourse() {
        CourseListPage page = openCourses();
        String name = unique("Operating Systems");

        long id = createCourse(page, name);

        page.editCourse(id, name, "1", "30", "MCS 340");

        wait.until(d -> "MCS 340".equals(page.roomOf(id)));

        assertEquals("MCS 340", page.roomOf(id));
        assertEquals(name, page.nameOf(id));
    }

    @Test
    void tc16_deleteCourse() {
        CourseListPage page = openCourses();
        String name = unique("Computer Networks");

        long id = createCourse(page, name);

        page.deleteCourse(id);

        assertFalse(page.courseExists(id));
    }

    @Test
    void tc17_cancelCourseEdit() {
        CourseListPage page = openCourses();
        String name = unique("Machine Learning");

        long id = createCourse(page, name);

        page.beginEdit(id);
        page.changeEditName("Changed Course Name");
        page.cancelEdit();

        assertEquals(name, page.nameOf(id));
    }
}
