package com.pioneers.jpa.controllers;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pioneers.jpa.models.dtos.requests.StudentLogin;
import com.pioneers.jpa.models.dtos.requests.StudentRegister;
import com.pioneers.jpa.models.dtos.responses.GenericResponse;
import com.pioneers.jpa.services.students.AuthStudentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * API endpoints for student registration, login, and logout.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.services.students.AuthStudentService
 */
@Slf4j
@RestController
@RequestMapping("auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthStudentService authStudentService;

    /**
     * API that registers a student in our system.
     *
     * @param studentRegisterRequest registration details
     * @return confirmation message
     */
    @PostMapping("signup")
    public String registerStudentApi(
            @RequestBody final StudentRegister studentRegisterRequest
    ) {
        final String methodName = "registerStudentApi";
        log.info("{}, Implementing Registration flow for [{}]", methodName, studentRegisterRequest.email());

        authStudentService.signup(studentRegisterRequest);

        log.info("{}, Successfully registered student with email [{}]", methodName, studentRegisterRequest.email());

        return "Successfully registered student with email: " + studentRegisterRequest.email();
    }

    /**
     * API that logs a student in.
     *
     * @param studentLoginRequest login credentials
     * @return confirmation message
     */
    @PostMapping("login")
    public String loginApi(@RequestBody @Valid StudentLogin studentLoginRequest) {
        authStudentService.login(studentLoginRequest);

        return "Student with email: " + studentLoginRequest.email() + " logged in successfully!!";
    }

    /**
     * API that logs a student out.
     *
     * @param email student email
     * @return confirmation message
     */
    @PostMapping("logout")
    public String logoutApi(@RequestParam final String email) {
        authStudentService.logout(email);

        return "Successfully logged out!";
    }

    // TODO: Apply the validation for this API

    /**
     * Registers multiple students.
     *
     * @param studentRegisterRequests students to register
     * @return batch registration result
     */
    @PostMapping("saveAll")
    public GenericResponse<?> saveAllApi(@RequestBody List<StudentRegister> studentRegisterRequests) {
        return authStudentService.saveAll(studentRegisterRequests);
    }
}
