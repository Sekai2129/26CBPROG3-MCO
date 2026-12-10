INSERT INTO course
(course_id, course_code, course_title,
 academic_units, non_academic_units)
VALUES
    (1, 'CBPROG1', 'Logic Formulation and Introductory Programming', 3, 0),
    (2, 'CBEMC-1', 'CBL: Introduction to Computing and Digital Circuits', 3, 0),
    (3, 'LBYCBC1', 'CBL: Introduction to Computing and Digital Circuits Laboratory', 2, 0),
    (4, 'MTH101A', 'Foundation Course in Mathematics', 5, 0),
    (5, 'PE1CRDO', 'Cardio Fitness', 2, 0),
    (6, 'NSTP101', 'NSTP Orientation', 0, 0),

    (7, 'CBPROG2', 'Programming with Structured Data Types', 3, 0),
    (8, 'CBEMC-2', 'CBL: Introduction to Computer Networks', 3, 0),
    (9, 'LBYCBC2', 'CBL: Introduction to Computer Networks Laboratory', 2, 0),
    (10, 'CBDSTRU', 'Discrete Structures', 3, 0),
    (11, 'CBINOV1', 'Creativity and Design', 3, 0),
    (12, 'CBARTAP', 'Art Appreciation', 3, 0),
    (13, 'PE2FTEX', 'Functional Exercise', 2, 0),
    (14, 'NSTP-01', 'National Service Training Program Phase 1', 0, 3),
    (15, 'LASARE1', 'Lasallian Recollection 1', 0, 0),

    (16, 'CBEMC-3', 'CBL: Electronics Fundamentals and Digital Design', 3, 0),
    (17, 'LBYCBC3', 'CBL: Electronics Fundamentals and Digital Design Laboratory', 2, 0),
    (18, 'CBDSALG', 'CBL: Data Structures and Algorithms', 3, 0),
    (19, 'CSMATH1', 'Differential Calculus for Computer Science Students', 3, 0),
    (20, 'CBPHYSX', 'Physics for Electronics', 3, 0),
    (21, 'CBSTSOC', 'Science, Technology, and Society', 3, 0),
    (22, 'SAS1000', 'Student Affairs Services 1000', 0, 0),
    (23, 'NSTP-02', 'National Service Training Program Phase 2', 0, 3),

    (24, 'CBPROG3', 'Object Oriented Programming', 3, 0),
    (25, 'CBINFOM', 'Information Management', 3, 0),
    (26, 'CBARCHI', 'Computer Architecture and Organization', 3, 0),
    (27, 'CBINTSY', 'Introduction to Intelligent Systems', 3, 0),
    (29, 'PETHREE', 'Generic Code for PE', 2, 0),

    (30, 'CBCLOUD', 'Cloud Computing', 3, 0),
    (31, 'CBWORLD', 'The Contemporary World', 3, 0),
    (32, 'ST-MATH', 'Integral Calculus for Computer Science Students', 3, 0),
    (33, 'CBEMC-4', 'Multi-agents', 3, 0),
    (34, 'CBINOV2', 'Great Designers and Ideas', 3, 0),
    (35, 'PEDFOUR', 'Generic Code for PE', 2, 0),
    (36, 'LCLSONE', 'Lasallian Studies 1', 0, 1),
    (37, 'LASARE2', 'Lasallian Recollection 2', 0, 0),

    (38, 'CBOPESY', 'Introduction to Operating Systems', 3, 0),
    (39, 'CBALGCM', 'Algorithms and Complexity', 3, 0),
    (40, 'STT101A', 'Foundation Course in Statistics', 3, 0),
    (41, 'CBEMC-5', 'Embodied Agents', 3, 0),
    (42, 'CBPCOMM', 'Purposive Communication', 3, 0),
    (44, 'SAS2000', 'Student Affairs Services 2000', 0, 0),

    (45, 'CBAPDEV', 'Web Application Development', 3, 0),
    (46, 'CBETHIC', 'Ethics', 3, 0),
    (47, 'CBINOV3', 'Human-machine Interaction', 3, 0),
    (49, 'CSMATH2', 'Linear Algebra for Computer Science Students', 3, 0),
    (50, 'CBELEC1', 'CS Elective 1', 3, 0),
    (51, 'SAS3000', 'Student Affairs Services 3000', 0, 0),
    (52, 'LCLSTWO', 'Lasallian Studies 2', 0, 1),
    (53, 'LASARE3', 'Lasallian Recollection 3', 0, 0),

    (54, 'CBSWEG1', 'Software Engineering', 3, 0),
    (55, 'CBASEAN', 'The Filipino and ASEAN', 3, 0),
    (56, 'CBINOV4', 'Business Innovations', 3, 0),
    (57, 'CBRESME', 'CS Research Methods', 3, 0),
    (58, 'CBELEC2', 'CS Elective 2', 3, 0),

    (59, 'CBSECDV', 'Secure Web Development', 3, 0),
    (60, 'CBSWEG2', 'Advanced Software Engineering', 3, 0),
    (61, 'CBDATSI', 'Data Science', 3, 0),
    (62, 'CBADVAI', 'Advanced Intelligent Systems', 3, 0),
    (63, 'THS-CB1', 'Thesis in Computer Science 1', 2, 0),

    (64, 'THS-CB2', 'Thesis in Computer Science 2', 2, 0),
    (68, 'CBELEC3', 'CS Elective 3', 3, 0),
    (69, 'CBDISCM', 'Distributed Computing', 3, 0),

    (70, 'THS-CB3', 'Thesis in Computer Science 3', 2, 0),
    (74, 'CBSELEC', 'CS Free Elective', 3, 0),
    (75, 'LCLSTRI', 'Lasallian Studies 3', 0, 1),
    (76, 'PRC-CSS', 'Practicum for CS Students', 3, 0),

    (77, 'GEMATMW', 'Mathematics in the Modern World', 3, 0),
    (78, 'GEPCOMM', 'Purposive Communication', 3, 0),
    (79, 'GEUSELF', 'Understanding the Self', 3, 0),
    (80, 'GERPHIS', 'Readings in Philippine History', 3, 0),
    (81, 'GERIZAL', 'Life and Works of Rizal', 3, 0),
    (82, 'GEWORLD', 'The Contemporary World', 3, 0),
    (83, 'GESTSOC', 'Science, Technology, and Society', 3, 0),
    (84, 'GEARTAP', 'Art Appreciation', 3, 0),
    (85, 'GEETHIC', 'Ethics', 3, 0),
    (86, 'GELITWO', 'Literatures of the World', 3, 0);

INSERT INTO flowchart_course
(flowchart_id, course_id, default_year, default_term)
VALUES
    -- Year 1, Term 1
    (125, 1, 1, 1),
    (125, 2, 1, 1),
    (125, 3, 1, 1),
    (125, 4, 1, 1),
    (125, 5, 1, 1),
    (125, 6, 1, 1),

    -- Year 1, Term 2
    (125, 7, 1, 2),
    (125, 8, 1, 2),
    (125, 9, 1, 2),
    (125, 10, 1, 2),
    (125, 11, 1, 2),
    (125, 12, 1, 2),
    (125, 13, 1, 2),
    (125, 14, 1, 2),
    (125, 15, 1, 2),

    -- Year 1, Term 3
    (125, 16, 1, 3),
    (125, 17, 1, 3),
    (125, 18, 1, 3),
    (125, 19, 1, 3),
    (125, 20, 1, 3),
    (125, 21, 1, 3),
    (125, 22, 1, 3),
    (125, 23, 1, 3),

    -- Year 2, Term 1
    (125, 24, 2, 1),
    (125, 25, 2, 1),
    (125, 26, 2, 1),
    (125, 27, 2, 1),
    (125, 29, 2, 1),

    -- Year 2, Term 2
    (125, 30, 2, 2),
    (125, 31, 2, 2),
    (125, 32, 2, 2),
    (125, 33, 2, 2),
    (125, 34, 2, 2),
    (125, 35, 2, 2),
    (125, 36, 2, 2),
    (125, 37, 2, 2),

    -- Year 2, Term 3
    (125, 38, 2, 3),
    (125, 39, 2, 3),
    (125, 40, 2, 3),
    (125, 41, 2, 3),
    (125, 42, 2, 3),
    (125, 44, 2, 3),

    -- Year 3, Term 1
    (125, 45, 3, 1),
    (125, 46, 3, 1),
    (125, 47, 3, 1),
    (125, 49, 3, 1),
    (125, 50, 3, 1),
    (125, 51, 3, 1),
    (125, 52, 3, 1),
    (125, 53, 3, 1),

    -- Year 3, Term 2
    (125, 54, 3, 2),
    (125, 55, 3, 2),
    (125, 56, 3, 2),
    (125, 57, 3, 2),
    (125, 58, 3, 2),

    -- Year 3, Term 3
    (125, 59, 3, 3),
    (125, 60, 3, 3),
    (125, 61, 3, 3),
    (125, 62, 3, 3),
    (125, 63, 3, 3),

    -- Year 4, Term 1
    (125, 64, 4, 1),
    (125, 68, 4, 1),
    (125, 69, 4, 1),

    -- Year 4, Term 2
    (125, 70, 4, 2),
    (125, 74, 4, 2),
    (125, 75, 4, 2),

    -- Year 4, Term 3
    (125, 76, 4, 3);



INSERT INTO course_requisite
(course_id, required_course_id, requisite_type)
VALUES
    -- Year 1
    (2, 3, 'CO'),
    (3, 2, 'CO'),
    (7, 1, 'HARD'),
    (8, 2, 'HARD'),
    (8, 9, 'CO'),
    (9, 8, 'CO'),
    (11, 12, 'CO'),
    (12, 11, 'CO'),
    (13, 5, 'HARD'),
    (14, 6, 'HARD'),
    (16, 8, 'HARD'),
    (16, 17, 'CO'),
    (17, 16, 'CO'),
    (18, 7, 'SOFT'),
    (18, 10, 'SOFT'),
    (19, 4, 'HARD'),
    (20, 21, 'CO'),
    (21, 20, 'CO'),
    (23, 14, 'HARD'),

    -- Year 2
    (24, 7, 'HARD'),
    (25, 7, 'HARD'),
    (27, 10, 'HARD'),
    (27, 18, 'HARD'),
    (29, 5, 'HARD'),
    (29, 13, 'HARD'),
    (30, 25, 'HARD'),
    (30, 31, 'CO'),
    (31, 30, 'CO'),
    (32, 19, 'HARD'),
    (33, 34, 'CO'),
    (34, 33, 'CO'),
    (35, 5, 'HARD'),
    (35, 13, 'HARD'),
    (37, 15, 'HARD'),
    (38, 26, 'HARD'),
    (39, 18, 'HARD'),
    (41, 42, 'CO'),
    (42, 41, 'CO'),
    (44, 22, 'HARD'),

    -- Year 3
    (45, 24, 'HARD'),
    (45, 25, 'HARD'),
    (45, 46, 'CO'),
    (45, 47, 'CO'),
    (46, 45, 'CO'),
    (46, 47, 'CO'),
    (47, 45, 'CO'),
    (47, 46, 'CO'),
    (49, 4, 'HARD'),
    (51, 44, 'HARD'),
    (52, 36, 'HARD'),
    (53, 37, 'HARD'),
    (54, 45, 'HARD'),
    (54, 55, 'CO'),
    (54, 56, 'CO'),
    (55, 54, 'CO'),
    (55, 56, 'CO'),
    (56, 54, 'CO'),
    (56, 55, 'CO'),
    (57, 47, 'HARD'),
    (57, 39, 'HARD'),
    (59, 45, 'HARD'),

    -- Year 4
    (60, 54, 'HARD'),
    (60, 61, 'CO'),
    (60, 62, 'CO'),
    (61, 60, 'CO'),
    (61, 62, 'CO'),
    (62, 60, 'CO'),
    (62, 61, 'CO'),
    (62, 27, 'HARD'),
    (63, 57, 'HARD'),
    (64, 63, 'HARD'),
    (69, 38, 'HARD'),
    (70, 64, 'HARD'),
    (75, 52, 'HARD');


INSERT INTO flowchart_flexible_slot
(flowchart_id, slot_code, slot_title, default_year, default_term)
VALUES
    (125, 'LCC..03', 'Lasallian Core Curriculum 3', 2, 1),
    (125, 'LCC..06', 'Lasallian Core Curriculum 6', 2, 3),
    (125, 'LCC..08', 'Lasallian Core Curriculum 8', 3, 1),
    (125, 'LCC..10', 'Lasallian Core Curriculum 10', 4, 1),
    (125, 'LCC..11', 'Lasallian Core Curriculum 11', 4, 1),
    (125, 'LCC..12', 'Lasallian Core Curriculum 12', 4, 1),
    (125, 'LCC..13', 'Lasallian Core Curriculum 13', 4, 2),
    (125, 'LCC..14', 'Lasallian Core Curriculum 14', 4, 2),
    (125, 'LCC..15', 'Lasallian Core Curriculum 15', 4, 2);


INSERT INTO flexible_slot_course
(flowchart_id, slot_code, course_id)
VALUES
    -- LCC..03
    (125, 'LCC..03', 77),
    (125, 'LCC..03', 78),
    (125, 'LCC..03', 79),
    (125, 'LCC..03', 80),
    (125, 'LCC..03', 81),
    (125, 'LCC..03', 82),
    (125, 'LCC..03', 83),
    (125, 'LCC..03', 84),
    (125, 'LCC..03', 85),
    (125, 'LCC..03', 86),

    -- LCC..06
    (125, 'LCC..06', 77),
    (125, 'LCC..06', 78),
    (125, 'LCC..06', 79),
    (125, 'LCC..06', 80),
    (125, 'LCC..06', 81),
    (125, 'LCC..06', 82),
    (125, 'LCC..06', 83),
    (125, 'LCC..06', 84),
    (125, 'LCC..06', 85),
    (125, 'LCC..06', 86),

    -- LCC..08
    (125, 'LCC..08', 77),
    (125, 'LCC..08', 78),
    (125, 'LCC..08', 79),
    (125, 'LCC..08', 80),
    (125, 'LCC..08', 81),
    (125, 'LCC..08', 82),
    (125, 'LCC..08', 83),
    (125, 'LCC..08', 84),
    (125, 'LCC..08', 85),
    (125, 'LCC..08', 86),

    -- LCC..10
    (125, 'LCC..10', 77),
    (125, 'LCC..10', 78),
    (125, 'LCC..10', 79),
    (125, 'LCC..10', 80),
    (125, 'LCC..10', 81),
    (125, 'LCC..10', 82),
    (125, 'LCC..10', 83),
    (125, 'LCC..10', 84),
    (125, 'LCC..10', 85),
    (125, 'LCC..10', 86),

    -- LCC..11
    (125, 'LCC..11', 77),
    (125, 'LCC..11', 78),
    (125, 'LCC..11', 79),
    (125, 'LCC..11', 80),
    (125, 'LCC..11', 81),
    (125, 'LCC..11', 82),
    (125, 'LCC..11', 83),
    (125, 'LCC..11', 84),
    (125, 'LCC..11', 85),
    (125, 'LCC..11', 86),

    -- LCC..12
    (125, 'LCC..12', 77),
    (125, 'LCC..12', 78),
    (125, 'LCC..12', 79),
    (125, 'LCC..12', 80),
    (125, 'LCC..12', 81),
    (125, 'LCC..12', 82),
    (125, 'LCC..12', 83),
    (125, 'LCC..12', 84),
    (125, 'LCC..12', 85),
    (125, 'LCC..12', 86),

    -- LCC..13
    (125, 'LCC..13', 77),
    (125, 'LCC..13', 78),
    (125, 'LCC..13', 79),
    (125, 'LCC..13', 80),
    (125, 'LCC..13', 81),
    (125, 'LCC..13', 82),
    (125, 'LCC..13', 83),
    (125, 'LCC..13', 84),
    (125, 'LCC..13', 85),
    (125, 'LCC..13', 86),

    -- LCC..14
    (125, 'LCC..14', 77),
    (125, 'LCC..14', 78),
    (125, 'LCC..14', 79),
    (125, 'LCC..14', 80),
    (125, 'LCC..14', 81),
    (125, 'LCC..14', 82),
    (125, 'LCC..14', 83),
    (125, 'LCC..14', 84),
    (125, 'LCC..14', 85),
    (125, 'LCC..14', 86),

    -- LCC..15
    (125, 'LCC..15', 77),
    (125, 'LCC..15', 78),
    (125, 'LCC..15', 79),
    (125, 'LCC..15', 80),
    (125, 'LCC..15', 81),
    (125, 'LCC..15', 82),
    (125, 'LCC..15', 83),
    (125, 'LCC..15', 84),
    (125, 'LCC..15', 85),
    (125, 'LCC..15', 86);
