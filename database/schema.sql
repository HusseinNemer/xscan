-- XScan database structure.
-- Rebuilt from the project report and the queries in the code. It holds no real people.
CREATE DATABASE IF NOT EXISTS xscanf CHARACTER SET utf8mb4;
USE xscanf;

CREATE TABLE users (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       ENUM('patient', 'technician', 'radiologist') NOT NULL,
    is_active  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE patients (
    user_id    INT PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    age        INT,
    email      VARCHAR(100),
    is_active  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE technicians (
    user_id    INT PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    shift      VARCHAR(20),
    is_active  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE radiologists (
    user_id    INT PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    is_active  BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE scans (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    type             VARCHAR(50) NOT NULL,
    duration_minutes INT NOT NULL,
    price            DECIMAL(8, 2) NOT NULL,
    is_active        BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE scheduled_scans (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    patient_id   INT NOT NULL,
    scan_id      INT NOT NULL,
    scan_date    DATE NOT NULL,
    scan_time    TIME NOT NULL,
    patient_note TEXT,
    is_active    BOOLEAN NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY patient_slot (patient_id, scan_date, scan_time, scan_id),
    FOREIGN KEY (patient_id) REFERENCES patients (user_id),
    FOREIGN KEY (scan_id) REFERENCES scans (id)
);

CREATE TABLE medical_images (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    patient_id        INT NOT NULL,
    technician_id     INT NOT NULL,
    scheduled_scan_id INT NOT NULL,
    image_url         VARCHAR(500) NOT NULL,
    is_active         BOOLEAN NOT NULL DEFAULT TRUE,
    uploaded_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients (user_id),
    FOREIGN KEY (technician_id) REFERENCES technicians (user_id),
    FOREIGN KEY (scheduled_scan_id) REFERENCES scheduled_scans (id)
);

CREATE TABLE reports (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    patient_id        INT NOT NULL,
    radiologist_id    INT NOT NULL,
    scheduled_scan_id INT NOT NULL,
    report_text       TEXT NOT NULL,
    is_active         BOOLEAN NOT NULL DEFAULT TRUE,
    created_at        DATETIME,
    updated_at        DATETIME,
    FOREIGN KEY (patient_id) REFERENCES patients (user_id),
    FOREIGN KEY (radiologist_id) REFERENCES radiologists (user_id),
    FOREIGN KEY (scheduled_scan_id) REFERENCES scheduled_scans (id)
);

CREATE TABLE doctors (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    Dname          VARCHAR(100) NOT NULL,
    phonenb        VARCHAR(30),
    country        VARCHAR(50),
    city           VARCHAR(50),
    specialization VARCHAR(100),
    urls           VARCHAR(255)
);

-- The code uses these ids: 1 CT, 2 X-ray, 3 Echo, 4 Ultrasound.
INSERT INTO scans (id, type, duration_minutes, price, is_active) VALUES
    (1, 'CT', 30, 150.00, TRUE),
    (2, 'X-ray', 15, 50.00, TRUE),
    (3, 'Echo', 25, 120.00, TRUE),
    (4, 'Ultrasound', 20, 80.00, TRUE),
    (5, 'MRI', 45, 400.00, FALSE);

-- A made-up doctor, for testing the directory page.
INSERT INTO doctors (Dname, phonenb, country, city, specialization, urls) VALUES
    ('Dr. Test Example', '00 000 000', 'Lebanon', 'Beirut', 'Radiology', 'https://example.com');
