package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.entity.*;
import com.group3.learningcommonsproject.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:admin-pages;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.flyway.enabled=false", "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class PointAdminPagesTest {
    @Autowired WebApplicationContext context;
    @Autowired StaffInfoRepository staff;
    @Autowired PointEventRepository events;
    @Autowired EventLogRepository logs;
    @Autowired PointReversalRepository reversals;
    @Autowired SemesterPointResetRepository resets;
    @Autowired SemesterPointResetEntryRepository resetEntries;
    @Autowired ProgramRepository programs;
    MockMvc mvc;
    StaffInfo returning;
    StaffInfo newcomer;
    StaffInfo excluded;
    EventLog original;

    @BeforeEach
    void setUp() {
        // Observe committed service writes rather than wrapping the flow in a test transaction.
        resetEntries.deleteAll(); resets.deleteAll(); reversals.deleteAll(); logs.deleteAll();
        staff.deleteAll(); programs.deleteAll(); events.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        returning = person("Returning Student", 125);
        newcomer = person("New Student", 110);
        excluded = person("Excluded Student", 90);
        Program program = new Program();
        program.setProgramName("Peer Tutoring");
        program = programs.saveAndFlush(program);
        returning.getPrograms().add(program);
        returning.setPosition2("Front Desk");
        returning = staff.saveAndFlush(returning);
        PointEvent event = new PointEvent();
        event.setEventName("Leadership"); event.setEventType("Bonus");
        event.setMinPoints(1); event.setMaxPoints(20);
        event = events.saveAndFlush(event);
        original = new EventLog();
        original.setStaff(returning); original.setPointEvent(event);
        original.setPointsApplied(5); original.setEventDate(LocalDate.of(2026, 12, 1));
        original.setBalanceAfter(125); original.setPositionAtEntry("Tutor");
        original.setEnteredBy("Supervisor");
        original = logs.saveAndFlush(original);
    }

    @Test
    void homeDashboardAndResetRosterRenderWithoutWrites() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/admin/reset")));
        mvc.perform(get("/admin/dashboard")).andExpect(status().isOk());
        mvc.perform(get("/admin/reset")).andExpect(status().isOk())
                .andExpect(view().name("semester-reset"))
                .andExpect(content().string(containsString("Returning Student")))
                .andExpect(content().string(containsString("Front Desk")))
                .andExpect(content().string(containsString("Peer Tutoring")))
                .andExpect(content().string(containsString("choices[" + returning.getId() + "]")));
        assertThat(resets.count()).isZero(); assertBalance(returning, 125);
    }

    @Test
    void historyLinksToReadOnlyReversalPreviewIncludingPeReference() throws Exception {
        mvc.perform(get("/history")).andExpect(status().isOk())
                .andExpect(content().string(containsString("/admin/reverse/" + original.getId())));
        mvc.perform(get("/admin/reverse/PE-" + original.getId())).andExpect(status().isOk())
                .andExpect(view().name("point-reversal"))
                .andExpect(content().string(containsString("Returning Student")))
                .andExpect(content().string(containsString("Peer Tutoring")))
                .andExpect(content().string(containsString("120")));
        assertThat(reversals.count()).isZero(); assertBalance(returning, 125);
    }

    @Test
    void reversalSavesOnceAndHistoryShowsOriginalAndOffset() throws Exception {
        String url = "/admin/reverse/" + original.getId();
        mvc.perform(post(url).param("reason", "")) .andExpect(status().isBadRequest())
                .andExpect(view().name("point-reversal"));
        mvc.perform(post(url).param("reason", "  Wrong event  "))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl(url));
        assertBalance(returning, 120);
        assertThat(logs.count()).isEqualTo(1);
        assertThat(logs.findById(original.getId()).orElseThrow().getPointsApplied()).isEqualTo(5);
        assertThat(reversals.findByEventLog_Id(original.getId()).orElseThrow().getReason()).isEqualTo("Wrong event");
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Entry reversed")));
        mvc.perform(get(url)).andExpect(status().isOk());
        mvc.perform(post(url).param("reason", "Again")).andExpect(status().isConflict());
        mvc.perform(get("/history")).andExpect(status().isOk())
                .andExpect(content().string(containsString("REVERSED")))
                .andExpect(content().string(containsString("Reversal of PE-" + original.getId())));
        assertThat(reversals.count()).isEqualTo(1); assertBalance(returning, 120);
    }

    @Test
    void reversalRecalculatesTheBalanceAfterPreview() throws Exception {
        String url = "/admin/reverse/" + original.getId();
        mvc.perform(get(url)).andExpect(status().isOk());
        returning.setCurrentPoints(140); staff.saveAndFlush(returning);
        mvc.perform(post(url).param("reason", "Correction"))
                .andExpect(status().is3xxRedirection());
        assertBalance(returning, 135);
    }

    @Test
    void reversalRejectsMissingBalanceAndEscapesTheRetainedReason() throws Exception {
        returning.setCurrentPoints(null); staff.saveAndFlush(returning);
        String url = "/admin/reverse/" + original.getId();
        mvc.perform(get(url)).andExpect(status().isOk())
                .andExpect(content().string(containsString("no point balance")));
        mvc.perform(post(url).param("reason", "<script>test</script>"))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("&lt;script&gt;test&lt;/script&gt;")));
        assertThat(reversals.count()).isZero();
    }

    @Test
    void resetRequiresExplicitConfirmation() throws Exception {
        mvc.perform(resetRequest().with(request -> { request.setParameter("confirmed", "false"); return request; }))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("confirm the reset")));
        assertThat(resets.count()).isZero(); assertBalance(returning, 125);
    }

    @Test
    void confirmedResetExcludesNoncontinuingStaffAndReceiptIsStable() throws Exception {
        String receipt = mvc.perform(resetRequest()).andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        assertBalance(returning, 70); assertBalance(newcomer, 65); assertBalance(excluded, 90);
        assertThat(resetEntries.count()).isEqualTo(2); assertThat(logs.count()).isEqualTo(1);
        assertThat(staff.findByPrograms_Id(programs.findAll().get(0).getId())).hasSize(1);
        returning.setCurrentPoints(75); staff.saveAndFlush(returning);
        mvc.perform(get(receipt)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Semester reset complete")))
                .andExpect(content().string(containsString("125")));
        mvc.perform(get(receipt)).andExpect(status().isOk());
        assertBalance(returning, 75); assertThat(resets.count()).isEqualTo(1);
        mvc.perform(resetRequest()).andExpect(status().isConflict())
                .andExpect(view().name("semester-reset"));
        assertBalance(returning, 75); assertBalance(excluded, 90);
    }

    @ParameterizedTest
    @CsvSource({"year,1999", "year,nope", "term,WINTER", "choices[999],INVALID"})
    void invalidResetFieldsReturnTheFormWithoutWrites(String field, String value) throws Exception {
        mvc.perform(resetRequest().with(request -> { request.setParameter(field, value); return request; }))
                .andExpect(status().isBadRequest()).andExpect(view().name("semester-reset"));
        assertThat(resets.count()).isZero(); assertBalance(returning, 125);
    }

    @Test
    void allExcludedIsRejectedWithoutChangingBalances() throws Exception {
        mvc.perform(resetRequest().with(request -> {
                    request.setParameter("choices[" + returning.getId() + "]", "NOT_CONTINUING");
                    request.setParameter("choices[" + newcomer.getId() + "]", "NOT_CONTINUING");
                    return request;
                })).andExpect(status().isBadRequest());
        assertThat(resets.count()).isZero(); assertBalance(returning, 125);
    }

    @Test
    void missingStaffRollsBackTheFormSubmission() throws Exception {
        mvc.perform(resetRequest().param("choices[999999]", "NEW"))
                .andExpect(status().isNotFound()).andExpect(view().name("semester-reset"));
        assertThat(resets.count()).isZero(); assertThat(resetEntries.count()).isZero();
        assertBalance(returning, 125); assertBalance(newcomer, 110);
    }

    @Test
    void missingReceiptsAndEntriesReturnNotFound() throws Exception {
        mvc.perform(get("/admin/reset/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/admin/reverse/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/admin/reverse/not-an-id")).andExpect(status().isBadRequest());
    }

    private MockHttpServletRequestBuilder resetRequest() {
        return post("/admin/reset").param("year", "2027").param("term", "SPRING")
                .param("confirmed", "true")
                .param("choices[" + returning.getId() + "]", "RETURNING")
                .param("choices[" + newcomer.getId() + "]", "NEW")
                .param("choices[" + excluded.getId() + "]", "NOT_CONTINUING");
    }

    private StaffInfo person(String name, int points) {
        StaffInfo person = new StaffInfo(); person.setFullName(name);
        person.setEmail(name.replace(" ", "").toLowerCase() + "@example.test");
        person.setPosition1("Tutor"); person.setSupervisor1("Supervisor");
        person.setCurrentPoints(points); return staff.saveAndFlush(person);
    }

    private void assertBalance(StaffInfo person, int expected) {
        assertThat(staff.findById(person.getId()).orElseThrow().getCurrentPoints()).isEqualTo(expected);
    }
}
