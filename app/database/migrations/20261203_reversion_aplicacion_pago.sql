-- PR#23: reversión auditable de pagos manuales. REQUIERE RESPALDO ANTES DE DDL.
-- Ejecutar en BD existentes ANTES de abrir la nueva pestaña Financiero.
USE visor_cfdi;

CREATE TABLE IF NOT EXISTS `reversion_aplicacion_pago` (
  `movimiento_pago_id` bigint unsigned NOT NULL,
  `obligacion_id` bigint unsigned NOT NULL,
  `motivo` varchar(600) NOT NULL,
  `usuario_id` bigint unsigned NOT NULL,
  `revertido_en` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`movimiento_pago_id`,`obligacion_id`),
  KEY `fk_rev_usuario` (`usuario_id`),
  CONSTRAINT `fk_rev_aplicacion` FOREIGN KEY (`movimiento_pago_id`,`obligacion_id`)
    REFERENCES `aplicacion_pago` (`movimiento_pago_id`,`obligacion_id`),
  CONSTRAINT `fk_rev_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`),
  CONSTRAINT `chk_rev_motivo` CHECK (char_length(trim(`motivo`)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Permite corregir PUE declarado cuando no hubo pago real.
CREATE TABLE IF NOT EXISTS `estado_pago_evento` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT,
  `contribuyente_id` bigint unsigned NOT NULL,
  `documento_id` bigint unsigned NOT NULL,
  `usuario_id` bigint unsigned NOT NULL,
  `estado` varchar(25) NOT NULL,
  `motivo` varchar(600) NOT NULL,
  `creado_en` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `idx_estado_pago_documento` (`contribuyente_id`,`documento_id`,`id`),
  KEY `fk_estado_pago_usuario` (`usuario_id`),
  CONSTRAINT `fk_estado_pago_doc` FOREIGN KEY (`contribuyente_id`,`documento_id`)
    REFERENCES `contribuyente_documento` (`contribuyente_id`,`documento_id`),
  CONSTRAINT `fk_estado_pago_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`),
  CONSTRAINT `chk_estado_pago_estado` CHECK (`estado` IN ('POR_PAGAR')),
  CONSTRAINT `chk_estado_pago_motivo` CHECK (char_length(trim(`motivo`)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
