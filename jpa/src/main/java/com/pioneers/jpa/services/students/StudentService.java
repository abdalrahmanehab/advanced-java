package com.pioneers.jpa.services.students;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import com.pioneers.jpa.errors.exceptions.StudentException;
import com.pioneers.jpa.models.dtos.requests.StudentUpdate;
import com.pioneers.jpa.models.dtos.responses.StudentResponse;

/**
 * Contract for student queries and lifecycle operations.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.controllers.StudentController
 */
public interface StudentService {

    /**
     * Finds students ordered by age.
     *
     * @return students in age order
     * @throws StudentException if the requested student data is unavailable or the operation fails
     */
    List<StudentResponse> findAllSortedByAge() throws StudentException;

    /**
     * Finds a student by ID.
     *
     * @param id student ID
     * @return matching student
     * @throws StudentException if the requested student data is unavailable or the operation fails
     */
    StudentResponse findById(UUID id) throws StudentException;

    /**
     * Finds the earliest registered student.
     *
     * @return first registered student
     * @throws StudentException if the requested student data is unavailable or the operation fails
     */
    StudentResponse findFirstRegisteredStudent() throws StudentException;

    /**
     * Finds students who passed.
     *
     * @return students who passed
     * @throws StudentException if the requested student data is unavailable or the operation fails
     */
    Collection<StudentResponse> findAllSucceeded() throws StudentException;

    /**
     * Finds students by full name.
     *
     * @param fullName name to match
     * @return matching students
     * @throws StudentException if the requested student data is unavailable or the operation fails
     */
    List<StudentResponse> findAllByFullName(String fullName) throws StudentException;

    /**
     * Updates a student.
     *
     * @param id                   student ID
     * @param studentUpdateRequest new student details
     * @throws StudentException if the requested student data is unavailable or the operation fails
     */
    void update(UUID id, StudentUpdate studentUpdateRequest) throws StudentException;

    /**
     * Archives a student.
     *
     * @param id student ID
     * @throws StudentException if the requested student data is unavailable or the operation fails
     */
    void deleteById(UUID id) throws StudentException;

    /**
     * Archives all students.
     */
    void deleteAll();
}
