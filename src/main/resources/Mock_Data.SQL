-- =====================================================
-- TIGERLINK MOCK DATA
-- 20 Users: 10 Students + 10 Alumni
-- 10 Mentorship Requests (PENDING)
-- =====================================================

-- Clear existing data (optional - use with caution)
-- TRUNCATE TABLE matches, requests, alumni_expertise_fields, alumni_willingness,
--          student_career_interests, alumni_profiles, student_profiles, users, career_fields CASCADE;

-- =====================================================
-- CAREER FIELDS
-- =====================================================
INSERT INTO career_fields (id, name) VALUES
                                         ('cf000001-0000-0000-0000-000000000001', 'Software Engineering'),
                                         ('cf000002-0000-0000-0000-000000000002', 'Data Science'),
                                         ('cf000003-0000-0000-0000-000000000003', 'Product Management'),
                                         ('cf000004-0000-0000-0000-000000000004', 'Consulting'),
                                         ('cf000005-0000-0000-0000-000000000005', 'Finance'),
                                         ('cf000006-0000-0000-0000-000000000006', 'Marketing'),
                                         ('cf000007-0000-0000-0000-000000000007', 'Healthcare'),
                                         ('cf000008-0000-0000-0000-000000000008', 'Education')
    ON CONFLICT (id) DO NOTHING;

-- =====================================================
-- USERS - 10 STUDENTS
-- =====================================================
INSERT INTO users (id, email, password_hash, full_name, role, created_at) VALUES
('10000001-0000-0000-0000-000000000001', 'alice.johnson@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Alice Johnson', 'STUDENT', NOW() - INTERVAL '30 days'),
('10000002-0000-0000-0000-000000000002', 'bob.smith@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Bob Smith', 'STUDENT', NOW() - INTERVAL '28 days'),
('10000003-0000-0000-0000-000000000003', 'carol.white@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Carol White', 'STUDENT', NOW() - INTERVAL '25 days'),
('10000004-0000-0000-0000-000000000004', 'david.lee@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'David Lee', 'STUDENT', NOW() - INTERVAL '22 days'),
('10000005-0000-0000-0000-000000000005', 'emma.garcia@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Emma Garcia', 'STUDENT', NOW() - INTERVAL '20 days'),
('10000006-0000-0000-0000-000000000006', 'frank.miller@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Frank Miller', 'STUDENT', NOW() - INTERVAL '18 days'),
('10000007-0000-0000-0000-000000000007', 'grace.chen@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Grace Chen', 'STUDENT', NOW() - INTERVAL '15 days'),
('10000008-0000-0000-0000-000000000008', 'henry.davis@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Henry Davis', 'STUDENT', NOW() - INTERVAL '12 days'),
('10000009-0000-0000-0000-000000000009', 'isabel.martinez@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Isabel Martinez', 'STUDENT', NOW() - INTERVAL '10 days'),
('10000010-0000-0000-0000-000000000010', 'jack.wilson@depauw.edu', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Jack Wilson', 'STUDENT', NOW() - INTERVAL '8 days')
    ON CONFLICT (id) DO NOTHING;

-- =====================================================
-- USERS - 10 ALUMNI
-- =====================================================
INSERT INTO users (id, email, password_hash, full_name, role, created_at) VALUES
  ('20000001-0000-0000-0000-000000000001', 'kate.brown@gmail.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Kate Brown', 'ALUMNI', NOW() - INTERVAL '365 days'),
  ('20000002-0000-0000-0000-000000000002', 'liam.taylor@google.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Liam Taylor', 'ALUMNI', NOW() - INTERVAL '400 days'),
  ('20000003-0000-0000-0000-000000000003', 'maya.patel@meta.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Maya Patel', 'ALUMNI', NOW() - INTERVAL '450 days'),
  ('20000004-0000-0000-0000-000000000004', 'noah.anderson@amazon.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Noah Anderson', 'ALUMNI', NOW() - INTERVAL '500 days'),
  ('20000005-0000-0000-0000-000000000005', 'olivia.rodriguez@microsoft.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Olivia Rodriguez', 'ALUMNI', NOW() - INTERVAL '550 days'),
  ('20000006-0000-0000-0000-000000000006', 'paul.thomas@apple.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Paul Thomas', 'ALUMNI', NOW() - INTERVAL '600 days'),
  ('20000007-0000-0000-0000-000000000007', 'quinn.jackson@deloitte.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Quinn Jackson', 'ALUMNI', NOW() - INTERVAL '650 days'),
  ('20000008-0000-0000-0000-000000000008', 'rachel.harris@jpmorgan.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Rachel Harris', 'ALUMNI', NOW() - INTERVAL '700 days'),
  ('20000009-0000-0000-0000-000000000009', 'samuel.clark@bcg.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Samuel Clark', 'ALUMNI', NOW() - INTERVAL '750 days'),
  ('20000010-0000-0000-0000-000000000010', 'tina.lewis@hubspot.com', '$2a$10$dummyHashForTesting123456789012345678901234567890123', 'Tina Lewis', 'ALUMNI', NOW() - INTERVAL '800 days')
ON CONFLICT (id) DO NOTHING;

-- =====================================================
-- STUDENT PROFILES
-- =====================================================
INSERT INTO student_profiles (user_id, grad_year, major, about_me, linkedin_url) VALUES
                                                                                     ('10000001-0000-0000-0000-000000000001', 2026, 'Computer Science', 'Passionate about AI and machine learning. Looking for internship opportunities.', 'linkedin.com/in/alice-johnson'),
                                                                                     ('10000002-0000-0000-0000-000000000002', 2027, 'Mathematics', 'Interested in data analytics and quantitative finance.', 'linkedin.com/in/bob-smith'),
                                                                                     ('10000003-0000-0000-0000-000000000003', 2026, 'Computer Science', 'Full-stack developer, love building web applications.', 'linkedin.com/in/carol-white'),
                                                                                     ('10000004-0000-0000-0000-000000000004', 2025, 'Economics', 'Aspiring product manager, interested in tech startups.', 'linkedin.com/in/david-lee'),
                                                                                     ('10000005-0000-0000-0000-000000000005', 2026, 'Biology', 'Pre-med student exploring healthcare consulting.', 'linkedin.com/in/emma-garcia'),
                                                                                     ('10000006-0000-0000-0000-000000000006', 2027, 'Computer Science', 'Backend engineer enthusiast, learning cloud technologies.', 'linkedin.com/in/frank-miller'),
                                                                                     ('10000007-0000-0000-0000-000000000007', 2026, 'Psychology', 'Interested in UX research and human-computer interaction.', 'linkedin.com/in/grace-chen'),
                                                                                     ('10000008-0000-0000-0000-000000000008', 2025, 'Finance', 'Investment banking and private equity aspirant.', 'linkedin.com/in/henry-davis'),
                                                                                     ('10000009-0000-0000-0000-000000000009', 2026, 'Computer Science', 'Data science and ML engineering focused.', 'linkedin.com/in/isabel-martinez'),
                                                                                     ('10000010-0000-0000-0000-000000000010', 2027, 'Communication', 'Digital marketing and brand strategy enthusiast.', 'linkedin.com/in/jack-wilson')
    ON CONFLICT (user_id) DO NOTHING;

-- =====================================================
-- STUDENT CAREER INTERESTS
-- =====================================================
INSERT INTO student_career_interests (student_user_id, career_field_id) VALUES
-- Alice: Software Engineering, Data Science
('10000001-0000-0000-0000-000000000001', 'cf000001-0000-0000-0000-000000000001'),
('10000001-0000-0000-0000-000000000001', 'cf000002-0000-0000-0000-000000000002'),
-- Bob: Data Science, Finance
('10000002-0000-0000-0000-000000000002', 'cf000002-0000-0000-0000-000000000002'),
('10000002-0000-0000-0000-000000000002', 'cf000005-0000-0000-0000-000000000005'),
-- Carol: Software Engineering
('10000003-0000-0000-0000-000000000003', 'cf000001-0000-0000-0000-000000000001'),
-- David: Product Management, Consulting
('10000004-0000-0000-0000-000000000004', 'cf000003-0000-0000-0000-000000000003'),
('10000004-0000-0000-0000-000000000004', 'cf000004-0000-0000-0000-000000000004'),
-- Emma: Healthcare, Consulting
('10000005-0000-0000-0000-000000000005', 'cf000007-0000-0000-0000-000000000007'),
('10000005-0000-0000-0000-000000000005', 'cf000004-0000-0000-0000-000000000004'),
-- Frank: Software Engineering
('10000006-0000-0000-0000-000000000006', 'cf000001-0000-0000-0000-000000000001'),
-- Grace: Product Management, Marketing
('10000007-0000-0000-0000-000000000007', 'cf000003-0000-0000-0000-000000000003'),
('10000007-0000-0000-0000-000000000007', 'cf000006-0000-0000-0000-000000000006'),
-- Henry: Finance
('10000008-0000-0000-0000-000000000008', 'cf000005-0000-0000-0000-000000000005'),
-- Isabel: Data Science, Software Engineering
('10000009-0000-0000-0000-000000000009', 'cf000002-0000-0000-0000-000000000002'),
('10000009-0000-0000-0000-000000000009', 'cf000001-0000-0000-0000-000000000001'),
-- Jack: Marketing
('10000010-0000-0000-0000-000000000010', 'cf000006-0000-0000-0000-000000000006')
    ON CONFLICT DO NOTHING;

-- =====================================================
-- ALUMNI PROFILES
-- =====================================================
INSERT INTO alumni_profiles (user_id, grad_year, major, about_me, current_company, job_title, linkedin_url, availability_status) VALUES
                                                                                                                                     ('20000001-0000-0000-0000-000000000001', 2020, 'Computer Science', 'Senior SWE at Google. Love mentoring new grads!', 'Google', 'Senior Software Engineer', 'linkedin.com/in/kate-brown', 'AVAILABLE'),
                                                                                                                                     ('20000002-0000-0000-0000-000000000002', 2019, 'Computer Science', 'Tech lead specializing in distributed systems.', 'Google', 'Tech Lead', 'linkedin.com/in/liam-taylor', 'AVAILABLE'),
                                                                                                                                     ('20000003-0000-0000-0000-000000000003', 2021, 'Mathematics', 'Data scientist passionate about ML applications.', 'Meta', 'Data Scientist', 'linkedin.com/in/maya-patel', 'AVAILABLE'),
                                                                                                                                     ('20000004-0000-0000-0000-000000000004', 2018, 'Computer Science', 'Cloud architect building scalable systems.', 'Amazon', 'Solutions Architect', 'linkedin.com/in/noah-anderson', 'AVAILABLE'),
                                                                                                                                     ('20000005-0000-0000-0000-000000000005', 2020, 'Computer Science', 'PM for Azure cloud services.', 'Microsoft', 'Product Manager', 'linkedin.com/in/olivia-rodriguez', 'AVAILABLE'),
                                                                                                                                     ('20000006-0000-0000-0000-000000000006', 2019, 'Design', 'Senior product designer for iOS.', 'Apple', 'Senior Product Designer', 'linkedin.com/in/paul-thomas', 'AVAILABLE'),
                                                                                                                                     ('20000007-0000-0000-0000-000000000007', 2017, 'Economics', 'Management consultant specializing in tech strategy.', 'Deloitte', 'Senior Consultant', 'linkedin.com/in/quinn-jackson', 'AVAILABLE'),
                                                                                                                                     ('20000008-0000-0000-0000-000000000008', 2018, 'Finance', 'Investment banking analyst covering tech sector.', 'JPMorgan', 'Vice President', 'linkedin.com/in/rachel-harris', 'AVAILABLE'),
                                                                                                                                     ('20000009-0000-0000-0000-000000000009', 2016, 'Economics', 'Strategy consultant at top firm.', 'BCG', 'Principal', 'linkedin.com/in/samuel-clark', 'AVAILABLE'),
                                                                                                                                     ('20000010-0000-0000-0000-000000000010', 2020, 'Communication', 'Marketing manager for B2B SaaS products.', 'HubSpot', 'Senior Marketing Manager', 'linkedin.com/in/tina-lewis', 'AVAILABLE')
    ON CONFLICT (user_id) DO NOTHING;

-- =====================================================
-- ALUMNI EXPERTISE FIELDS
-- =====================================================
INSERT INTO alumni_expertise_fields (alumni_user_id, career_field_id) VALUES
-- Kate: Software Engineering
('20000001-0000-0000-0000-000000000001', 'cf000001-0000-0000-0000-000000000001'),
-- Liam: Software Engineering
('20000002-0000-0000-0000-000000000002', 'cf000001-0000-0000-0000-000000000001'),
-- Maya: Data Science
('20000003-0000-0000-0000-000000000003', 'cf000002-0000-0000-0000-000000000002'),
-- Noah: Software Engineering
('20000004-0000-0000-0000-000000000004', 'cf000001-0000-0000-0000-000000000001'),
-- Olivia: Product Management, Software Engineering
('20000005-0000-0000-0000-000000000005', 'cf000003-0000-0000-0000-000000000003'),
('20000005-0000-0000-0000-000000000005', 'cf000001-0000-0000-0000-000000000001'),
-- Paul: Product Management
('20000006-0000-0000-0000-000000000006', 'cf000003-0000-0000-0000-000000000003'),
-- Quinn: Consulting
('20000007-0000-0000-0000-000000000007', 'cf000004-0000-0000-0000-000000000004'),
-- Rachel: Finance
('20000008-0000-0000-0000-000000000008', 'cf000005-0000-0000-0000-000000000005'),
-- Samuel: Consulting
('20000009-0000-0000-0000-000000000009', 'cf000004-0000-0000-0000-000000000004'),
-- Tina: Marketing, Product Management
('20000010-0000-0000-0000-000000000010', 'cf000006-0000-0000-0000-000000000006'),
('20000010-0000-0000-0000-000000000010', 'cf000003-0000-0000-0000-000000000003')
    ON CONFLICT DO NOTHING;

-- =====================================================
-- ALUMNI WILLINGNESS TO HELP
-- =====================================================
INSERT INTO alumni_willingness (alumni_user_id, willingness_type) VALUES
-- Kate: Both
('20000001-0000-0000-0000-000000000001', 'COFFEE_CHAT'),
('20000001-0000-0000-0000-000000000001', 'RESUME_REVIEW'),
-- Liam: Coffee only
('20000002-0000-0000-0000-000000000002', 'COFFEE_CHAT'),
-- Maya: Both
('20000003-0000-0000-0000-000000000003', 'COFFEE_CHAT'),
('20000003-0000-0000-0000-000000000003', 'RESUME_REVIEW'),
-- Noah: Coffee only
('20000004-0000-0000-0000-000000000004', 'COFFEE_CHAT'),
-- Olivia: Both
('20000005-0000-0000-0000-000000000005', 'COFFEE_CHAT'),
('20000005-0000-0000-0000-000000000005', 'RESUME_REVIEW'),
-- Paul: Resume only
('20000006-0000-0000-0000-000000000006', 'RESUME_REVIEW'),
-- Quinn: Both
('20000007-0000-0000-0000-000000000007', 'COFFEE_CHAT'),
('20000007-0000-0000-0000-000000000007', 'RESUME_REVIEW'),
-- Rachel: Coffee only
('20000008-0000-0000-0000-000000000008', 'COFFEE_CHAT'),
-- Samuel: Both
('20000009-0000-0000-0000-000000000009', 'COFFEE_CHAT'),
('20000009-0000-0000-0000-000000000009', 'RESUME_REVIEW'),
-- Tina: Both
('20000010-0000-0000-0000-000000000010', 'COFFEE_CHAT'),
('20000010-0000-0000-0000-000000000010', 'RESUME_REVIEW')
    ON CONFLICT DO NOTHING;

-- =====================================================
-- MENTORSHIP REQUESTS (10 PENDING)
-- =====================================================
INSERT INTO requests (id, student_id, request_type, message, status, created_at) VALUES
                                                                                     ('30000001-0000-0000-0000-000000000001', '10000001-0000-0000-0000-000000000001', 'COFFEE_CHAT',
                                                                                      'Hi! I am interested in learning about AI/ML roles at big tech companies. Would love to hear about your experience at Google!',
                                                                                      'PENDING', NOW() - INTERVAL '5 days'),

                                                                                     ('30000002-0000-0000-0000-000000000002', '10000002-0000-0000-0000-000000000002', 'RESUME_REVIEW',
                                                                                      'Looking for feedback on my data science resume. Applying for summer internships in quantitative finance.',
                                                                                      'PENDING', NOW() - INTERVAL '4 days'),

                                                                                     ('30000003-0000-0000-0000-000000000003', '10000003-0000-0000-0000-000000000003', 'COFFEE_CHAT',
                                                                                      'I am a full-stack developer looking to break into FAANG. Would love career advice from someone in the industry!',
                                                                                      'PENDING', NOW() - INTERVAL '3 days'),

                                                                                     ('30000004-0000-0000-0000-000000000004', '10000004-0000-0000-0000-000000000004', 'RESUME_REVIEW',
                                                                                      'Aspiring PM seeking resume feedback for tech product management roles. Thank you!',
                                                                                      'PENDING', NOW() - INTERVAL '3 days'),

                                                                                     ('30000005-0000-0000-0000-000000000005', '10000005-0000-0000-0000-000000000005', 'COFFEE_CHAT',
                                                                                      'Pre-med student exploring healthcare consulting. Would love to learn about the consulting industry!',
                                                                                      'PENDING', NOW() - INTERVAL '2 days'),

                                                                                     ('30000006-0000-0000-0000-000000000006', '10000006-0000-0000-0000-000000000006', 'COFFEE_CHAT',
                                                                                      'Backend engineer interested in cloud technologies. Would love to chat about your work at Amazon!',
                                                                                      'PENDING', NOW() - INTERVAL '2 days'),

                                                                                     ('30000007-0000-0000-0000-000000000007', '10000007-0000-0000-0000-000000000007', 'RESUME_REVIEW',
                                                                                      'UX research student seeking feedback on resume for product design roles.',
                                                                                      'PENDING', NOW() - INTERVAL '1 day'),

                                                                                     ('30000008-0000-0000-0000-000000000008', '10000008-0000-0000-0000-000000000008', 'COFFEE_CHAT',
                                                                                      'Finance major targeting investment banking. Would appreciate insights on breaking into IB!',
                                                                                      'PENDING', NOW() - INTERVAL '1 day'),

                                                                                     ('30000009-0000-0000-0000-000000000009', '10000009-0000-0000-0000-000000000009', 'RESUME_REVIEW',
                                                                                      'Data science student applying for ML engineering internships. Looking for resume advice!',
                                                                                      'PENDING', NOW() - INTERVAL '12 hours'),

                                                                                     ('30000010-0000-0000-0000-000000000010', '10000010-0000-0000-0000-000000000010', 'COFFEE_CHAT',
                                                                                      'Communication major interested in digital marketing. Would love to learn about marketing at HubSpot!',
                                                                                      'PENDING', NOW() - INTERVAL '6 hours')
    ON CONFLICT (id) DO NOTHING;

-- =====================================================
-- VERIFICATION QUERIES
-- =====================================================
-- Run these to verify data loaded correctly:
-- SELECT COUNT(*) FROM users WHERE role = 'STUDENT'; -- Should be 10
-- SELECT COUNT(*) FROM users WHERE role = 'ALUMNI'; -- Should be 10
-- SELECT COUNT(*) FROM student_profiles; -- Should be 10
-- SELECT COUNT(*) FROM alumni_profiles; -- Should be 10
-- SELECT COUNT(*) FROM requests WHERE status = 'PENDING'; -- Should be 10