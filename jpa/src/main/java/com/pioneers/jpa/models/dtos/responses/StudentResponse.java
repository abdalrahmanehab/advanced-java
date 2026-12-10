package com.pioneers.jpa.models.dtos.responses;

import java.util.Optional;

/**
 * Student details returned to API clients.
 *
 * @author abdelaziz
 * @param fullName                student full name
 * @param age                     student age
 * @param email                   student email
 * @param score                   exam score
 * @param optionalAddressResponse address if present
 */
public record StudentResponse(
        String fullName,
        int age,
        String email,
        Float score,
        Optional<AddressResponse> optionalAddressResponse
) {
}
