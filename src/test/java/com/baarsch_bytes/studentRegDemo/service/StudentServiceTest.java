package com.baarsch_bytes.studentRegDemo.service;

import com.baarsch_bytes.studentRegDemo.dto.StudentRequest;
import com.baarsch_bytes.studentRegDemo.dto.StudentResponse;
import com.baarsch_bytes.studentRegDemo.exception.NullStudentException;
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
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @Mock
    private CourseRepository courseRepository;

    private StudentService service;
    private Student student;

    @BeforeEach
    void setUp() {
        service = new StudentService(repository, courseRepository);

        student = new Student();
        student.setId(1L);
        student.setName("Test Student");
        student.setMajor("Computer Science");
    }

    @Test
    void returnsAllStudents() {
        when(repository.findAll()).thenReturn(List.of(student));

        List<StudentResponse> result = service.findAll(null);

        assertEquals(1, result.size());
        assertEquals("Test Student", result.get(0).getName());

        verify(repository).findAll();
    }

    @Test
    void returnsEmptyStudentList() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.findAll(null).isEmpty());
    }

    @Test
    void filtersStudentsByMajor() {
        when(repository.findByMajor("Computer Science"))
                .thenReturn(List.of(student));

        List<StudentResponse> result =
                service.findAll("Computer Science");

        assertEquals(1, result.size());
        assertEquals("Computer Science", result.get(0).getMajor());

        verify(repository).findByMajor("Computer Science");
    }

    @Test
    void returnsExistingStudent() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(student));

        StudentResponse result = service.findById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Test Student", result.getName());
        assertEquals("Computer Science", result.getMajor());
    }

    @Test
    void createsStudent() {
        StudentRequest request = mock(StudentRequest.class);

        when(request.getName()).thenReturn("New Student");
        when(request.getMajor()).thenReturn("Mathematics");

        when(repository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = service.create(request);

        assertEquals("New Student", result.getName());
        assertEquals("Mathematics", result.getMajor());

        verify(repository).save(any(Student.class));
    }

    @Test
    void createsStudentWithCourses() {
        StudentRequest request = mock(StudentRequest.class);

        Course course = new Course(
                "Software Testing",
                1L,
                30,
                "MCS 339",
                new HashSet<>()
        );

        course.setId(1L);

        when(request.getCourses()).thenReturn(Set.of(1L));

        when(courseRepository.findAllById(Set.of(1L)))
                .thenReturn(List.of(course));

        when(repository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = service.create(request);

        assertTrue(result.getCourses().isPresent());
        assertTrue(result.getCourses().get().contains(course));

        verify(courseRepository).findAllById(Set.of(1L));
    }

    @Test
    void updatesExistingStudent() {
        StudentRequest request = mock(StudentRequest.class);

        when(request.getName()).thenReturn("Updated Student");
        when(request.getMajor()).thenReturn("Information Technology");

        when(repository.findById(1L))
                .thenReturn(Optional.of(student));

        when(repository.save(student)).thenReturn(student);

        Student result = service.update(1L, request);

        assertEquals("Updated Student", result.getName());
        assertEquals("Information Technology", result.getMajor());

        verify(repository).save(student);
    }

    @Test
    void rejectsUpdateOfMissingStudent() {
        StudentRequest request = mock(StudentRequest.class);

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                NullStudentException.class,
                () -> service.update(99L, request)
        );

        verify(repository, never()).save(any(Student.class));
    }

    @Test
    void deletesExistingStudent() {
        when(repository.existsById(1L)).thenReturn(true);

        assertTrue(service.delete(1L));

        verify(repository).deleteById(1L);
    }

    @Test
    void rejectsDeletionOfMissingStudent() {
        when(repository.existsById(99L)).thenReturn(false);

        assertFalse(service.delete(99L));

        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void exportsEmptyCsvWithHeader() {
        when(repository.findAll()).thenReturn(List.of());

        assertEquals(
                "id,name,major,gpa,dateOfBirth\n",
                service.exportCsv()
        );
    }

    @Test
    void exportsStudentToCsv() {
        when(repository.findAll()).thenReturn(List.of(student));

        String result = service.exportCsv();

        assertTrue(result.startsWith(
                "id,name,major,gpa,dateOfBirth\n"
        ));

        assertTrue(result.contains(
                "1,Test Student,Computer Science,"
        ));

        assertEquals(2, result.lines().count());
    }

    @Test
    void includesCourseNamesInStudentResponse() {
        Course course = new Course(
                "Software Testing",
                1L,
                30,
                "MCS 339",
                new HashSet<>()
        );

        student.setCourses(new HashSet<>(Set.of(course)));

        when(repository.findById(1L))
                .thenReturn(Optional.of(student));

        StudentResponse result = service.findById(1L);

        assertEquals(Set.of("Software Testing"), result.getCourses());
    }
}