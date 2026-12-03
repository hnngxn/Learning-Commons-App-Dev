package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.dto.StaffInfoDto;
import com.group3.learningcommonsproject.errorResponses.BadRequest;
import com.group3.learningcommonsproject.errorResponses.ResourceNotFoundException;
import com.group3.learningcommonsproject.mapper.StaffInfoMapper;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Performs staff-record validation, persistence, and entity/DTO conversion.
 */
@Service
@AllArgsConstructor
public class StaffInfoService {
    private final StaffInfoRepository staffInfoRepository;
    private final StaffInfoMapper staffInfoMapper;

    /**
     * Creates a staff record after checking the required fields.
     *
     * @param data staff information to create
     * @return the saved staff information
     * @throws BadRequest if any required staff field is missing
     */
    @Transactional
    public StaffInfoDto createStaffInfo(StaffInfoDto data) {
        var staffInfo = staffInfoMapper.toEntity(data);
        //region if(staffInfo == null(){throw new BadRequest}
        if (staffInfo.getFullName() == null ||
                staffInfo.getEmail() == null ||
                staffInfo.getPosition1() == null ||
                staffInfo.getSupervisor1() == null ||
                staffInfo.getCurrentPoints() == null) {
            throw new BadRequest("Make sure all fields except position 2 and supervisor 2 are filled in!");
        }
        //endregion

        staffInfoRepository.save(staffInfo);
        return staffInfoMapper.toDto(staffInfo);
    }

    /**
     * Updates an existing staff record with the supplied DTO values.
     *
     * @param id identifier of the staff record to update
     * @param data DTO containing the updated staff information
     * @return the updated staff information
     * @throws BadRequest if {@code data} is null
     * @throws ResourceNotFoundException if no staff record has the identifier
     */
    @Transactional
    public StaffInfoDto updateStaffInfo(Long id, StaffInfoDto data) {
        if (data == null) throw new BadRequest("Nothing Exists!");

        var staffInfo = staffInfoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException());
        staffInfoMapper.update(data, staffInfo);
        staffInfoRepository.save(staffInfo);
        return staffInfoMapper.toDto(staffInfo);
    }

    /**
     * Deletes a staff record.
     *
     * @param id identifier of the staff record to delete
     * @throws ResourceNotFoundException if no staff record has the identifier
     */
    @Transactional
    public void deleteStaffInfo(Long id) {
        var staffInfo = staffInfoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException());

        staffInfoRepository.delete(staffInfo);
    }

    /**
     * @param programId optional program filter; null includes all staff
     * @return staff DTOs without exposing lazy program associations
     */
    @Transactional
    public List<StaffInfoDto> filterStaffByProgram(Long programId) {
        var employees = programId == null ? staffInfoRepository.findAll()
                : staffInfoRepository.findByPrograms_Id(programId);
        return employees.stream().map(staffInfoMapper::toDto).toList();
    }

    public List<StaffInfoDto> getAllStaffInfo(String sortBy) {

        String sortProperty = switch (sortBy) {
            case "employeeId" -> "id";
            default -> sortBy;
        };

        return staffInfoRepository.findAll(
                        Sort.by(Sort.Direction.ASC, sortProperty)
                )
                .stream()
                .map(staffInfoMapper::toDto)
                .toList();
    }
}
