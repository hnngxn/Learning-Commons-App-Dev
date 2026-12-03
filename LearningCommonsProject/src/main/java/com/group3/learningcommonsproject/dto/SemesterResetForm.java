package com.group3.learningcommonsproject.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Editable roster choices; omitted staff never become implicit reset selections. */
@Getter
@Setter
public class SemesterResetForm {
    private Integer year;
    private SemesterPointResetRequest.SemesterTerm term;
    private Map<Long, Choice> choices = new LinkedHashMap<>();

    /** A continuing employee's starting balance, or explicit exclusion from this reset. */
    public enum Choice {
        /** Continue at 70 points. */ RETURNING,
        /** Start at 65 points. */ NEW,
        /** Keep the staff balance unchanged and omit from this reset. */ NOT_CONTINUING
    }

    /**
     * Converts explicit continuing choices to the existing transactional reset contract.
     * @return reset request excluding staff marked not continuing
     */
    public SemesterPointResetRequest toRequest() {
        if (choices == null || choices.entrySet().stream().anyMatch(entry ->
                entry.getKey() == null || entry.getKey() <= 0 || entry.getValue() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a status for each staff member.");
        }
        var selected = choices.entrySet().stream()
                .filter(entry -> entry.getValue() != Choice.NOT_CONTINUING)
                .map(entry -> new SemesterPointResetRequest.EmployeeSelection(entry.getKey(),
                        entry.getValue() == Choice.NEW ? SemesterPointResetRequest.EmployeeStatus.NEW
                                : SemesterPointResetRequest.EmployeeStatus.RETURNING)).toList();
        return new SemesterPointResetRequest(year, term, selected);
    }
}
