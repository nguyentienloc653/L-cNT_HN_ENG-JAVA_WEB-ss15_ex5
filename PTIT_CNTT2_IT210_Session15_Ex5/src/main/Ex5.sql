CREATE DATABASE IF NOT EXISTS session15_ex5_db;
USE session15_ex5_db;

INSERT INTO users (username) VALUES ('KienVu');

INSERT INTO vouchers (code, usage_limit, expiry_date, status) 
VALUES ('IPHONE_1K', 10, '2026-12-31 23:59:59', 'ACTIVE');

INSERT INTO vouchers (code, usage_limit, expiry_date, status) 
VALUES ('EXPIRED_SALE', 5, '2020-01-01 00:00:00', 'ACTIVE');

INSERT INTO vouchers (code, usage_limit, expiry_date, status) 
VALUES ('DISABLED_CODE', 10, '2026-12-31 23:59:59', 'INACTIVE');