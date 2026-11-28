-- Se ejecuta solo la primera vez que se crea el volumen de MySQL.
CREATE DATABASE IF NOT EXISTS captacion_prospectos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS captacion_eventos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON captacion_prospectos.* TO 'captacion'@'%';
GRANT ALL PRIVILEGES ON captacion_eventos.* TO 'captacion'@'%';
FLUSH PRIVILEGES;
