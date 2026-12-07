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
