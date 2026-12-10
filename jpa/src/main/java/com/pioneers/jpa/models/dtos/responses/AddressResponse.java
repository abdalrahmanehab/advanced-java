package com.pioneers.jpa.models.dtos.responses;

import lombok.Builder;

/**
 * Address details returned to API clients.
 *
 * @author abdelaziz
 * @param country         country name
 * @param governance      governorate or region
 * @param city            city name
 * @param street          street name
 * @param buildingNumber  building number
 * @param floorNumber     floor number
 * @param apartmentNumber apartment number
 */
@Builder
public record AddressResponse(
        String country,
        String governance,
        String city,
        String street,
        int buildingNumber,
        int floorNumber,
        int apartmentNumber
) {
}
