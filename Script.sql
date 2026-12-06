CREATE DATABASE IF NOT EXISTS `bosque_aureo`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `bosque_aureo`;

CREATE TABLE IF NOT EXISTS `profesor` (
                                          `id` int NOT NULL AUTO_INCREMENT,
                                          `rut` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL,
    `nombre_completo` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    `telefono` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL,
    `modalidad_pago` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `rut` (`rut`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `arriendo` (
                                          `id` int NOT NULL AUTO_INCREMENT,
                                          `id_tipo` int NOT NULL,
                                          `codigo` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
    `estado` varchar(25) COLLATE utf8mb4_unicode_ci NOT NULL,
    `hora_inicio` int NOT NULL,
    `cantidad_horas` int NOT NULL,
    `cantidad_personas` int NOT NULL,
    `tipo_actividad` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `modalidad` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `numero_plan_mensual` int DEFAULT NULL,
    `tipo_uso` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
    `usa_plan_mensual` tinyint(1) NOT NULL DEFAULT '0',
    `id_profesor` int DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `codigo` (`codigo`),
    KEY `fk_arriendo_profesor` (`id_profesor`),
    CONSTRAINT `fk_arriendo_profesor` FOREIGN KEY (`id_profesor`) REFERENCES `profesor` (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;