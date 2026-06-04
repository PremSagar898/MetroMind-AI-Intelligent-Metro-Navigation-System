-- ================================================
-- MetroMind AI - Complete MySQL Schema
-- Based on Hyderabad Metro (HMRL) network
-- ================================================

CREATE DATABASE IF NOT EXISTS metromind_db;
USE metromind_db;

-- ------------------------------------------------
-- USERS
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100)    NOT NULL,
    email         VARCHAR(150)    NOT NULL UNIQUE,
    password_hash VARCHAR(255)    NOT NULL,
    phone         VARCHAR(15),
    role          ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
    is_active     BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_users_email (email),
    INDEX idx_users_role  (role)
);

-- ------------------------------------------------
-- METRO LINES
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS metro_lines (
    id             INT          NOT NULL AUTO_INCREMENT,
    name           VARCHAR(100) NOT NULL,
    color_code     VARCHAR(10)  NOT NULL,
    start_station  VARCHAR(100),
    end_station    VARCHAR(100),
    total_stations INT          DEFAULT 0,
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
);

-- ------------------------------------------------
-- STATIONS
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS stations (
    id             INT          NOT NULL AUTO_INCREMENT,
    name           VARCHAR(150) NOT NULL,
    code           VARCHAR(10)  NOT NULL UNIQUE,
    line_id        INT          NOT NULL,
    latitude       DECIMAL(9,6) NOT NULL,
    longitude      DECIMAL(9,6) NOT NULL,
    is_interchange BOOLEAN      NOT NULL DEFAULT FALSE,
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    delay_minutes  INT          NOT NULL DEFAULT 0,
    delay_message  VARCHAR(255),
    PRIMARY KEY (id),
    INDEX idx_stations_line (line_id),
    INDEX idx_stations_code (code),
    CONSTRAINT fk_station_line FOREIGN KEY (line_id) REFERENCES metro_lines(id)
);

-- ------------------------------------------------
-- ROUTES (adjacency — direct connections)
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS routes (
    id                    INT     NOT NULL AUTO_INCREMENT,
    source_station_id     INT     NOT NULL,
    destination_station_id INT    NOT NULL,
    line_id               INT     NOT NULL,
    distance_km           DECIMAL(5,2) NOT NULL,
    estimated_minutes     INT     NOT NULL,
    base_fare             DECIMAL(6,2) NOT NULL,
    is_active             BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    INDEX idx_route_source (source_station_id),
    INDEX idx_route_dest   (destination_station_id),
    CONSTRAINT fk_route_source FOREIGN KEY (source_station_id)      REFERENCES stations(id),
    CONSTRAINT fk_route_dest   FOREIGN KEY (destination_station_id) REFERENCES stations(id),
    CONSTRAINT fk_route_line   FOREIGN KEY (line_id)                 REFERENCES metro_lines(id)
);

-- ------------------------------------------------
-- TRIPS (user travel history)
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS trips (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    user_id               BIGINT       NOT NULL,
    source_station_id     INT          NOT NULL,
    destination_station_id INT         NOT NULL,
    path_taken            TEXT,
    fare_charged          DECIMAL(6,2) NOT NULL,
    duration_minutes      INT,
    congestion_level      ENUM('LOW','MEDIUM','HIGH') DEFAULT 'LOW',
    trip_time             TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_trip_user (user_id),
    INDEX idx_trip_time (trip_time),
    CONSTRAINT fk_trip_user   FOREIGN KEY (user_id)               REFERENCES users(id),
    CONSTRAINT fk_trip_source FOREIGN KEY (source_station_id)     REFERENCES stations(id),
    CONSTRAINT fk_trip_dest   FOREIGN KEY (destination_station_id) REFERENCES stations(id)
);

-- ------------------------------------------------
-- FAVORITES
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS favorites (
    id                INT          NOT NULL AUTO_INCREMENT,
    user_id           BIGINT       NOT NULL,
    source_station_id INT          NOT NULL,
    dest_station_id   INT          NOT NULL,
    label             VARCHAR(100),
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_favorite (user_id, source_station_id, dest_station_id),
    CONSTRAINT fk_fav_user   FOREIGN KEY (user_id)           REFERENCES users(id),
    CONSTRAINT fk_fav_source FOREIGN KEY (source_station_id) REFERENCES stations(id),
    CONSTRAINT fk_fav_dest   FOREIGN KEY (dest_station_id)   REFERENCES stations(id)
);

-- ------------------------------------------------
-- NOTIFICATIONS
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    type       ENUM('DELAY','FARE_UPDATE','SYSTEM','ALERT') NOT NULL DEFAULT 'SYSTEM',
    title      VARCHAR(200) NOT NULL,
    message    TEXT         NOT NULL,
    is_read    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_notif_user (user_id),
    INDEX idx_notif_read (is_read),
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ------------------------------------------------
-- PREDICTIONS (ML output cache)
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS predictions (
    id                  INT          NOT NULL AUTO_INCREMENT,
    station_id          INT          NOT NULL,
    congestion_level    ENUM('LOW','MEDIUM','HIGH') NOT NULL DEFAULT 'LOW',
    delay_probability   DECIMAL(4,3) NOT NULL DEFAULT 0.000,
    hour_bucket         VARCHAR(5)   NOT NULL,
    prediction_date     DATE         NOT NULL,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_prediction (station_id, hour_bucket, prediction_date),
    INDEX idx_pred_station (station_id),
    CONSTRAINT fk_pred_station FOREIGN KEY (station_id) REFERENCES stations(id)
);

-- ------------------------------------------------
-- ANALYTICS
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS analytics (
    id               INT          NOT NULL AUTO_INCREMENT,
    station_id       INT,
    route_id         INT,
    trip_count       INT          NOT NULL DEFAULT 0,
    avg_duration     DECIMAL(5,2),
    avg_congestion   DECIMAL(4,3),
    analytics_date   DATE         NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_analytics_date    (analytics_date),
    INDEX idx_analytics_station (station_id),
    CONSTRAINT fk_analytics_station FOREIGN KEY (station_id) REFERENCES stations(id),
    CONSTRAINT fk_analytics_route   FOREIGN KEY (route_id)   REFERENCES routes(id)
);

-- ------------------------------------------------
-- ADMIN LOGS
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS admin_logs (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    admin_id      BIGINT       NOT NULL,
    action        VARCHAR(100) NOT NULL,
    target_entity VARCHAR(50)  NOT NULL,
    target_id     INT,
    details       TEXT,
    performed_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_adminlog_admin (admin_id),
    INDEX idx_adminlog_time  (performed_at),
    CONSTRAINT fk_adminlog_admin FOREIGN KEY (admin_id) REFERENCES users(id)
);

-- ------------------------------------------------
-- SEED: Metro Lines (Hyderabad HMRL)
-- ------------------------------------------------
INSERT INTO metro_lines (name, color_code, start_station, end_station, total_stations) VALUES
('Red Line',   '#E53935', 'Miyapur',           'LB Nagar',          27),
('Blue Line',  '#1E88E5', 'Nagole',             'Raidurg',           28),
('Green Line', '#43A047', 'JBS Parade Ground',  'MGBS',               7);

-- ------------------------------------------------
-- SEED: Stations (Hyderabad Metro key stations)
-- ------------------------------------------------
INSERT INTO stations (name, code, line_id, latitude, longitude, is_interchange) VALUES
('Miyapur',            'MYP', 1, 17.4940, 78.3576, FALSE),
('JNTU College',       'JNT', 1, 17.4956, 78.3680, FALSE),
('KPHB Colony',        'KPH', 1, 17.4881, 78.3763, FALSE),
('Kukatpally',         'KUK', 1, 17.4844, 78.3940, FALSE),
('Balanagar',          'BAL', 1, 17.4770, 78.4121, FALSE),
('Moosapet',           'MOS', 1, 17.4688, 78.4250, FALSE),
('Bharat Nagar',       'BHN', 1, 17.4609, 78.4318, FALSE),
('Erragadda',          'ERR', 1, 17.4536, 78.4385, FALSE),
('ESI Hospital',       'ESI', 1, 17.4463, 78.4452, FALSE),
('SR Nagar',           'SRN', 1, 17.4401, 78.4519, FALSE),
('Ameerpet',           'AMP', 1, 17.4359, 78.4483, TRUE),
('Panjagutta',         'PNJ', 1, 17.4267, 78.4494, FALSE),
('Irrum Manzil',       'IRM', 1, 17.4182, 78.4486, FALSE),
('Khairatabad',        'KHB', 1, 17.4121, 78.4547, FALSE),
('Lakdi Ka Pul',       'LKP', 1, 17.4087, 78.4629, FALSE),
('Assembly',           'ASM', 1, 17.4056, 78.4692, FALSE),
('Nampally',           'NAM', 1, 17.3956, 78.4741, FALSE),
('Gandhi Bhavan',      'GDB', 1, 17.3862, 78.4755, FALSE),
('Osmania Medical',    'OSM', 1, 17.3801, 78.4797, FALSE),
('MG Bus Station',     'MGB', 1, 17.3795, 78.4870, TRUE),
('Malakpet',           'MLP', 1, 17.3762, 78.4977, FALSE),
('New Market',         'NMK', 1, 17.3726, 78.5072, FALSE),
('Musarambagh',        'MSR', 1, 17.3672, 78.5194, FALSE),
('Dilsukhnagar',       'DLK', 1, 17.3682, 78.5271, FALSE),
('Chaitanyapuri',      'CHP', 1, 17.3655, 78.5433, FALSE),
('Victoria Memorial',  'VIM', 1, 17.3572, 78.5551, FALSE),
('LB Nagar',           'LBN', 1, 17.3480, 78.5582, FALSE),
('Nagole',             'NGL', 2, 17.3842, 78.5608, FALSE),
('Uppal',              'UPL', 2, 17.3986, 78.5596, FALSE),
('Stadium',            'STD', 2, 17.4059, 78.5541, FALSE),
('NGRI',               'NGR', 2, 17.4154, 78.5468, FALSE),
('Habsiguda',          'HBS', 2, 17.4148, 78.5391, FALSE),
('Tarnaka',            'TRN', 2, 17.4212, 78.5308, FALSE),
('Mettuguda',          'MTG', 2, 17.4282, 78.5205, FALSE),
('Secunderabad East',  'SCE', 2, 17.4391, 78.5102, FALSE),
('Parade Grounds',     'PRD', 2, 17.4436, 78.5014, FALSE),
('Secunderabad West',  'SCW', 2, 17.4456, 78.4918, FALSE),
('Gandhi Hospital',    'GDH', 2, 17.4456, 78.4822, FALSE),
('Musheerabad',        'MSB', 2, 17.4454, 78.4741, FALSE),
('RTC X Roads',        'RTC', 2, 17.4453, 78.4634, FALSE),
('Chikkadpally',       'CKD', 2, 17.4457, 78.4547, FALSE),
('Narayanguda',        'NRG', 2, 17.4461, 78.4467, FALSE),
('Sultan Bazar',       'SLB', 2, 17.4434, 78.4377, FALSE),
('Koti',               'KOT', 2, 17.4394, 78.4322, FALSE),
('MG Bus Station',     'MGB2',2, 17.3795, 78.4870, TRUE),
('Ameerpet',           'AMP2',2, 17.4359, 78.4483, TRUE),
('Jubilee Hills Road#1','JHR',2, 17.4272, 78.4265, FALSE),
('Peddamma Temple',    'PDT', 2, 17.4349, 78.4088, FALSE),
('Madhapur',           'MDH', 2, 17.4432, 78.3969, FALSE),
('Durgam Cheruvu',     'DRG', 2, 17.4415, 78.3838, FALSE),
('Hitec City',         'HTC', 2, 17.4478, 78.3741, FALSE),
('Raidurg',            'RDG', 2, 17.4447, 78.3663, FALSE),
('JBS Parade Ground',  'JBS', 3, 17.4449, 78.4993, FALSE),
('Secunderabad West',  'SCW2',3, 17.4456, 78.4918, TRUE),
('Gandhi Hospital',    'GDH2',3, 17.4456, 78.4822, FALSE),
('Musheerabad',        'MSB2',3, 17.4454, 78.4741, FALSE),
('RTC X Roads',        'RTC2',3, 17.4453, 78.4634, FALSE),
('Chikkadpally',       'CKD2',3, 17.4457, 78.4547, FALSE),
('Narayanguda',        'NRG2',3, 17.4461, 78.4467, FALSE),
('Sultan Bazar',       'SLB2',3, 17.4434, 78.4377, FALSE),
('MG Bus Station',     'MGB3',3, 17.3795, 78.4870, TRUE);

-- Seed admin user (password: Admin@1234)
INSERT INTO users (name, email, password_hash, phone, role) VALUES
('MetroMind Admin', 'admin@metromind.com',
 '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',
 '9999999999', 'ADMIN');
