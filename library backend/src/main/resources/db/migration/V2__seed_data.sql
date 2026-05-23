-- =============================================
-- V2: Seed Data for Development
-- =============================================

INSERT INTO book (title, author, isbn, category, total_copies, available_copies, shelf_location) VALUES
('Clean Code', 'Robert C. Martin', '978-0132350884', 'Software Engineering', 5, 5, 'A-101'),
('The Pragmatic Programmer', 'David Thomas', '978-0201616224', 'Software Engineering', 3, 3, 'A-102'),
('Design Patterns', 'Gang of Four', '978-0201633610', 'Software Architecture', 4, 4, 'B-201'),
('Spring in Action', 'Craig Walls', '978-1617294945', 'Java', 6, 6, 'C-301'),
('Effective Java', 'Joshua Bloch', '978-0134685991', 'Java', 4, 4, 'C-302'),
('Domain-Driven Design', 'Eric Evans', '978-0321125217', 'Software Architecture', 2, 2, 'B-202'),
('The Mythical Man-Month', 'Frederick Brooks', '978-0201835953', 'Project Management', 3, 3, 'D-401'),
('Introduction to Algorithms', 'Cormen et al.', '978-0262033848', 'Computer Science', 5, 5, 'E-501');

INSERT INTO member (name, email, status) VALUES
('Alice Johnson', 'alice.johnson@example.com', 'ACTIVE'),
('Bob Smith', 'bob.smith@example.com', 'ACTIVE'),
('Carol White', 'carol.white@example.com', 'ACTIVE'),
('David Brown', 'david.brown@example.com', 'INACTIVE');
