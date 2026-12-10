package com.pioneers.jpa.services;

import java.sql.SQLException;

import org.springframework.stereotype.Service;

import com.pioneers.jpa.repositories.rollback.RollbackDao;

import liquibase.exception.LiquibaseException;
import lombok.RequiredArgsConstructor;

/**
 * Delegates database changeset rollback to the rollback DAO.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.repositories.rollback.RollbackDao
 */
@Service
@RequiredArgsConstructor
public class RollbackService {

    private final RollbackDao rollbackDao;

    /**
     * Reverts Liquibase changesets.
     *
     * @param steps number of changesets to revert
     * @throws SQLException       if database access fails
     * @throws LiquibaseException if rollback fails
     */
    public void rollback(final int steps) throws SQLException, LiquibaseException {
        rollbackDao.rollback(steps);
    }
}
