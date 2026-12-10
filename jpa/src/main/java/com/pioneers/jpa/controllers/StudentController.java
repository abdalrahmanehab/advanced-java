package com.pioneers.jpa.controllers;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pioneers.jpa.models.dtos.requests.StudentUpdate;
import com.pioneers.jpa.models.dtos.responses.StudentResponse;
import com.pioneers.jpa.services.students.StudentService;

import lombok.RequiredArgsConstructor;

/**
 * API endpoints for reading, updating, and archiving students.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.services.students.StudentService
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("student")
public class StudentController {

    private final StudentService studentService;

    /**
     * API that returns students sorted by age ASC.
     *
     * @return students in age order
     */
    @GetMapping("findAll")
    public List<StudentResponse> findAllStudentsApi() {
        return studentService.findAllSortedByAge();
    }

    /**
     * API that finds a student by ID.
     *
     * @param id student ID
     * @return matching student
     */
    @GetMapping("findById/{id}")
    public StudentResponse findByIdApi(@PathVariable UUID id) {
        return studentService.findById(id);
    }

    /**
     * API that finds the first registered student.
     *
     * @return first registered student
     */
    @GetMapping("findFirstRegistered")
    public StudentResponse findFirstRegisteredApi() {
        return studentService.findFirstRegisteredStudent();
    }

    /**
     * API that finds students who passed the exam with 50%.
     *
     * @return students who passed
     */
    @GetMapping("findAllSucceededStudents")
    public Collection<StudentResponse> findAllSucceededStudentsApi() {
        return studentService.findAllSucceeded();
    }

    /**
     * API that finds students with the given full name.
     *
     * @param fullName full name to search
     * @return matching students
     */
    @GetMapping("findAllByFullName")
    public Collection<StudentResponse> findAllStudentsByFullNameApi(@RequestParam String fullName) {
        return studentService.findAllByFullName(fullName);
    }

    /**
     * API that updates a student.
     *
     * @param id                   student ID
     * @param studentUpdateRequest new student details
     * @return confirmation message
     */
    @PutMapping("update/{id}")
    public String updateApi(@PathVariable UUID id, @RequestBody StudentUpdate studentUpdateRequest) {
        studentService.update(id, studentUpdateRequest);

        return "Successfully updated student with email: " + studentUpdateRequest.email();
    }

    /**
     * API that archives a student from our system.
     *
     * @param id student ID
     * @return confirmation message
     */
    @DeleteMapping("delete")
    public String deleteApi(@RequestParam UUID id) {
        final StudentResponse studentResponse = studentService.findById(id);

        studentService.deleteById(id);

        return "Successfully deleted student with email: " + studentResponse.email();
    }

    /**
     * API that archives all students in our system.
     *
     * @return confirmation message
     */
    @DeleteMapping("deleteAll")
    public String deleteAllApi() {
        studentService.deleteAll();

        return "Successfully deleted all students";
    }
}
