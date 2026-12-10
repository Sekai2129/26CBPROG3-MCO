-- Flowchart Tables
CREATE TABLE program (
    program_id INT PRIMARY KEY,
    program_code VARCHAR(15) NOT NULL UNIQUE,
    program_name VARCHAR(100) NOT NULL
);

CREATE TABLE flowchart (
    flowchart_id INT PRIMARY KEY,
    program_id INT NOT NULL,
    curriculum_year VARCHAR(20) NOT NULL,
    min_units INT NOT NULL,
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    FOREIGN KEY (program_id)
        REFERENCES program(program_id),

    CHECK (
        verification_status IN (
            'PENDING',
            'VERIFIED',
            'ARCHIVED'
        )
    )
);

CREATE TABLE course (
    course_id INT PRIMARY KEY,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    course_title VARCHAR(120) NOT NULL,
    academic_units INT NOT NULL DEFAULT 0,
    non_academic_units INT NOT NULL DEFAULT 0
);

CREATE TABLE flowchart_course (
    flowchart_id INT NOT NULL,
    course_id INT NOT NULL,
    default_year INT NOT NULL,
    default_term INT NOT NULL,

    PRIMARY KEY (flowchart_id, course_id),

    FOREIGN KEY (flowchart_id)
        REFERENCES flowchart(flowchart_id),

    FOREIGN KEY (course_id)
        REFERENCES course(course_id)
);

CREATE TABLE course_requisite (
    course_id INT NOT NULL,
    required_course_id INT NOT NULL,
    requisite_type VARCHAR(20) NOT NULL,

    PRIMARY KEY (
        course_id,
        required_course_id,
        requisite_type
    ),

    FOREIGN KEY (course_id)
        REFERENCES course(course_id),

    FOREIGN KEY (required_course_id)
        REFERENCES course(course_id),

    CHECK (
        requisite_type IN ('HARD', 'SOFT', 'CO')
    )
);

-- User Tables
CREATE TABLE student (
                         student_id INT AUTO_INCREMENT PRIMARY KEY,
                         program_id INT NOT NULL,
                         university_id VARCHAR(8) NOT NULL UNIQUE,
                         student_name VARCHAR(120) NOT NULL,
                         student_email VARCHAR(255) NOT NULL UNIQUE,
                         student_year INT NOT NULL,
                         student_term INT NOT NULL,
                         student_type VARCHAR(20) NOT NULL,

                         FOREIGN KEY (program_id)
                             REFERENCES program(program_id),

                         CHECK (student_year >= 1),
                         CHECK (student_term >= 1),
                         CHECK (student_type IN (
                                                 'NORMAL',
                                                 'IRREGULAR',
                                                 'SHIFTEE'
                             ))
);

CREATE TABLE student_credentials (
                                     student_id INT PRIMARY KEY,
                                     password_hash VARCHAR(255) NOT NULL,

                                     FOREIGN KEY (student_id)
                                         REFERENCES student(student_id)
                                         ON DELETE CASCADE
);



CREATE TABLE IF NOT EXISTS student (
                                       student_id INT AUTO_INCREMENT PRIMARY KEY,
                                       program_id INT NOT NULL,

                                       university_id VARCHAR(8) NOT NULL UNIQUE,
    student_name VARCHAR(120) NOT NULL,
    student_email VARCHAR(255) NOT NULL UNIQUE,

    student_year INT NOT NULL,
    student_term INT NOT NULL,
    student_type VARCHAR(20) NOT NULL,

    block_section VARCHAR(50),
    unit_overload_allowance INT,
    previous_program_id INT,

    CONSTRAINT fk_student_program
    FOREIGN KEY (program_id)
    REFERENCES program(program_id),

    CONSTRAINT fk_student_previous_program
    FOREIGN KEY (previous_program_id)
    REFERENCES program(program_id),

    CONSTRAINT chk_student_year
    CHECK (student_year >= 1),

    CONSTRAINT chk_student_term
    CHECK (student_term >= 1),

    CONSTRAINT chk_student_type
    CHECK (
(student_type = 'NORMAL'
 AND unit_overload_allowance IS NULL
 AND previous_program_id IS NULL)
    OR
(student_type = 'IRREGULAR'
 AND block_section IS NULL
 AND unit_overload_allowance IS NOT NULL
 AND unit_overload_allowance >= 0
 AND previous_program_id IS NULL)
    OR
(student_type = 'SHIFTEE'
 AND block_section IS NULL
 AND unit_overload_allowance IS NULL
 AND previous_program_id IS NOT NULL)
    )
    );

CREATE TABLE IF NOT EXISTS student_credentials (
                                                   student_id INT PRIMARY KEY,
                                                   password_hash VARCHAR(255) NOT NULL,

    CONSTRAINT fk_credentials_student
    FOREIGN KEY (student_id)
    REFERENCES student(student_id)
    ON DELETE CASCADE
    );

CREATE TABLE annotated_flowchart (
                                     annotated_flowchart_id INT NOT NULL AUTO_INCREMENT,
                                     student_id INT NOT NULL,
                                     flowchart_id INT NOT NULL,
                                     annotated_name VARCHAR(120) NOT NULL,
                                     annotated_saved BOOLEAN NOT NULL DEFAULT FALSE,
                                     annotated_extra_years INT NOT NULL DEFAULT 0,
                                     annotated_updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     PRIMARY KEY (annotated_flowchart_id),

                                     UNIQUE KEY unique_student_plan (student_id),

                                     CONSTRAINT fk_annotated_flowchart_student
                                         FOREIGN KEY (student_id)
                                             REFERENCES student (student_id)
                                             ON DELETE CASCADE,

                                     CONSTRAINT fk_annotated_flowchart_base
                                         FOREIGN KEY (flowchart_id)
                                             REFERENCES flowchart (flowchart_id),

                                     CONSTRAINT chk_annotated_extra_years
                                         CHECK (annotated_extra_years >= 0)
);



CREATE TABLE annotated_course (
                                  ac_id INT NOT NULL AUTO_INCREMENT,
                                  annotated_flowchart_id INT NOT NULL,
                                  course_id INT NOT NULL,
                                  ac_annotated_status VARCHAR(20) NOT NULL,
                                  ac_annotated_year INT NOT NULL,
                                  ac_annotated_term INT NOT NULL,

                                  PRIMARY KEY (ac_id),

                                  KEY idx_annotated_flowchart (annotated_flowchart_id),
                                  KEY idx_annotated_course (course_id),

                                  CONSTRAINT fk_annotated_course_plan
                                      FOREIGN KEY (annotated_flowchart_id)
                                          REFERENCES annotated_flowchart (annotated_flowchart_id)
                                          ON DELETE CASCADE,

                                  CONSTRAINT fk_annotated_course_course
                                      FOREIGN KEY (course_id)
                                          REFERENCES course (course_id),

                                  CONSTRAINT chk_annotated_course_status
                                      CHECK (ac_annotated_status IN ('PLANNED', 'TAKING', 'COMPLETED')),

                                  CONSTRAINT chk_annotated_course_year
                                      CHECK (ac_annotated_year >= 1),

                                  CONSTRAINT chk_annotated_course_term
                                      CHECK (ac_annotated_term >= 1 AND ac_annotated_term <= 3)
);

