-- ============================================
-- Sample Data for Campus Project Management System
-- ============================================

USE campus_project_db;

-- Clear existing data (optional - for fresh installation)
-- Uncomment the following lines if you want to start fresh
/*
DELETE FROM chat_messages;
DELETE FROM chat_room_members;
DELETE FROM chat_rooms;
DELETE FROM applications;
DELETE FROM projects;
DELETE FROM mahasiswa;
DELETE FROM dosen;
DELETE FROM users;
*/

-- ============================================
-- 1. INSERT SAMPLE USERS (Dosen)
-- ============================================

INSERT INTO users (id, name, email, password, user_type) VALUES
('DSN001', 'Dr. Budi Santoso', 'budi.santoso@university.ac.id', 'password123', 'DOSEN'),
('DSN002', 'Prof. Siti Rahayu', 'siti.rahayu@university.ac.id', 'password123', 'DOSEN'),
('DSN003', 'Dr. Ahmad Wijaya', 'ahmad.wijaya@university.ac.id', 'password123', 'DOSEN'),
('DSN004', 'Dr. Lisa Permata', 'lisa.permata@university.ac.id', 'password123', 'DOSEN'),
('DSN005', 'Prof. Eko Prasetyo', 'eko.prasetyo@university.ac.id', 'password123', 'DOSEN');

-- ============================================
-- 2. INSERT SAMPLE USERS (Mahasiswa)
-- ============================================

INSERT INTO users (id, name, email, password, user_type) VALUES
('MHS001', 'Andi Pratama', 'andi.pratama@student.university.ac.id', 'password123', 'MAHASISWA'),
('MHS002', 'Dewi Sartika', 'dewi.sartika@student.university.ac.id', 'password123', 'MAHASISWA'),
('MHS003', 'Rizki Firmansyah', 'rizki.firmansyah@student.university.ac.id', 'password123', 'MAHASISWA'),
('MHS004', 'Maya Putri', 'maya.putri@student.university.ac.id', 'password123', 'MAHASISWA'),
('MHS005', 'Fajar Nugroho', 'fajar.nugroho@student.university.ac.id', 'password123', 'MAHASISWA'),
('MHS006', 'Indira Sari', 'indira.sari@student.university.ac.id', 'password123', 'MAHASISWA'),
('MHS007', 'Bayu Aditya', 'bayu.aditya@student.university.ac.id', 'password123', 'MAHASISWA'),
('MHS008', 'Citra Handayani', 'citra.handayani@student.university.ac.id', 'password123', 'MAHASISWA');

-- ============================================
-- 3. INSERT DOSEN DETAILS
-- ============================================

INSERT INTO dosen (user_id, nip, fakultas, jurusan) VALUES
('DSN001', '199001011985031001', 'Fakultas Teknik', 'Teknik Informatika'),
('DSN002', '198505152010122001', 'Fakultas Teknik', 'Sistem Informasi'),
('DSN003', '197712101998031002', 'Fakultas Teknik', 'Teknik Elektro'),
('DSN004', '198203251987032001', 'Fakultas Ekonomi', 'Manajemen'),
('DSN005', '196808101990031001', 'Fakultas Teknik', 'Teknik Informatika');

-- ============================================
-- 4. INSERT MAHASISWA DETAILS
-- ============================================

INSERT INTO mahasiswa (user_id, nim, fakultas, jurusan, semester) VALUES
('MHS001', '2021110001', 'Fakultas Teknik', 'Teknik Informatika', 6),
('MHS002', '2021110002', 'Fakultas Teknik', 'Sistem Informasi', 6),
('MHS003', '2020110003', 'Fakultas Teknik', 'Teknik Informatika', 8),
('MHS004', '2021110004', 'Fakultas Teknik', 'Sistem Informasi', 6),
('MHS005', '2022110005', 'Fakultas Teknik', 'Teknik Elektro', 4),
('MHS006', '2021110006', 'Fakultas Ekonomi', 'Manajemen', 6),
('MHS007', '2020110007', 'Fakultas Teknik', 'Teknik Informatika', 8),
('MHS008', '2022110008', 'Fakultas Teknik', 'Sistem Informasi', 4);

-- ============================================
-- 5. INSERT SAMPLE PROJECTS
-- ============================================

INSERT INTO projects (id, title, description, requirements, deadline, max_participants, dosen_id, status) VALUES
('PRJ001', 'Sistem Informasi Perpustakaan Digital', 
 'Pengembangan sistem informasi perpustakaan digital untuk mengelola koleksi buku, peminjaman, dan pengembalian secara online. Sistem ini akan memiliki fitur pencarian buku, manajemen user, dan laporan statistik.',
 'Mahasiswa semester 6 ke atas, menguasai Java/PHP, database MySQL, dan memiliki pengalaman web development',
 '2025-12-31', 3, 'DSN001', 'OPEN'),

('PRJ002', 'Aplikasi Mobile E-Commerce', 
 'Pembuatan aplikasi mobile e-commerce untuk UMKM dengan fitur katalog produk, keranjang belanja, pembayaran online, dan tracking pengiriman.',
 'Mahasiswa semester 5 ke atas, menguasai Flutter/React Native, REST API, dan database management',
 '2025-11-30', 4, 'DSN002', 'OPEN'),

('PRJ003', 'IoT Smart Home System', 
 'Pengembangan sistem rumah pintar berbasis IoT dengan sensor suhu, kelembaban, dan kontrol perangkat elektronik melalui aplikasi mobile.',
 'Mahasiswa semester 6 ke atas, menguasai Arduino/Raspberry Pi, sensor IoT, dan mobile programming',
 '2026-01-15', 2, 'DSN003', 'OPEN'),

('PRJ004', 'Sistem Manajemen Keuangan Personal', 
 'Aplikasi web untuk mengelola keuangan personal dengan fitur budgeting, tracking expenses, dan financial planning.',
 'Mahasiswa semester 5 ke atas, menguasai web development (HTML, CSS, JavaScript), database, dan UI/UX design',
 '2025-10-31', 3, 'DSN004', 'OPEN'),

('PRJ005', 'Machine Learning untuk Prediksi Cuaca', 
 'Penelitian dan implementasi algoritma machine learning untuk prediksi cuaca berdasarkan data historis.',
 'Mahasiswa semester 7 ke atas, menguasai Python, machine learning libraries (scikit-learn, TensorFlow), dan statistik',
 '2026-02-28', 2, 'DSN001', 'OPEN'),

('PRJ006', 'Blockchain-based Voting System', 
 'Pengembangan sistem voting berbasis blockchain untuk memastikan transparansi dan keamanan dalam pemilihan.',
 'Mahasiswa semester 8, menguasai blockchain technology, smart contracts, dan cryptography',
 '2025-09-30', 2, 'DSN005', 'CLOSED'),

('PRJ007', 'Aplikasi Manajemen Inventori', 
 'Sistem manajemen inventori untuk toko dengan fitur barcode scanning dan real-time stock monitoring.',
 'Mahasiswa semester 5 ke atas, menguasai web development dan database management',
 '2025-12-15', 3, 'DSN002', 'COMPLETED');

-- ============================================
-- 6. INSERT SAMPLE APPLICATIONS
-- ============================================

INSERT INTO applications (id, project_id, mahasiswa_id, motivation, status, notes) VALUES
('APP001', 'PRJ001', 'MHS001', 
 'Saya tertarik dengan pengembangan sistem informasi perpustakaan karena ingin meningkatkan kemampuan dalam database management dan web development. Saya sudah memiliki pengalaman membuat website sederhana menggunakan PHP dan MySQL.',
 'ACCEPTED', 'Aplikasi diterima. Mahasiswa menunjukkan antusiasme tinggi dan memiliki basic skills yang memadai.'),

('APP002', 'PRJ001', 'MHS003', 
 'Proyek ini sesuai dengan minat saya di bidang software engineering. Saya ingin berkontribusi dalam pembuatan fitur pencarian dan sistem manajemen user.',
 'ACCEPTED', 'Diterima sebagai anggota tim. Mahasiswa memiliki pengalaman yang baik dalam Java programming.'),

('APP003', 'PRJ002', 'MHS002', 
 'Saya sangat tertarik dengan mobile development dan e-commerce. Saya sudah pernah membuat aplikasi mobile sederhana menggunakan Flutter dan ingin mengembangkan kemampuan tersebut.',
 'PENDING', NULL),

('APP004', 'PRJ002', 'MHS004', 
 'E-commerce adalah bidang yang sangat menarik bagi saya. Saya memiliki pemahaman tentang UI/UX design dan ingin menerapkannya dalam proyek ini.',
 'ACCEPTED', 'Diterima dengan fokus pada UI/UX design dan front-end development.'),

('APP005', 'PRJ003', 'MHS005', 
 'IoT adalah passion saya. Saya sudah pernah mengerjakan proyek Arduino dan tertarik untuk mengembangkan smart home system.',
 'ACCEPTED', 'Diterima. Mahasiswa memiliki background yang sesuai dengan kebutuhan proyek IoT.'),

('APP006', 'PRJ004', 'MHS006', 
 'Sebagai mahasiswa manajemen yang juga tertarik dengan teknologi, saya ingin berkontribusi dalam aspek business logic dan user experience dari aplikasi keuangan personal.',
 'ACCEPTED', 'Diterima untuk memberikan perspektif bisnis dan manajemen dalam pengembangan aplikasi.'),

('APP007', 'PRJ001', 'MHS007', 
 'Saya ingin bergabung dalam proyek ini untuk mengasah skill programming dan database management saya.',
 'REJECTED', 'Tim sudah penuh. Silakan apply ke proyek lain yang sesuai dengan skill Anda.'),

('APP008', 'PRJ005', 'MHS003', 
 'Machine learning adalah bidang yang sangat saya minati. Saya sudah mempelajari Python dan basic ML algorithms.',
 'PENDING', NULL),

('APP009', 'PRJ007', 'MHS008', 
 'Saya tertarik dengan project inventory management dan sudah menyelesaikan project ini.',
 'ACCEPTED', 'Project sudah selesai dengan baik. Mahasiswa berkontribusi dalam pengembangan sistem barcode.'),

('APP010', 'PRJ002', 'MHS005', 
 'Saya ingin apply ke project e-commerce setelah project IoT selesai.',
 'REJECTED', 'Mahasiswa masih memiliki project aktif lain. Silakan apply setelah project selesai.');

-- ============================================
-- 7. INSERT SAMPLE CHAT ROOMS
-- ============================================

INSERT INTO chat_rooms (id, name, description, room_type, project_id, created_by) VALUES
('ROOM001', 'Project: Sistem Informasi Perpustakaan Digital', 'Chat room for project collaboration', 'PROJECT', 'PRJ001', 'DSN001'),
('ROOM002', 'Project: Aplikasi Mobile E-Commerce', 'Chat room for project collaboration', 'PROJECT', 'PRJ002', 'DSN002'),
('ROOM003', 'Project: IoT Smart Home System', 'Chat room for project collaboration', 'PROJECT', 'PRJ003', 'DSN003'),
('ROOM004', 'Project: Sistem Manajemen Keuangan Personal', 'Chat room for project collaboration', 'PROJECT', 'PRJ004', 'DSN004');

-- ============================================
-- 8. INSERT CHAT ROOM MEMBERS
-- ============================================

-- Room 1 members (PRJ001)
INSERT INTO chat_room_members (room_id, user_id, role) VALUES
('ROOM001', 'DSN001', 'ADMIN'),
('ROOM001', 'MHS001', 'MEMBER'),
('ROOM001', 'MHS003', 'MEMBER');

-- Room 2 members (PRJ002)
INSERT INTO chat_room_members (room_id, user_id, role) VALUES
('ROOM002', 'DSN002', 'ADMIN'),
('ROOM002', 'MHS004', 'MEMBER');

-- Room 3 members (PRJ003)
INSERT INTO chat_room_members (room_id, user_id, role) VALUES
('ROOM003', 'DSN003', 'ADMIN'),
('ROOM003', 'MHS005', 'MEMBER');

-- Room 4 members (PRJ004)
INSERT INTO chat_room_members (room_id, user_id, role) VALUES
('ROOM004', 'DSN004', 'ADMIN'),
('ROOM004', 'MHS006', 'MEMBER');

-- ============================================
-- 9. INSERT SAMPLE CHAT MESSAGES
-- ============================================

INSERT INTO chat_messages (room_id, sender_id, message, message_type) VALUES
-- Messages for Room 1 (PRJ001)
('ROOM001', 'DSN001', 'Selamat datang di chat room proyek Sistem Informasi Perpustakaan Digital! Mari kita diskusikan pembagian tugas.', 'TEXT'),
('ROOM001', 'MHS001', 'Terima kasih Pak. Saya siap berkontribusi dalam proyek ini.', 'TEXT'),
('ROOM001', 'MHS003', 'Saya juga siap Pak. Apakah ada timeline khusus yang perlu kita ikuti?', 'TEXT'),
('ROOM001', 'DSN001', 'Timeline akan saya share minggu depan. Untuk sementara, silakan review requirements yang sudah diberikan.', 'TEXT'),
('ROOM001', 'MHS001', 'Baik Pak. Saya akan fokus pada bagian database design dulu.', 'TEXT'),

-- Messages for Room 2 (PRJ002)
('ROOM002', 'DSN002', 'Halo! Selamat bergabung di proyek e-commerce. Kita akan mulai dengan wireframing dan system design.', 'TEXT'),
('ROOM002', 'MHS004', 'Siap Bu. Saya sudah menyiapkan beberapa referensi UI/UX untuk e-commerce mobile app.', 'TEXT'),
('ROOM002', 'DSN002', 'Bagus! Silakan share di chat ini nanti ya.', 'TEXT'),

-- Messages for Room 3 (PRJ003)
('ROOM003', 'DSN003', 'Project IoT Smart Home dimulai! Kita akan fokus pada sensor integration dan mobile control.', 'TEXT'),
('ROOM003', 'MHS005', 'Saya sudah mulai research tentang sensor yang akan digunakan Pak.', 'TEXT'),

-- Messages for Room 4 (PRJ004)
('ROOM004', 'DSN004', 'Selamat datang! Untuk proyek manajemen keuangan, kita perlu memahami user needs terlebih dahulu.', 'TEXT'),
('ROOM004', 'MHS006', 'Saya bisa bantu untuk user research dan business requirement analysis Bu.', 'TEXT');

-- ============================================
-- 10. VERIFICATION QUERIES
-- ============================================

-- Check data insertion
SELECT 'Data insertion completed!' as status;

-- Show summary statistics
SELECT 'Users created:' as metric, COUNT(*) as count FROM users
UNION ALL
SELECT 'Dosen created:', COUNT(*) FROM dosen
UNION ALL
SELECT 'Mahasiswa created:', COUNT(*) FROM mahasiswa
UNION ALL
SELECT 'Projects created:', COUNT(*) FROM projects
UNION ALL
SELECT 'Applications created:', COUNT(*) FROM applications
UNION ALL
SELECT 'Chat rooms created:', COUNT(*) FROM chat_rooms
UNION ALL
SELECT 'Chat messages created:', COUNT(*) FROM chat_messages;

-- Show sample login credentials
SELECT 
    'SAMPLE LOGIN CREDENTIALS' as info,
    '' as email,
    '' as password,
    '' as user_type
UNION ALL
SELECT '', 'budi.santoso@university.ac.id', 'password123', 'DOSEN'
UNION ALL
SELECT '', 'andi.pratama@student.university.ac.id', 'password123', 'MAHASISWA'
UNION ALL
SELECT '', 'dewi.sartika@student.university.ac.id', 'password123', 'MAHASISWA';

-- ============================================
-- END OF SAMPLE DATA
-- ============================================
