import { describe, it, expect, vi, beforeEach } from 'vitest';
import { CourseService } from './CourseService';
import { apiFetch } from '../lab/labConfig';

vi.mock('../lab/labConfig', () => ({
    apiFetch: vi.fn()
}));

const mockApiFetch = vi.mocked(apiFetch);

describe('CourseService', () => {

    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('retrieves all courses successfully', async () => {
        const courses = [
            { id: 1, name: 'Software Testing' }
        ];

        mockApiFetch.mockResolvedValue(
            new Response(JSON.stringify(courses), { status: 200 })
        );

        expect(await CourseService.getAllCourses()).toEqual(courses);
        expect(mockApiFetch).toHaveBeenCalledWith('/api/courses');
    });

    it('throws an error when loading courses fails', async () => {
        mockApiFetch.mockResolvedValue(
            new Response('', { status: 500 })
        );

        await expect(CourseService.getAllCourses())
            .rejects.toThrow('Failed to load courses');
    });

    it('adds a student to a course', async () => {
        mockApiFetch.mockResolvedValue(
            new Response('Student added', { status: 200 })
        );

        expect(await CourseService.addStudentToCourse(1, 2))
            .toBe('Student added');

        expect(mockApiFetch).toHaveBeenCalledWith(
            '/api/courses/addStudent/1',
            {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: '2'
            }
        );
    });

    it('throws an error when enrollment fails', async () => {
        mockApiFetch.mockResolvedValue(
            new Response('Course is full', { status: 409 })
        );

        await expect(CourseService.addStudentToCourse(1, 2))
            .rejects.toThrow('Course is full');
    });

    it('removes a student from a course', async () => {
        mockApiFetch.mockResolvedValue(
            new Response('Student removed', { status: 200 })
        );

        expect(await CourseService.removeStudentFromCourse(1, 2))
            .toBe('Student removed');

        expect(mockApiFetch).toHaveBeenCalledWith(
            '/api/courses/removeStudent/1',
            {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: '2'
            }
        );
    });

    it('throws an error when student removal fails', async () => {
        mockApiFetch.mockResolvedValue(
            new Response('Student not in that course', { status: 409 })
        );

        await expect(CourseService.removeStudentFromCourse(1, 2))
            .rejects.toThrow('Student not in that course');
    });

    it('retrieves the enrollment count', async () => {
        mockApiFetch.mockResolvedValue(
            new Response('5', { status: 200 })
        );

        expect(await CourseService.getEnrollmentCount(1)).toBe(5);

        expect(mockApiFetch).toHaveBeenCalledWith(
            '/api/courses/getEnrollment/1'
        );
    });

    it('returns negative one when enrollment retrieval fails', async () => {
        mockApiFetch.mockResolvedValue(
            new Response('', { status: 404 })
        );

        expect(await CourseService.getEnrollmentCount(99)).toBe(-1);
    });

    it('creates a course', async () => {
        const course = { name: 'New Course', maxSize: 30 };

        mockApiFetch.mockResolvedValue(
            new Response('Course created', { status: 201 })
        );

        expect(await CourseService.addCourse(course))
            .toBe('Course created');

        expect(mockApiFetch).toHaveBeenCalledWith(
            '/api/courses',
            {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(course)
            }
        );
    });

    it('updates a course', async () => {
        const course = { name: 'Updated Course' };

        mockApiFetch.mockResolvedValue(
            new Response('Course updated', { status: 200 })
        );

        expect(await CourseService.updateCourse(1, course))
            .toBe('Course updated');

        expect(mockApiFetch).toHaveBeenCalledWith(
            '/api/courses/1',
            {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(course)
            }
        );
    });

    it('deletes a course', async () => {
        mockApiFetch.mockResolvedValue(
            new Response(null, { status: 204 })
        );

        await CourseService.deleteCourse(1);

        expect(mockApiFetch).toHaveBeenCalledWith(
            '/api/courses/1',
            { method: 'DELETE' }
        );
    });
});