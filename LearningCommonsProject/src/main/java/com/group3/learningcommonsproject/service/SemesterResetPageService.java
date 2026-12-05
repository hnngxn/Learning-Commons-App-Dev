package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.dto.SemesterPointResetRequest.SemesterTerm;
import com.group3.learningcommonsproject.dto.SemesterResetForm;
import com.group3.learningcommonsproject.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Builds detached display snapshots for the semester reset form and saved receipt. */
@Service
@Transactional(readOnly = true)
public class SemesterResetPageService {
    private final StaffInfoRepository staff;
    private final SemesterPointResetRepository resets;
    private final SemesterPointResetEntryRepository entries;

    /**
     * @param staff shared staff roster
     * @param resets saved semester headers
     * @param entries reset audit rows
     */
    public SemesterResetPageService(StaffInfoRepository staff, SemesterPointResetRepository resets,
            SemesterPointResetEntryRepository entries) {
        this.staff = staff;
        this.resets = resets;
        this.entries = entries;
    }

    /** @return full roster, including programs and both positions, sorted by name then ID */
    public List<RosterRow> roster() {
        return staff.findAll(Sort.by("fullName", "id")).stream().map(person -> {
            List<String> positions = java.util.stream.Stream.of(person.getPosition1(), person.getPosition2())
                    .filter(value -> value != null && !value.isBlank()).distinct().toList();
            var programs = person.getPrograms().stream()
                    .sorted(java.util.Comparator.comparing(program -> program.getProgramName())).toList();
            return new RosterRow(person.getId(), person.getFullName(), positions,
                    programs.stream().map(program -> program.getProgramName()).toList(),
                    programs.stream().map(program -> program.getId()).collect(Collectors.toSet()),
                    person.getCurrentPoints());
        }).toList();
    }

    /** @return latest persisted reset label, or a truthful placeholder before the first reset */
    public String currentSemester() {
        return resets.findTopByOrderByResetAtDescIdDesc()
                .map(reset -> reset.getSemesterTerm() + " " + reset.getSemesterYear())
                .orElse("No semester reset recorded");
    }

    /**
     * Suggests the following term and initializes every current employee as returning.
     * @param roster current display roster
     * @return editable form with explicit choices for every staff member
     */
    public SemesterResetForm newForm(List<RosterRow> roster) {
        var latest = resets.findTopByOrderByResetAtDescIdDesc();
        LocalDate today = LocalDate.now();
        SemesterTerm current = latest.map(reset -> SemesterTerm.valueOf(reset.getSemesterTerm()))
                .orElse(today.getMonthValue() <= 4 ? SemesterTerm.SPRING
                        : today.getMonthValue() <= 7 ? SemesterTerm.SUMMER : SemesterTerm.FALL);
        int year = latest.map(reset -> reset.getSemesterYear()).orElse(today.getYear());
        SemesterResetForm form = new SemesterResetForm();
        form.setTerm(current == SemesterTerm.SPRING ? SemesterTerm.SUMMER
                : current == SemesterTerm.SUMMER ? SemesterTerm.FALL : SemesterTerm.SPRING);
        form.setYear(current == SemesterTerm.FALL ? year + 1 : year);
        roster.forEach(row -> form.getChoices().put(row.id(), SemesterResetForm.Choice.RETURNING));
        return form;
    }

    /**
     * Reads saved balances rather than recalculating a receipt from current staff totals.
     * @param id saved reset identifier
     * @return immutable receipt snapshot
     */
    public Receipt receipt(Long id) {
        var reset = resets.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Semester reset not found."));
        var rows = entries.findByReset_IdOrderByStaff_Id(id).stream().map(entry ->
                new ReceiptRow(entry.getStaff().getFullName(), entry.getEmployeeStatus(),
                        entry.getPreviousPoints(), entry.getStartingPoints())).toList();
        return new Receipt(reset.getId(), reset.getSemesterYear(), reset.getSemesterTerm(), reset.getResetAt(), rows);
    }

    /**
     * Display row detached from JPA so templates need no lazy-loading queries.
     * @param id staff identifier
     * @param fullName display name
     * @param positions nonblank first and second positions
     * @param programs current program names
     * @param programIds IDs used by the browser's program filter
     * @param currentPoints current balance, possibly unrecorded
     */
    public record RosterRow(Long id, String fullName, List<String> positions, List<String> programs,
            Set<Long> programIds, Integer currentPoints) { }

    /**
     * Persisted reset header and employee audit rows.
     * @param id saved reset identifier
     * @param year semester year
     * @param term stored semester name
     * @param resetAt save time
     * @param rows saved employee transitions
     */
    public record Receipt(Long id, int year, String term, Instant resetAt, List<ReceiptRow> rows) { }

    /**
     * Before/after values recorded at reset time, independent of later point entries.
     * @param fullName current staff display name
     * @param status saved NEW or RETURNING category
     * @param previousPoints balance before reset
     * @param startingPoints balance assigned by this reset
     */
    public record ReceiptRow(String fullName, String status, int previousPoints, int startingPoints) { }
}
