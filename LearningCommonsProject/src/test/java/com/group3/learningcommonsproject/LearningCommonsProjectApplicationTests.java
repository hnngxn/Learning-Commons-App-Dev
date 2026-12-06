package com.group3.learningcommonsproject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.group3.learningcommonsproject.repository.ProgramRepository;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// Context smoke tests must not depend on a developer's configured MySQL server.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:context-smoke;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.flyway.enabled=false", "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class LearningCommonsProjectApplicationTests {

    @Autowired
    private ProgramRepository programRepository;

    @Autowired
    private StaffInfoRepository staffInfoRepository;

    @Test
    void contextLoads() {
        assertNotNull(programRepository);
        assertNotNull(staffInfoRepository);
    }

    @Test
    void seededProgramsShouldContainAllTenMockupPrograms() {
        assertEquals(10, programRepository.findAll().size());
    }
}