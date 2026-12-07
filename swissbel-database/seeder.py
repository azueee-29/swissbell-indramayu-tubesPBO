import mysql.connector
import random
from datetime import datetime, timedelta

# Koneksi ke database MySQL Laragon
conn = mysql.connector.connect(
    host="localhost",
    user="root",
    password="",
    database="db_swissbel_indramayu"
)
cursor = conn.cursor()

# 1. Insert Tipe Kamar (6 Data)
tipe_kamar_data = [
    ('Superior', 550000, 2, 'City View, Street View', 'AC, TV, WiFi, Meja Kerja, Kamar Mandi Dalam, Shower'),
    ('Deluxe', 750000, 2, 'City View, Pool View', 'AC, TV, WiFi, Meja Kerja, Safe Deposit Box, Shower'),
    ('Grand Deluxe', 950000, 2, 'City View, Pool View', 'AC, TV, WiFi, Balkon, Bathtub, Mini Bar'),
    ('Premier', 1150000, 3, 'City View, Pool View', 'AC, TV, WiFi, Living Area, Bathtub, Mini Bar, Sofa'),
    ('Junior Suite', 1500000, 3, 'City View, Pool View', 'AC, TV, WiFi, Ruang Tamu Terpisah, Sofa Bed, Bathtub'),
    ('Executive Suite', 2000000, 4, 'City View, Pool View', 'AC, TV, WiFi, Living Room, Mini Bar, Bathtub, Butler Service')
]
cursor.executemany(
    "INSERT INTO tipe_kamar (nama_tipe, harga_per_malam, kapasitas, view_tersedia, fasilitas_kamar) VALUES (%s,%s,%s,%s,%s)",
    tipe_kamar_data
)

# 2. Insert User (5 Data)
user_data = [
    ('admin', 'admin123', 'Suparman', 'ADMIN', '0812-0001-0001', 'Ya', '2026-01-01'),
    ('resepsionis1', 'resep123', 'Yuli Andriani', 'ADMIN', '0821-0002-0002', 'Ya', '2026-01-15'),
    ('resepsionis2', 'resep456', 'Lastri Wulandari', 'ADMIN', '0813-0003-0003', 'Ya', '2026-02-01'),
    ('kasir1', 'kasir123', 'Doni Prasetyo', 'ADMIN', '0852-0004-0004', 'Ya', '2026-01-10'),
    ('kasir2', 'kasir456', 'Rina Susanti', 'ADMIN', '0878-0005-0005', 'Ya', '2026-03-01')
]
cursor.executemany(
    "INSERT INTO user (username, password, nama_lengkap, role, no_telp, aktif, created_at) VALUES (%s,%s,%s,%s,%s,%s,%s)",
    user_data
)

# 3. Insert Layanan Tambahan (12 Data)
layanan_data = [
    ('Swiss-Bistro™ Breakfast', 'Restoran', 85000, 'per orang', 'Buffet breakfast, buka 06:00-10:00'),
    ('Swiss-Bistro™ Dinner', 'Restoran', 120000, 'per orang', 'A la carte dinner, buka 18:00-22:00'),
    ('Room Service', 'Restoran', 50000, 'per order', 'Biaya antar + harga menu, 24 jam'),
    ('Laundry Regular', 'Laundry', 25000, 'per kg', 'Selesai 24 jam'),
    ('Laundry Express', 'Laundry', 45000, 'per kg', 'Selesai 4 jam'),
    ('Spa & Massage 60 menit', 'Spa', 175000, 'per sesi', 'In-room, 10:00-23:00'),
    ('Spa & Massage 90 menit', 'Spa', 250000, 'per sesi', 'In-room, 10:00-23:00'),
    ('Airport Transfer', 'Transport', 150000, 'per trip', 'Jemput/antar Bandara Kertajati'),
    ('Extra Bed', 'Kamar', 200000, 'per malam', 'Tersedia sesuai kapasitas'),
    ('Mini Bar Refill', 'Mini Bar', 75000, 'per item', 'Khusus kamar Grand Deluxe ke atas'),
    ('Parking', 'Parkir', 25000, 'per malam', 'Area parkir basement'),
    ('Ngarot Lounge Cover', 'Lounge', 50000, 'per orang', 'Live music 16:00-01:00')
]
cursor.executemany(
    "INSERT INTO layanan_tambahan (nama_layanan, kategori, harga, satuan, keterangan) VALUES (%s,%s,%s,%s,%s)",
    layanan_data
)

# 4. Insert Fasilitas (17 Data)
fasilitas_data = [
    ('Swiss-Bistro™', 'Restoran', '06:00-22:00', '120 orang', 'All-day dining, buffet breakfast & a la carte'),
    ('Room Service', 'Restoran', '24 jam', '-', 'Pesan dari kamar, tersedia 24 jam'),
    ('Kolam Renang Dewasa', 'Rekreasi', '06:00-18:00', '30 orang', 'Kedalaman 1.2 meter, outdoor'),
    ('Kolam Renang Anak', 'Rekreasi', '06:00-18:00', '20 orang', 'Kedalaman 0.6 meter, outdoor'),
    ('Gym / Fitness Center', 'Olahraga', '06:00-22:00', '20 orang', 'Khusus tamu menginap, cardio & strength'),
    ('Spa & Massage', 'Kesehatan', '10:00-23:00', '10 orang', 'In-room service, hubungi +62 811-1118-6007'),
    ('Kids Playground', 'Rekreasi', '24 jam', '20 anak', 'Di area lobby'),
    ('Ngarot Lounge', 'Lounge', '16:00-01:00', '60 orang', 'Live music, kopi premium, menu Indonesia & internasional'),
    ('Meeting Room A', 'Bisnis', '08:00-20:00', '30 orang', 'Proyektor, whiteboard, AC, catering tersedia'),
    ('Meeting Room B', 'Bisnis', '08:00-20:00', '20 orang', 'Ruang diskusi menengah'),
    ('Meeting Room C', 'Bisnis', '08:00-20:00', '15 orang', 'Ruang diskusi kecil'),
    ('Meeting Room D', 'Bisnis', '08:00-20:00', '50 orang', 'Ruang seminar'),
    ('Meeting Room E', 'Bisnis', '08:00-20:00', '40 orang', 'Ruang workshop'),
    ('Ballroom A', 'Acara', '08:00-24:00', '300 orang', 'Pernikahan, seminar besar, gala dinner'),
    ('Ballroom B', 'Acara', '08:00-24:00', '200 orang', 'Acara sedang'),
    ('Ballroom C', 'Acara', '08:00-24:00', '150 orang', 'Acara kecil-menengah'),
    ('Parkir Basement', 'Transportasi', '24 jam', '80 mobil', 'Valet tersedia, CCTV 24 jam')
]
cursor.executemany(
    "INSERT INTO fasilitas (nama_fasilitas, kategori, jam_operasional, kapasitas, keterangan) VALUES (%s,%s,%s,%s,%s)",
    fasilitas_data
)

# 5. Generate 115 Kamar (Lantai 1-5, masing-masing 23 kamar)
kamar_data = []
views = ["City View", "Street View", "Pool View"]
statuses = ["TERSEDIA", "TERSEDIA", "TERSEDIA", "TERISI", "MAINTENANCE"]

for lantai in range(1, 6):
    for no in range(1, 24):
        nomor_kamar = f"{lantai}{no:02d}"
        id_tipe = random.randint(1, 6)
        status = random.choice(statuses)
        view = random.choice(views)
        conn_room = "Ya" if no % 5 == 0 else "Tidak"
        kamar_data.append((nomor_kamar, id_tipe, lantai, status, view, conn_room))

cursor.executemany(
    "INSERT INTO kamar (nomor_kamar, id_tipe, lantai, status, view, connecting_room) VALUES (%s, %s, %s, %s, %s, %s)",
    kamar_data
)
conn.commit()
print("Data Master & 115 Kamar selesai!")

# 6. Generate 100.000 Tamu + 200.000 Reservasi + 200.000 Pembayaran = 500.000 Data
nama_depan = ["Riana", "Bachtiar", "Siti", "Ahmad", "Dewi", "Muhammad", "Lia", "Hendra", "Nurul", "Dede", "Eko", "Gita", "Wahyu", "Indah"]
nama_belakang = ["Dewi Lestari", "Maulana", "Nurhaliza", "Fauzan", "Rahayu", "Rizki", "Anggraeni", "Wijaya", "Hikmah", "Firmansyah", "Pratama", "Saputra"]
kota = ["Indramayu", "Cirebon", "Bandung", "Jakarta Pusat", "Semarang", "Surabaya", "Yogyakarta"]
metode = ["Transfer Bank", "Tunai", "QRIS", "Kartu Debit", "Kartu Kredit"]
harga_tipe = {1: 550000, 2: 750000, 3: 950000, 4: 1150000, 5: 1500000, 6: 2000000}

BATCH_SIZE = 10000
base_date = datetime(2026, 1, 1)

# Insert 100.000 Tamu
for b in range(10):
    tamu_batch = []
    for i in range(BATCH_SIZE):
        idx = b * BATCH_SIZE + i + 1
        nama = f"{random.choice(nama_depan)} {random.choice(nama_belakang)}"
        nik = f"3209{idx:012d}"
        telp = f"08{random.randint(11,99)}-{random.randint(1000,9999)}-{random.randint(1000,9999)}"
        email = f"tamu{idx}@email.com"
        alamat = f"Jl. Raya No.{random.randint(1,200)}, {random.choice(kota)}"
        jk = random.choice(["L", "P"])
        tgl = (base_date + timedelta(days=random.randint(0, 300))).strftime("%Y-%m-%d")
        tamu_batch.append((nama, nik, telp, email, alamat, jk, tgl))
    cursor.executemany(
        "INSERT INTO tamu (nama_lengkap, nik, no_telp, email, alamat, jenis_kelamin, created_at) VALUES (%s,%s,%s,%s,%s,%s,%s)",
        tamu_batch
    )
    conn.commit()
print("100.000 data tamu selesai!")

# Insert 200.000 Reservasi & 200.000 Pembayaran
for b in range(20):
    res_batch = []
    pay_batch = []
    for i in range(BATCH_SIZE):
        idx = b * BATCH_SIZE + i + 1
        id_tamu = random.randint(1, 100000)
        id_kamar = random.randint(1, 115)
        id_user = random.randint(1, 5)
        malam = random.randint(1, 5)
        tgl_in = base_date + timedelta(days=random.randint(0, 330))
        tgl_out = tgl_in + timedelta(days=malam)
        harga = harga_tipe[random.randint(1, 6)]
        total_kamar = harga * malam
        tambahan = random.choice([0, 85000, 150000, 200000, 300000])
        total_tagihan = total_kamar + tambahan
        status_res = random.choice(["SELESAI", "SELESAI", "AKTIF", "BATAL"])
        res_batch.append((id_tamu, id_kamar, id_user, tgl_in.strftime("%Y-%m-%d"), tgl_out.strftime("%Y-%m-%d"), malam, total_kamar, tambahan, total_tagihan, status_res, "-"))
        
        status_bayar = "LUNAS" if status_res == "SELESAI" else random.choice(["DP", "LUNAS"])
        jml_bayar = total_tagihan if status_bayar == "LUNAS" else total_tagihan / 2
        pay_batch.append((idx, jml_bayar, random.choice(metode), tgl_in.strftime("%Y-%m-%d"), status_bayar, f"TRF-{idx:06d}-2026", "-"))

    cursor.executemany(
        "INSERT INTO reservasi (id_tamu, id_kamar, id_user, tgl_masuk, tgl_keluar, jumlah_malam, total_kamar, biaya_tambahan, total_tagihan, status, catatan) VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)",
        res_batch
    )
    cursor.executemany(
        "INSERT INTO pembayaran (id_reservasi, jumlah_bayar, metode_bayar, tgl_bayar, status_bayar, no_referensi, keterangan) VALUES (%s,%s,%s,%s,%s,%s,%s)",
        pay_batch
    )
    conn.commit()
print("SUKSES TOTAL 500.000+ DATA!")

cursor.close()
conn.close()