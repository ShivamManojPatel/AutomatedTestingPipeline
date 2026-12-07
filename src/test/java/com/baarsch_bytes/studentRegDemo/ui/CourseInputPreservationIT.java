
package com.baarsch_bytes.studentRegDemo.ui;

import com.baarsch_bytes.studentRegDemo.ui.pages.CourseListPage;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.*;

class CourseInputPreservationIT extends UiTestBase {

    @Test
    void tc29_preserveCourseInputAfterFailure() {
        CourseListPage page =
                new CourseListPage(driver, wait, BASE_URL).open();

        String name = "E".repeat(256);

        page.submitNewCourse(name, "1", "30", "MCS 339");

        assertEquals(name,
                driver.findElement(By.id("new-course-name"))
                        .getDomProperty("value"));

        assertEquals("1",
                driver.findElement(By.id("new-course-instructor"))
                        .getDomProperty("value"));

        assertEquals("30",
                driver.findElement(By.id("new-course-max-size"))
                        .getDomProperty("value"));

        assertEquals("MCS 339",
                driver.findElement(By.id("new-course-room"))
                        .getDomProperty("value"));
    }
}
