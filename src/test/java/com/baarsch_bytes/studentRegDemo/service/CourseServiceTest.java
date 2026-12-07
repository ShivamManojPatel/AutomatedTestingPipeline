package com.baarsch_bytes.studentRegDemo.service;

import com.baarsch_bytes.studentRegDemo.dto.CourseRequest;
import com.baarsch_bytes.studentRegDemo.dto.CourseResponse;
import com.baarsch_bytes.studentRegDemo.exception.NullCourseException;
import com.baarsch_bytes.studentRegDemo.exception.NullStudentException;
import com.baarsch_bytes.studentRegDemo.exception.RosterConflictException;
import com.baarsch_bytes.studentRegDemo.model.Course;
import com.baarsch_bytes.studentRegDemo.model.Student;
import com.baarsch_bytes.studentRegDemo.repository.CourseRepository;
import com.baarsch_bytes.studentRegDemo.repository.StudentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository repository;

    @Mock
    private StudentRepository studentRepository;

    private CourseService service;
    private Course course;
    private Student student;

    @BeforeEach
    void setUp() {
        service = new CourseService(repository, studentRepository);

        course = new Course(
                "Software Testing",
                1L,
                30,
                "MCS 339",
                new HashSet<>()
        );

        course.setId(1L);

        student = new Student();
        student.setId(1L);
        student.setName("Test Student");
    }

    @Test
    void returnsAllCourses() {
        when(repository.findAll()).thenReturn(List.of(course));

        List<CourseResponse> result = service.findAll(null);

        assertEquals(1, result.size());
        assertEquals("Software Testing", result.get(0).getName());

        verify(repository).findAll();
    }

    @Test
    void filtersCoursesByInstructor() {
        when(repository.findByInstructor(1L))
                .thenReturn(List.of(course));

        List<CourseResponse> result = service.findAll(1L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getInstructor());

        verify(repository).findByInstructor(1L);
    }

    @Test
    void returnsExistingCourse() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(course));

        CourseResponse result = service.findById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Software Testing", result.getName());
        assertEquals(30, result.getMaxSize());
        assertEquals("MCS 339", result.getRoom());
        assertEquals("OPEN", result.getStatus());
    }

    @Test
    void rejectsMissingCourse() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                NullCourseException.class,
                () -> service.findById(99L)
        );
    }

    @Test
    void createsCourse() {
        CourseRequest request = new CourseRequest(
                "New Course",
                2L,
                25,
                "MCS 101",
                null
        );

        when(repository.save(any(Course.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CourseResponse result = service.create(request);

        assertEquals("New Course", result.getName());
        assertEquals(2L, result.getInstructor());
        assertEquals(25, result.getMaxSize());
        assertEquals("MCS 101", result.getRoom());

        verify(repository).save(any(Course.class));
    }

    @Test
    void createsCourseWithRoster() {
        CourseRequest request = new CourseRequest(
                "New Course",
                2L,
                25,
                "MCS 101",
                Set.of(1L)
        );

        when(studentRepository.findAllById(Set.of(1L)))
                .thenReturn(List.of(student));

        when(repository.save(any(Course.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CourseResponse result = service.create(request);

        assertEquals(Set.of("Test Student"), result.getRoster());
    }

    @Test
    void updatesExistingCourse() {
        CourseRequest request = new CourseRequest(
                "Updated Course",
                2L,
                40,
                "MCS 200",
                null
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(course));

        when(repository.save(course)).thenReturn(course);

        CourseResponse result = service.update(1L, request);

        assertEquals("Updated Course", result.getName());
        assertEquals(40, result.getMaxSize());
        assertEquals("MCS 200", result.getRoom());

        verify(repository).save(course);
    }

    @Test
    void deletesExistingCourse() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void rejectsDeletionOfMissingCourse() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(
                NullCourseException.class,
                () -> service.delete(99L)
        );

        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void enrollsStudentInAvailableCourse() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(course));

        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(student));

        Student result = service.addStudent(1L, 1L);

        assertEquals(student, result);
        assertTrue(course.getRoster().contains(student));
        assertEquals(1, course.getEnrolledCount());

        verify(repository).save(course);
    }

    @Test
    void rejectsEnrollmentOfMissingStudent() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(course));

        when(studentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                NullStudentException.class,
                () -> service.addStudent(1L, 99L)
        );

        verify(repository, never()).save(any(Course.class));
    }

    @Test
    void removesEnrolledStudent() {
        course.getRoster().add(student);
        course.setEnrolledCount(1);

        when(repository.findById(1L))
                .thenReturn(Optional.of(course));

        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(student));

        when(repository.save(course)).thenReturn(course);

        CourseResponse result = service.removeStudent(1L, 1L);

        assertTrue(result.getRoster().isEmpty());
        assertEquals(0, course.getEnrolledCount());

        verify(repository).save(course);
    }

    @Test
    void rejectsRemovalOfUnenrolledStudent() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(course));

        when(studentRepository.findById(1L))
                .thenReturn(Optional.of(student));

        assertThrows(
                RosterConflictException.class,
                () -> service.removeStudent(1L, 1L)
        );

        verify(repository, never()).save(any(Course.class));
    }

    @Test
    void returnsEnrollmentCount() {
        course.setEnrolledCount(5);

        when(repository.findById(1L))
                .thenReturn(Optional.of(course));

        assertEquals(5L, service.getEnrollment(1L));
    }

    @Test
    void returnsFullStatusAtCapacity() {
        course.setMaxSize(1);
        course.getRoster().add(student);

        when(repository.findById(1L))
                .thenReturn(Optional.of(course));

        CourseResponse result = service.findById(1L);

        assertEquals("FULL", result.getStatus());
    }
}