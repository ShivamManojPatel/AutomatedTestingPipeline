
package com.baarsch_bytes.studentRegDemo.ui;

import com.baarsch_bytes.studentRegDemo.ui.pages.CourseListPage;
import com.baarsch_bytes.studentRegDemo.ui.pages.StudentListPage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.*;

class CourseEnrollmentIT extends UiTestBase {

    private StudentListPage openStudents() {
        return new StudentListPage(driver, wait, BASE_URL).open();
    }

    private CourseListPage openCourses() {
        return new CourseListPage(driver, wait, BASE_URL).open();
    }

    private long createStudent(String name, String major, String gpa) {
        StudentListPage page = openStudents();
        page.submitNewStudent(name, major, gpa);
        return page.waitForStudentNamed(name);
    }

    private long createCourse(String name, String instructor,
                              String maxSize, String room) {
        CourseListPage page = openCourses();
        page.submitNewCourse(name, instructor, maxSize, room);
        return page.waitForCourseNamed(name);
    }

    private void waitForSelectionReset(long courseId) {
        By selector = By.cssSelector(
                "#course-row-" + courseId + " select[id='select-student']");

        wait.until(d -> {
            String value = d.findElement(selector)
                    .getDomProperty("value");
            return "".equals(value);
        });
    }

    @Test
    void tc21_enrollStudent() {
        String studentName = unique("Enroll Student");
        createStudent(studentName, "Computer Science", "3.5");

        String courseName = unique("Enroll Course");
        long courseId = createCourse(courseName, "1", "30", "MCS 339");

        CourseListPage page = openCourses();
        page.addStudent(courseId, studentName);
        page.waitForEnrolledCount(courseId, 1);

        assertEquals(1, page.enrolledCountOf(courseId));
        assertTrue(page.rosterOf(courseId).contains(studentName));
    }

    @Test
    void tc22_removeStudent() {
        String studentName = unique("Remove Student");
        createStudent(studentName, "Mathematics", "3.4");

        String courseName = unique("Remove Course");
        long courseId = createCourse(courseName, "1", "30", "MCS 339");

        CourseListPage page = openCourses();
        page.addStudent(courseId, studentName);
        page.waitForEnrolledCount(courseId, 1);

        page.removeStudent(courseId, studentName);
        page.waitForEnrolledCount(courseId, 0);

        assertEquals(0, page.enrolledCountOf(courseId));
        assertTrue(page.rosterOf(courseId).isBlank());
    }

    @Test
    void tc23_enrolledCount() {
        String student1 = unique("Count Student A");
        String student2 = unique("Count Student B");

        createStudent(student1, "Physics", "3.1");
        createStudent(student2, "Chemistry", "3.2");

        String courseName = unique("Count Course");
        long courseId = createCourse(courseName, "1", "30", "MCS 339");

        CourseListPage page = openCourses();

        page.addStudent(courseId, student1);
        page.waitForEnrolledCount(courseId, 1);
        waitForSelectionReset(courseId);

        page.addStudent(courseId, student2);
        page.waitForEnrolledCount(courseId, 2);

        assertEquals(2, page.enrolledCountOf(courseId));
        assertTrue(page.rosterOf(courseId).contains(student1));
        assertTrue(page.rosterOf(courseId).contains(student2));
    }

    @Test
    void tc24_emptyRoster() {
        String courseName = unique("Empty Roster Course");
        long courseId = createCourse(courseName, "1", "30", "MCS 339");

        CourseListPage page = openCourses();

        assertEquals(0, page.enrolledCountOf(courseId));
        assertTrue(page.rosterOf(courseId).isBlank());
    }

    @Test
    void tc25_capacityBoundary() {
        String studentName = unique("Capacity Boundary Student");
        createStudent(studentName, "Biology", "3.6");

        String courseName = unique("Capacity Boundary Course");
        long courseId = createCourse(courseName, "1", "1", "MCS 339");

        CourseListPage page = openCourses();
        page.addStudent(courseId, studentName);
        page.waitForEnrolledCount(courseId, 1);

        assertEquals(1, page.enrolledCountOf(courseId));
        assertTrue(page.rosterOf(courseId).contains(studentName));
    }

    @Test
    void tc26_exceedCapacity() {
        String student1 = unique("Capacity Student A");
        String student2 = unique("Capacity Student B");

        createStudent(student1, "Math", "3.0");
        createStudent(student2, "CS", "3.1");

        String courseName = unique("Capacity Limit Course");
        long courseId = createCourse(courseName, "1", "1", "MCS 339");

        CourseListPage page = openCourses();

        page.addStudent(courseId, student1);
        page.waitForEnrolledCount(courseId, 1);
        waitForSelectionReset(courseId);

        page.addStudent(courseId, student2);

        assertEquals(1, page.enrolledCountOf(courseId));
        assertTrue(page.rosterOf(courseId).contains(student1));
        assertFalse(page.rosterOf(courseId).contains(student2));
    }

    @Test
    @Tag("defect")
    void tc27_enrollmentFailureFeedback() {
        String student1 = unique("Full Course Student A");
        String student2 = unique("Full Course Student B");

        createStudent(student1, "Mathematics", "3.5");
        createStudent(student2, "Computer Science", "3.6");

        String courseName = unique("Full Course");
        long courseId = createCourse(courseName, "1", "1", "MCS 339");

        CourseListPage page = openCourses();

        page.addStudent(courseId, student1);
        page.waitForEnrolledCount(courseId, 1);
        waitForSelectionReset(courseId);

        page.addStudent(courseId, student2);

        assertEquals(1, page.enrolledCountOf(courseId));
        assertFalse(page.rosterOf(courseId).contains(student2));

        assertTrue(
                driver.findElements(By.cssSelector(
                        "[role='alert'], .error, .error-message"))
                        .stream().anyMatch(e -> e.isDisplayed()),
                "The UI must display an error when course capacity is exceeded");
    }

    @Test
    void tc28_enrollmentConsistency() {
        String studentName = unique("Consistency Student");
        createStudent(studentName, "Engineering", "3.8");

        String courseName = unique("Consistency Course");
        long courseId = createCourse(courseName, "1", "30", "MCS 339");

        CourseListPage page = openCourses();

        page.addStudent(courseId, studentName);
        page.waitForEnrolledCount(courseId, 1);

        assertEquals(1, page.enrolledCountOf(courseId));
        assertTrue(page.rosterOf(courseId).contains(studentName));

        page.removeStudent(courseId, studentName);
        page.waitForEnrolledCount(courseId, 0);

        assertEquals(0, page.enrolledCountOf(courseId));
        assertTrue(page.rosterOf(courseId).isBlank());
    }
}
