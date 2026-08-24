-- Crea el usuario de aplicación y le otorga permisos sobre la base de datos moneyflow.
-- Se ejecuta en el contenedor de MariaDB después de init.sql (que crea la base de datos).
CREATE USER IF NOT EXISTS 'moneyflow'@'%' IDENTIFIED BY 'moneyflow123';
GRANT ALL PRIVILEGES ON moneyflow.* TO 'moneyflow'@'%';
FLUSH PRIVILEGES;
