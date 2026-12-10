package com.pioneers.jpa.repositories.addresses;

import java.util.UUID;

import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.pioneers.jpa.models.entities.Address;

/**
 * Spring Data repository for addresses. Deletion archives an address.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.models.entities.Address
 */
@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {

    /**
     * Archives an address by identifier.
     *
     * @param id address ID; must not be null
     */
    @Transactional
    @Modifying
    @Query(value = "UPDATE Address s SET s.isArchived = TRUE WHERE s.id = :id")
    void deleteById(@Param("id") @NonNull UUID id);
}
