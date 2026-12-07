import { describe, it, expect, vi, beforeEach } from 'vitest';
import { StudentService } from './StudentService';
import { apiFetch } from '../lab/labConfig';

vi.mock('../lab/labConfig', () => ({
    apiFetch: vi.fn()
}));

const mockApiFetch = vi.mocked(apiFetch);

describe('StudentService', () => {

    beforeEach(() => {
        vi.resetAllMocks();
    });

    it('retrieves all students', async () => {
        const students = [
            { id: 1, name: 'Test Student' }
        ];

        mockApiFetch.mockResolvedValue(
            new Response(JSON.stringify(students), { status: 200 })
        );

        expect(await StudentService.getAllStudents())
            .toEqual(students);

        expect(mockApiFetch).toHaveBeenCalledWith('/api/students');
    });

    it('returns an empty student list', async () => {
        mockApiFetch.mockResolvedValue(
            new Response('[]', { status: 200 })
        );

        expect(await StudentService.getAllStudents()).toEqual([]);
    });

    it('adds a student', async () => {
        const student = {
            name: 'New Student',
            major: 'Computer Science'
        };

        mockApiFetch.mockResolvedValue(
            new Response('Student created', { status: 201 })
        );

        expect(await StudentService.addStudent(student))
            .toBe('Student created');

        expect(mockApiFetch).toHaveBeenCalledWith(
            '/api/students',
            {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(student)
            }
        );
    });

    it('updates an existing student', async () => {
        const student = {
            name: 'Updated Student'
        };

        mockApiFetch.mockResolvedValue(
            new Response('Student updated', { status: 200 })
        );

        expect(await StudentService.updateStudent(1, student))
            .toBe('Student updated');

        expect(mockApiFetch).toHaveBeenCalledWith(
            '/api/students/1',
            {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(student)
            }
        );
    });

    it('deletes an existing student', async () => {
        mockApiFetch.mockResolvedValue(
            new Response(null, { status: 204 })
        );

        await StudentService.deleteStudent(1);

        expect(mockApiFetch).toHaveBeenCalledWith(
            '/api/students/1',
            { method: 'DELETE' }
        );
    });

    it('propagates network errors', async () => {
        mockApiFetch.mockRejectedValue(
            new Error('Network error')
        );

        await expect(StudentService.getAllStudents())
            .rejects.toThrow('Network error');
    });
});