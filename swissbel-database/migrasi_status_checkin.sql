USE db_swissbel_indramayu;
ALTER TABLE reservasi MODIFY status ENUM('AKTIF','CHECKIN','SELESAI','BATAL') DEFAULT 'AKTIF';
