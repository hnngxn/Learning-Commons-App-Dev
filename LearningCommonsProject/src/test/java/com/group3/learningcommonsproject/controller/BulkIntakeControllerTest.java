package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.entity.PointEvent;
import com.group3.learningcommonsproject.entity.Program;
import com.group3.learningcommonsproject.entity.StaffInfo;
import com.group3.learningcommonsproject.repository.PointEventRepository;
import com.group3.learningcommonsproject.repository.ProgramRepository;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import com.group3.learningcommonsproject.service.BulkIntakeService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BulkIntakeControllerTest {

    private final BulkIntakeService bulkIntakeService = mock(BulkIntakeService.class);
    private final PointEventRepository pointEvents = mock(PointEventRepository.class);
    private final StaffInfoRepository staff = mock(StaffInfoRepository.class);
    private final ProgramRepository programs = mock(ProgramRepository.class);
    private final BulkIntakeController controller = new BulkIntakeController(
            bulkIntakeService, pointEvents, staff, programs
    );

    @Test
    void showFormLoadsOptionsAndFiltersStaffByProgramPositionAndName() {
        Program peerProgram = program(7L, "Peer Tutoring");
        Program deskProgram = program(8L, "Front Desk");
        StaffInfo alice = staffMember("Alice Example", "Tutor", "Desk", peerProgram);
        StaffInfo alex = staffMember("Alex Other", "Peer Mentor", "Tutor", peerProgram);
        StaffInfo alina = staffMember("Alina Example", "Tutor", null, deskProgram);
        when(staff.findAll(any(Sort.class))).thenReturn(List.of(alice, alex, alina));
        when(programs.findAll(any(Sort.class))).thenReturn(List.of(peerProgram, deskProgram));
        PointEvent event = new PointEvent();
        when(pointEvents.findByActiveTrue(any(Sort.class))).thenReturn(List.of(event));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.showForm(7L, "Tutor", " al ", model);

        assertEquals("bulk-intake", view);
        assertEquals(List.of(alice, alex), model.get("staff"));
        assertEquals(List.of("Desk", "Peer Mentor", "Tutor"), model.get("positions"));
        assertEquals(List.of(peerProgram, deskProgram), model.get("programs"));
        assertEquals(List.of(event), model.get("events"));
        assertEquals(7L, model.get("program"));
        assertEquals("Tutor", model.get("position"));
        assertEquals(" al ", model.get("name"));
        assertEquals(List.of(), model.get("selectedIds"));
        verify(staff).findAll(Sort.by("fullName"));
        verify(programs).findAll(Sort.by("programName"));
        verify(pointEvents).findByActiveTrue(Sort.by("eventType", "eventName"));
    }

    @Test
    void submitRedirectsAndSetsFlashMessageOnSuccess() {
        List<Long> staffIds = List.of(1L, 2L);
        LocalDate eventDate = LocalDate.of(2026, 12, 4);
        when(bulkIntakeService.submitForAll(
                staffIds, 3L, 5, eventDate, "Good work", "Supervisor"
        )).thenReturn(2);
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String view = controller.submit(
                staffIds, 3L, 5, eventDate, "Good work", "Supervisor",
                new ExtendedModelMap(), redirect
        );

        assertEquals("redirect:/admin/bulk", view);
        assertEquals("Saved 2 entries.", redirect.getFlashAttributes().get("message"));
        verify(bulkIntakeService).submitForAll(
                staffIds, 3L, 5, eventDate, "Good work", "Supervisor"
        );
    }

    @Test
    void submitReturnsFormAndRestoresValuesWhenServiceRejectsRequest() {
        List<Long> staffIds = List.of(4L, 5L);
        LocalDate eventDate = LocalDate.of(2026, 12, 4);
        when(bulkIntakeService.submitForAll(
                staffIds, 3L, 5, eventDate, "details", "Reviewer"
        )).thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid selection"));
        when(staff.findAll(any(Sort.class))).thenReturn(List.of());
        when(programs.findAll(any(Sort.class))).thenReturn(List.of());
        when(pointEvents.findByActiveTrue(any(Sort.class))).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String view = controller.submit(
                staffIds, 3L, 5, eventDate, "details", "Reviewer", model, redirect
        );

        assertEquals("bulk-intake", view);
        assertEquals("Invalid selection", model.get("error"));
        assertEquals(staffIds, model.get("selectedIds"));
        assertEquals(3L, model.get("pointEventId"));
        assertEquals(5, model.get("points"));
        assertEquals(eventDate, model.get("eventDate"));
        assertEquals("details", model.get("comments"));
        assertEquals("Reviewer", model.get("enteredBy"));
        assertTrue(redirect.getFlashAttributes().isEmpty());
    }

    private static Program program(Long id, String name) {
        Program program = new Program();
        program.setId(id);
        program.setProgramName(name);
        return program;
    }

    private static StaffInfo staffMember(String name, String position1, String position2,
                                         Program program) {
        StaffInfo member = new StaffInfo();
        member.setFullName(name);
        member.setPosition1(position1);
        member.setPosition2(position2);
        member.setPrograms(Set.of(program));
        return member;
    }
}
