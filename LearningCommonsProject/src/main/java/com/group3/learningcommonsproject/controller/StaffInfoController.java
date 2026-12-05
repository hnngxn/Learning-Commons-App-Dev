package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.StaffInfoDto;


import com.group3.learningcommonsproject.service.StaffInfoService;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Exposes REST endpoints for listing and managing staff information.
 */
@RequiredArgsConstructor
@RestController
@Validated
@RequestMapping("/api/staff-information")
public class StaffInfoController {

    private final StaffInfoService staffInfoService;

    /**
     * Lists staff records sorted by the requested supported property.
     *
     * @param sortBy sort key: {@code fullName}, {@code email}, or {@code employeeId}
     * @return staff records in ascending order
     * @throws ResponseStatusException if {@code sortBy} is unsupported
     */
    @GetMapping
    public List<StaffInfoDto> getAllStaffInfo(
            @RequestParam(required = false, defaultValue = "fullName")
            String sortBy
    ) {
        if (!sortBy.matches("^(fullName|email|employeeId)$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sortBy parameter"
            );
        }
        return staffInfoService.getAllStaffInfo(sortBy);
    }

    @GetMapping("/filter")
    public List<StaffInfoDto> filterStaffByProgram(@RequestParam(required = false) Long programId) {
        return staffInfoService.filterStaffByProgram(programId);
    }

    /**
     * Creates a staff record from a validated request.
     *
     * @param data validated staff details
     * @return the created staff record
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffInfoDto createStaffInfo(@Valid @RequestBody StaffInfoDto data) {
        return staffInfoService.createStaffInfo(data);
    }

    /**
     * Updates a staff record from a validated request.
     *
     * @param id identifier of the staff record to update
     * @param data validated staff details
     * @return the updated staff record
     */
    @PutMapping("/{id}")
    public StaffInfoDto updateStaffInfo(
            @PathVariable Long id,
            @Valid @RequestBody StaffInfoDto data
    ) {
        return staffInfoService.updateStaffInfo(id, data);
    }

    /**
     * Deletes a staff record.
     *
     * @param id identifier of the staff record to delete
     * @return an empty response with HTTP 204 status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStaffInfo(@PathVariable Long id) {
        staffInfoService.deleteStaffInfo(id);

        return ResponseEntity.noContent().build();
    }
}