-- V3 (dev profile only): Sample student records for local development.
-- Loaded ONLY when Spring profile 'dev' adds classpath:db/dev-migration to Flyway locations.
-- Default password for all sample accounts below: Student@123

INSERT INTO students (name, age, gender, email, mobile, course, address, username, password_hash)
VALUES
    ('Aarav Sharma',   20, 'Male',   'aarav.sharma@example.edu',   '9876543210', 'B.Tech Computer Science', '14 MG Road, Bengaluru',       'aarav01',  '$2a$10$AsJq8Gl4sIYHq34XweqRDeyGqB0XRoMmdX2LBoPfOLS6kjep7fCvK'),
    ('Priya Nair',     21, 'Female', 'priya.nair@example.edu',     '9876543211', 'B.Sc Data Science',       '22 Marine Drive, Kochi',      'priya02',  '$2a$10$GeQATo9kibMeyIsUWv36ieeCwSLUw.nPBHapcIEceKRfSc/zaC7xK'),
    ('Rohan Verma',    19, 'Male',   'rohan.verma@example.edu',    '9876543212', 'BCA',                     '8 Park Street, Kolkata',      'rohan03',  '$2a$10$kwgO.s7/2YvJxlj.aTN9bu6NAmPHZ0ZdUC/Tf2y6cFYc1YeUpUn8K'),
    ('Meera Kulkarni', 22, 'Female', 'meera.kulkarni@example.edu', '9876543213', 'M.Sc Computer Science',   '45 FC Road, Pune',            'meera04',  '$2a$10$Oeq12zGlmb4aOXkejNhK7uZk0vQ4XbM4o/7VunKFHqhqou8XfjDpG'),
    ('Alex Jordan',    20, 'Other',  'alex.jordan@example.edu',    '9876543214', 'B.Tech IT',               '19 Jubilee Hills, Hyderabad', 'alexj05',  '$2a$10$Ab/E4do3WbRD.lUO.D.I7OFn3Ku3uyR7r2CMl6eYCJe7kt170ewRO'),
    ('Neha Deshmukh',  21, 'Female', 'neha.deshmukh@example.edu',  '9876543215', 'B.Tech Computer Science', '7 Koregaon Park, Pune',       'neha06',   '$2a$10$xg9W6eT1EeZAu.pdpIpS4.//U/kWadkc69XvFd2bYwN02uQZZt82S')
ON DUPLICATE KEY UPDATE username = VALUES(username);
