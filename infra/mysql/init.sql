CREATE DATABASE IF NOT EXISTS realestate_auth CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS realestate_users CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS realestate_properties CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS realestate_search CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS realestate_enquiries CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS realestate_visits CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS realestate_notifications CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON realestate_auth.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON realestate_users.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON realestate_properties.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON realestate_search.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON realestate_enquiries.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON realestate_visits.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON realestate_notifications.* TO 'root'@'%';
FLUSH PRIVILEGES;
