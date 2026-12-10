package com.pioneers.jpa.controllers;

import java.sql.SQLException;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pioneers.jpa.services.RollbackService;

import liquibase.exception.LiquibaseException;
import lombok.RequiredArgsConstructor;

/**
 * API endpoint for reverting Liquibase changesets.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.services.RollbackService
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("liquibase")
public class RollbackController {

    private final RollbackService rollbackService;

    /**
     * Reverts Liquibase changesets.
     *
     * @param steps number of changesets to revert
     * @throws SQLException       if database access fails
     * @throws LiquibaseException if rollback fails
     */
    @PostMapping("rollback")
    public void rollback(@RequestParam final int steps) throws SQLException, LiquibaseException {
        rollbackService.rollback(steps);
    }
}
