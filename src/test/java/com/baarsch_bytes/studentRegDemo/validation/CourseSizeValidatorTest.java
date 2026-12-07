package com.baarsch_bytes.studentRegDemo.validation;

import com.baarsch_bytes.studentRegDemo.model.Course;
import com.baarsch_bytes.studentRegDemo.model.Student;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CourseSizeValidatorTest {

    private final CourseSizeValidator validator =
            new CourseSizeValidator();

    private Course createCourse(int capacity, int rosterSize) {
        Set<Student> roster = new HashSet<>();

        for (int i = 0; i < rosterSize; i++) {
            Student student = new Student();
            student.setId((long) i + 1);
            roster.add(student);
        }

        return new Course(
                "Software Testing",
                1L,
                capacity,
                "MCS 339",
                roster
        );
    }

    @Test
    void rejectsNullCourse() {
        assertFalse(validator.isValid(null, null));
    }

    @Test
    void acceptsNullRoster() {
        Course course = createCourse(10, 0);
        course.setRoster(null);

        assertTrue(validator.isValid(course, null));
    }

    @Test
    void acceptsEmptyRoster() {
        Course course = createCourse(10, 0);

        assertTrue(validator.isValid(course, null));
    }

    @Test
    void acceptsRosterBelowCapacity() {
        Course course = createCourse(10, 9);

        assertTrue(validator.isValid(course, null));
    }

    @Test
    void acceptsRosterAtCapacity() {
        Course course = createCourse(10, 10);

        assertTrue(validator.isValid(course, null));
    }

    @Test
    void rejectsRosterAboveCapacity() {
        Course course = createCourse(10, 11);

        assertFalse(validator.isValid(course, null));
    }

    @Test
    void acceptsEmptyRosterWithZeroCapacity() {
        Course course = createCourse(0, 0);

        assertTrue(validator.isValid(course, null));
    }
}