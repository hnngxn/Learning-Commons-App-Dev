package com.group3.learningcommonsproject.mapper;

import com.group3.learningcommonsproject.dto.StaffInfoDto;
import com.group3.learningcommonsproject.entity.StaffInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Maps staff records between their JPA entity and API data-transfer representation.
 */
@Mapper(componentModel = "spring")
public interface StaffInfoMapper {
    /**
     * Converts a staff entity to a DTO.
     *
     * @param staffInfo entity to convert
     * @return the corresponding DTO
     */
    StaffInfoDto toDto(StaffInfo staffInfo);

    /**
     * Creates a staff entity from a DTO without copying its identifier.
     *
     * @param staffInfoDto DTO containing the source data
     * @return a new entity populated with the mapped fields
     */
    // Staff details updates must preserve program memberships.
    @Mapping(target = "programs", ignore = true)
    @Mapping(target = "id", ignore = true)
    StaffInfo toEntity(StaffInfoDto staffInfoDto);


    /**
     * Copies DTO fields onto an existing entity while retaining its identifier.
     *
     * @param staffInfoDto DTO containing the source data
     * @param staffInfo entity to update
     */
    // Staff details updates must preserve program memberships.
    @Mapping(target = "programs", ignore = true)
    @Mapping(target = "id", ignore = true)
    void update(StaffInfoDto staffInfoDto, @MappingTarget StaffInfo staffInfo);
}
