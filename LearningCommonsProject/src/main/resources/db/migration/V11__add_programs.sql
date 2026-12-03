CREATE TABLE IF NOT EXISTS programs (
                                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        program_name VARCHAR(255) NOT NULL UNIQUE
    );

CREATE TABLE IF NOT EXISTS staff_programs (
                                              staff_id BIGINT NOT NULL,
                                              program_id BIGINT NOT NULL,
                                              PRIMARY KEY (staff_id, program_id),
    CONSTRAINT fk_staff_programs_staff FOREIGN KEY (staff_id) REFERENCES staff_information(id) ON DELETE CASCADE,
    CONSTRAINT fk_staff_programs_program FOREIGN KEY (program_id) REFERENCES programs(id) ON DELETE CASCADE
    );

INSERT INTO programs (program_name) VALUES
('Academic Coaching'),
('Success Skills Workshops'),
('Academic Writing Center'),
('Learning Assistants'),
('Learning Communities'),
('Math & Science Support Center'),
('Supplemental Review Sessions'),
('Content Review Sessions'),
('Supplemental Instruction'),
('Peer Tutoring');

INSERT INTO staff_programs (staff_id, program_id)
SELECT s.id, p.id
FROM staff_information s
         JOIN (SELECT id, ROW_NUMBER() OVER (ORDER BY id) - 1 AS n FROM programs) p
              ON p.n = MOD(s.id, 10);