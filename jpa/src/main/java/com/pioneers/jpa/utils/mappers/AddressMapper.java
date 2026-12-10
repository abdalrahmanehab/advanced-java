package com.pioneers.jpa.utils.mappers;

import java.util.Optional;

import com.pioneers.jpa.models.dtos.requests.AddressRequest;
import com.pioneers.jpa.models.dtos.responses.AddressResponse;
import com.pioneers.jpa.models.entities.Address;

/**
 * Converts between address requests, entities, and responses.
 *
 * @author abdelaziz
 * @see com.pioneers.jpa.models.entities.Address
 */
public final class AddressMapper {
    private AddressMapper() {
        throw new AssertionError("Cannot be instantiated");
    }

    /**
     * Maps a request to a new address entity.
     *
     * @param addressRequest address details
     * @return new address entity
     */
    public static Address toAddress(final AddressRequest addressRequest) {
        return Address.builder()
                .country(addressRequest.country())
                .governance(addressRequest.governance())
                .city(addressRequest.city())
                .street(addressRequest.street())
                .buildingNumber(addressRequest.buildingNumber())
                .floorNumber(addressRequest.floor())
                .apartmentNumber(addressRequest.apartmentNumber())
                .build();
    }

    /**
     * Maps an entity to an API response.
     *
     * @param address address entity; may be null
     * @return response or an empty optional if {@code address} is null
     */
    public static Optional<AddressResponse> toAddressResponse(final Address address) {
       if (address == null) {
           return Optional.empty();
       }

        return Optional.of(AddressResponse.builder()
                .country(address.getCountry())
                .governance(address.getGovernance())
                .city(address.getCity())
                .street(address.getStreet())
                .buildingNumber(address.getBuildingNumber())
                .floorNumber(address.getFloorNumber())
                .apartmentNumber(address.getApartmentNumber())
                .build());
    }
}
