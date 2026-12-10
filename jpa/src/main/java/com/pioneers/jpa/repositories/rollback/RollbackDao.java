package com.pioneers.jpa.repositories.rollback;

import java.sql.SQLException;

import liquibase.exception.LiquibaseException;

/**
 * Contract for database changeset rollback.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.services.RollbackService
 */
public interface RollbackDao {

    /**
     * Reverts Liquibase changesets.
     *
     * @param steps number of changesets to revert
     * @throws SQLException       if database access fails
     * @throws LiquibaseException if rollback fails
     */
    void rollback(int steps) throws SQLException, LiquibaseException;
}
