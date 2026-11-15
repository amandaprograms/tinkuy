-- ============================================================
-- TINKUY - DATOS DE PRUEBA
-- Base de datos: H2
-- ============================================================

-- ============================================================
-- 1. CATALOGOS
-- ============================================================

INSERT INTO pais (id, codigo_pais, nombre)
VALUES (1, 'ES', 'España'),
       (2, 'PT', 'Portugal'),
       (3, 'FR', 'Francia');

INSERT INTO especie (id, nombre)
VALUES (1, 'Perro'),
       (2, 'Gato'),
       (3, 'Conejo');

INSERT INTO raza (id, especie_id, nombre)
VALUES (1, 1, 'Mestizo'),
       (2, 1, 'Pastor alemán'),
       (3, 1, 'Labrador retriever'),
       (4, 1, 'Podenco'),
       (5, 2, 'Mestizo'),
       (6, 2, 'Europeo común'),
       (7, 2, 'Siamés'),
       (8, 3, 'Enano');

INSERT INTO rol (id, nombre, descripcion, activo)
VALUES (1, 'ADMINISTRADOR', 'Acceso completo al sistema', TRUE),
       (2, 'GESTOR', 'Gestión de animales y solicitudes', TRUE),
       (3, 'VOLUNTARIO', 'Colaboración en tareas de la protectora', TRUE),
       (4, 'USUARIO', 'Usuario registrado', TRUE);


-- ============================================================
-- 2. PERSONAS
-- Incluye personas con y sin segundo apellido.
-- ============================================================

INSERT INTO persona
(id, nombre, apellido1, apellido2, email, telefono, prefijo_pais,
 fecha_registro, fecha_actualizacion, fecha_baja,
 fecha_consentimiento_rgpd)
VALUES (1, 'Laura', 'García', 'Pérez', 'laura@example.com', '600000001',
        '+34', TIMESTAMP '2026-01-10 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-10 10:00:00'),

       (2, 'Carlos', 'Martínez', NULL, 'carlos@example.com', '600000002',
        '+34', TIMESTAMP '2026-01-11 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-11 10:00:00'),

       (3, 'Ana', 'López', 'Sánchez', 'ana@example.com', '600000003',
        '+34', TIMESTAMP '2026-01-12 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-12 10:00:00'),

       (4, 'Pedro', 'Fernández', 'Díaz', 'pedro@example.com', '600000004',
        '+34', TIMESTAMP '2026-01-13 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-13 10:00:00'),

       (5, 'Marta', 'Rodríguez', NULL, 'marta@example.com', '600000005',
        '+34', TIMESTAMP '2026-01-14 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-14 10:00:00'),

       (6, 'Javier', 'Gómez', 'Ruiz', 'javier@example.com', '600000006',
        '+34', TIMESTAMP '2026-01-15 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-15 10:00:00'),

       (7, 'Lucía', 'Pérez', 'Alonso', 'lucia@example.com', '600000007',
        '+34', TIMESTAMP '2026-01-16 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-16 10:00:00'),

       (8, 'David', 'Santos', NULL, 'david@example.com', '600000008',
        '+34', TIMESTAMP '2026-01-17 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-17 10:00:00'),

       (9, 'Elena', 'Díaz', 'Vázquez', 'elena@example.com', '600000009',
        '+34', TIMESTAMP '2026-01-18 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-18 10:00:00'),

       (10, 'Miguel', 'Torres', 'López', 'miguel@example.com', '600000010',
        '+34', TIMESTAMP '2026-01-19 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-19 10:00:00'),

       (11, 'Sara', 'Romero', NULL, 'sara@example.com', '600000011',
        '+34', TIMESTAMP '2026-01-20 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-20 10:00:00'),

       (12, 'Pablo', 'Suárez', 'Méndez', 'pablo@example.com', '600000012',
        '+34', TIMESTAMP '2026-01-21 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-21 10:00:00'),

       (13, 'Inés', 'Castro', 'Gil', 'ines@example.com', '600000013',
        '+34', TIMESTAMP '2026-01-22 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-22 10:00:00'),

       (14, 'Rui', 'Silva', NULL, 'rui@example.com', '600000014',
        '+351', TIMESTAMP '2026-01-23 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-23 10:00:00'),

       (15, 'Claire', 'Martin', NULL, 'claire@example.com', '600000015',
        '+33', TIMESTAMP '2026-01-24 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-24 10:00:00');


-- ============================================================
-- 3. FICHAS DE PERSONA
-- ============================================================

INSERT INTO ficha_persona
(persona_id, fecha_nacimiento, fecha_supresion_legal, pais_id,
 tipo_documento_identidad, numero_documento_identidad,
 codigo_postal, ciudad, provincia_estado, detalles_direccion,
 direccion_basica)
VALUES (1, DATE '1988-04-12', NULL, 1, 'DNI', '11111111A',
        '15001', 'A Coruña', 'A Coruña', 'Piso 2',
        'Calle Real 10'),

       (2, DATE '1990-06-20', NULL, 1, 'DNI', '22222222B',
        '15002', 'A Coruña', 'A Coruña', NULL,
        'Avenida Finisterre 20'),

       (3, DATE '1995-09-15', NULL, 1, 'DNI', '33333333C',
        '15701', 'Santiago de Compostela', 'A Coruña', NULL,
        'Rúa do Vilar 15'),

       (4, DATE '1982-02-01', NULL, 1, 'DNI', '44444444D',
        '15003', 'A Coruña', 'A Coruña', 'Casa con jardín',
        'Calle Norte 30'),

       (5, DATE '1992-11-10', NULL, 1, 'DNI', '55555555E',
        '15100', 'Carballo', 'A Coruña', NULL,
        'Calle Sur 5'),

       (6, DATE '1978-07-25', NULL, 1, 'DNI', '66666666F',
        '15004', 'A Coruña', 'A Coruña', NULL,
        'Calle Centro 8'),

       (7, DATE '1985-03-17', NULL, 1, 'DNI', '77777777G',
        '15005', 'A Coruña', 'A Coruña', NULL,
        'Calle Este 12'),

       (8, DATE '1998-12-03', NULL, 1, 'DNI', '88888888H',
        '15006', 'A Coruña', 'A Coruña', NULL,
        'Calle Oeste 14'),

       (9, DATE '1987-08-19', NULL, 1, 'DNI', '99999999J',
        '15702', 'Santiago de Compostela', 'A Coruña', NULL,
        'Calle Nova 4'),

       (10, DATE '1975-05-05', NULL, 1, 'DNI', '10101010K',
        '15007', 'A Coruña', 'A Coruña', NULL,
        'Plaza Mayor 2'),

       (11, DATE '1993-10-30', NULL, 1, 'DNI', '12121212L',
        '15160', 'Sada', 'A Coruña', NULL,
        'Calle del Mar 7'),

       (12, DATE '1980-01-14', NULL, 1, 'DNI', '13131313M',
        '15008', 'A Coruña', 'A Coruña', NULL,
        'Calle del Parque 9'),

       (13, DATE '2000-06-22', NULL, 1, 'DNI', '14141414N',
        '15009', 'A Coruña', 'A Coruña', NULL,
        'Calle Jardines 3'),

       (14, DATE '1989-04-09', NULL, 2, 'PASAPORTE', 'PT123456',
        '4000-001', 'Oporto', 'Oporto', NULL,
        'Rua Central 10'),

       (15, DATE '1991-02-18', NULL, 3, 'PASAPORTE', 'FR123456',
        '75001', 'París', 'París', NULL,
        'Rue Exemple 20');


-- ============================================================
-- 4. USUARIOS Y ROLES
-- ============================================================

INSERT INTO usuario
(id, persona_id, nombre_usuario, password_hash, activo,
 fecha_creacion, fecha_actualizacion, fecha_baja,
 fecha_ultimo_acceso)
VALUES (1, 1, 'admin', '$2a$10$hashadmin', TRUE,
        TIMESTAMP '2026-01-10 10:00:00', NULL, NULL,
        TIMESTAMP '2026-11-10 09:00:00'),

       (2, 2, 'gestor', '$2a$10$hashgestor', TRUE,
        TIMESTAMP '2026-01-11 10:00:00', NULL, NULL,
        TIMESTAMP '2026-11-09 10:00:00'),

       (3, 3, 'voluntaria', '$2a$10$hashvoluntaria', TRUE,
        TIMESTAMP '2026-01-12 10:00:00', NULL, NULL,
        NULL),

       (4, 4, 'usuario', '$2a$10$hashusuario', TRUE,
        TIMESTAMP '2026-01-13 10:00:00', NULL, NULL,
        NULL);

INSERT INTO usuario_rol (usuario_id, rol_id)
VALUES (1, 1),
       (1, 2),
       (2, 2),
       (3, 3),
       (4, 4);


-- ============================================================
-- 5. ANIMALES
-- Incluye animales de distintas especies, razas y tamaños.
-- ============================================================

INSERT INTO animal
(id, nombre, sexo, tamano, fecha_nacimiento,
 es_fecha_nacimiento_estimada, esterilizado, ppp, raza_id)
VALUES (1, 'Luna', 'HEMBRA', 'MEDIANO', DATE '2021-03-10', FALSE, TRUE, FALSE, 1),
       (2, 'Thor', 'MACHO', 'GRANDE', DATE '2019-06-15', FALSE, FALSE, TRUE, 2),
       (3, 'Nala', 'HEMBRA', 'PEQUENO', DATE '2023-01-01', TRUE, TRUE, FALSE, 5),
       (4, 'Rocky', 'MACHO', 'GRANDE', DATE '2018-05-20', FALSE, TRUE, FALSE, 3),
       (5, 'Milo', 'MACHO', 'PEQUENO', DATE '2024-02-01', TRUE, FALSE, FALSE, 6),
       (6, 'Kira', 'HEMBRA', 'MEDIANO', DATE '2020-09-12', FALSE, TRUE, FALSE, 4),
       (7, 'Simba', 'MACHO', 'PEQUENO', DATE '2022-07-01', FALSE, TRUE, FALSE, 7),
       (8, 'Coco', 'HEMBRA', 'PEQUENO', DATE '2023-11-01', TRUE, FALSE, FALSE, 8),
       (9, 'Toby', 'MACHO', 'MEDIANO', DATE '2017-04-15', FALSE, TRUE, FALSE, 1),
       (10, 'Mora', 'HEMBRA', 'GRANDE', DATE '2016-01-01', TRUE, TRUE, FALSE, 2),
       (11, 'Pipo', 'MACHO', 'PEQUENO', DATE '2025-01-01', TRUE, FALSE, FALSE, 5),
       (12, 'Duna', 'HEMBRA', 'MEDIANO', DATE '2020-10-10', FALSE, TRUE, FALSE, 4),
       (13, 'Bimba', 'HEMBRA', 'PEQUENO', DATE '2022-02-20', FALSE, TRUE, FALSE, 6),
       (14, 'Max', 'MACHO', 'MUY_GRANDE', DATE '2015-06-01', TRUE, FALSE, TRUE, 2),
       (15, 'Noa', 'DESCONOCIDO', 'PEQUENO', DATE '2024-01-01', TRUE, FALSE, FALSE, 5),
       (16, 'Sombra', 'MACHO', 'MEDIANO', DATE '2019-09-09', FALSE, TRUE, FALSE, 1),
       (17, 'Desconocido', 'DESCONOCIDO', 'MEDIANO', NULL, NULL, FALSE, FALSE, 1),
       (18, 'Perdido', 'MACHO', 'GRANDE', DATE '2020-01-01', TRUE, FALSE, FALSE, 3),
       (19, 'Encontrado', 'HEMBRA', 'PEQUENO', DATE '2022-01-01', TRUE, FALSE, FALSE, 5),
       (20, NULL, 'HEMBRA', 'PEQUENO', DATE '2025-05-01', FALSE, FALSE, FALSE, 6);


-- ============================================================
-- 6. FICHAS DE ANIMAL
-- ============================================================

INSERT INTO ficha_animal
(animal_id, fecha_alta, numero_microchip, urgente,
 motivo_urgencia, detalle_urgencia, historia,
 fecha_fallecimiento, es_fecha_fallecimiento_estimada,
 desparasitado_interno, desparasitado_externo, vacunas_al_dia,
 compatibilidad_perros, compatibilidad_gatos, compatibilidad_ninos,
 disponible_adopcion, disponible_acogida)
VALUES (1, TIMESTAMP '2026-01-01 10:00:00', '900000000000001', FALSE,
        NULL, NULL, 'Perra sociable y tranquila.', NULL, NULL,
        TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (2, TIMESTAMP '2026-01-02 10:00:00', '900000000000002', TRUE,
        'COMPORTAMIENTO', 'Necesita experiencia con perros grandes.',
        'Requiere seguimiento especializado.', NULL, NULL,
        TRUE, FALSE, TRUE, FALSE, FALSE, FALSE, TRUE, FALSE),

       (3, TIMESTAMP '2026-01-03 10:00:00', NULL, FALSE,
        NULL, NULL, 'Gata encontrada en la calle.', NULL, NULL,
        TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (4, TIMESTAMP '2026-01-04 10:00:00', '900000000000004', TRUE,
        'SALUD', 'Necesita seguimiento veterinario.',
        'En recuperación.', NULL, NULL,
        FALSE, FALSE, FALSE, TRUE, FALSE, TRUE, FALSE, TRUE),

       (5, TIMESTAMP '2026-01-05 10:00:00', NULL, FALSE,
        NULL, NULL, 'Gato joven.', NULL, NULL,
        TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (6, TIMESTAMP '2026-01-06 10:00:00', '900000000000006', FALSE,
        NULL, NULL, 'Podenca activa.', NULL, NULL,
        TRUE, TRUE, TRUE, TRUE, FALSE, TRUE, TRUE, TRUE),

       (7, TIMESTAMP '2026-01-07 10:00:00', NULL, FALSE,
        NULL, NULL, 'Gato independiente.', NULL, NULL,
        TRUE, TRUE, TRUE, FALSE, TRUE, FALSE, TRUE, FALSE),

       (8, TIMESTAMP '2026-01-08 10:00:00', NULL, FALSE,
        NULL, NULL, 'Coneja tranquila.', NULL, NULL,
        TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (9, TIMESTAMP '2026-01-09 10:00:00', '900000000000009', TRUE,
        'SENIOR', 'Perro senior que necesita hogar.',
        'Muy cariñoso.', NULL, NULL,
        TRUE, TRUE, FALSE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (10, TIMESTAMP '2026-01-10 10:00:00', '900000000000010', FALSE,
        NULL, NULL, 'Perra mayor.', NULL, NULL,
        TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (11, TIMESTAMP '2026-01-11 10:00:00', NULL, TRUE,
        'VULNERABILIDAD', 'Cachorro encontrado solo.',
        'Necesita familia de acogida.', NULL, NULL,
        FALSE, FALSE, FALSE, TRUE, TRUE, TRUE, FALSE, TRUE),

       (12, TIMESTAMP '2026-01-12 10:00:00', '900000000000012', FALSE,
        NULL, NULL, 'Animal sociable.', NULL, NULL,
        TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (13, TIMESTAMP '2026-01-13 10:00:00', NULL, FALSE,
        NULL, NULL, 'Gata adulta.', NULL, NULL,
        TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (14, TIMESTAMP '2026-01-14 10:00:00', '900000000000014', TRUE,
        'SENIOR', 'Perro de edad avanzada.',
        'Necesita espacio.', NULL, NULL,
        TRUE, TRUE, FALSE, TRUE, FALSE, TRUE, TRUE, TRUE),

       (15, TIMESTAMP '2026-01-15 10:00:00', NULL, FALSE,
        NULL, NULL, 'Gato sin sexo identificado inicialmente.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (16, TIMESTAMP '2026-01-16 10:00:00', '900000000000016', FALSE,
        NULL, NULL, 'Perro tranquilo.', NULL, NULL,
        TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (17, TIMESTAMP '2026-01-17 10:00:00', NULL, FALSE,
        NULL, NULL, 'Animal asociado a un aviso de pérdida.',
        NULL, NULL, FALSE, FALSE, FALSE, NULL, NULL, NULL, FALSE, FALSE),

       (18, TIMESTAMP '2026-01-18 10:00:00', NULL, FALSE,
        NULL, NULL, 'Animal comunicado como perdido.',
        NULL, NULL, FALSE, FALSE, FALSE, NULL, NULL, NULL, FALSE, FALSE),

       (19, TIMESTAMP '2026-01-19 10:00:00', NULL, FALSE,
        NULL, NULL, 'Animal encontrado en la vía pública.',
        NULL, NULL, FALSE, FALSE, FALSE, NULL, NULL, NULL, FALSE, FALSE),

       (20, TIMESTAMP '2026-01-20 10:00:00', NULL, FALSE,
        NULL, NULL, 'Animal fallecido. Registro histórico.',
        DATE '2026-10-01', TRUE, TRUE, TRUE, TRUE,
        NULL, NULL, NULL, FALSE, FALSE);


-- ============================================================
-- 7. IMAGENES
-- Hay animales con varias imágenes y otros sin ellas.
-- ============================================================

INSERT INTO imagen_animal
    (id, animal_id, url_archivo, texto_alternativo, orden)
VALUES (1, 1, 'https://example.com/animales/luna-1.jpg', 'Luna de frente', 1),
       (2, 1, 'https://example.com/animales/luna-2.jpg', 'Luna jugando', 2),
       (3, 2, 'https://example.com/animales/thor-1.jpg', 'Thor sentado', 1),
       (4, 3, 'https://example.com/animales/nala-1.jpg', 'Nala descansando', 1),
       (5, 4, 'https://example.com/animales/rocky-1.jpg', 'Rocky en el exterior', 1),
       (6, 5, 'https://example.com/animales/milo-1.jpg', 'Milo mirando a cámara', 1),
       (7, 6, 'https://example.com/animales/kira-1.jpg', 'Kira paseando', 1),
       (8, 9, 'https://example.com/animales/toby-1.jpg', 'Toby tumbado', 1),
       (9, 9, 'https://example.com/animales/toby-2.jpg', 'Toby jugando', 2),
       (10, 14, 'https://example.com/animales/max-1.jpg', 'Max de perfil', 1);


-- ============================================================
-- 8. SOLICITUDES
-- Distintos tipos, estados y prioridades.
-- ============================================================

INSERT INTO solicitud
(id, persona_id, tipo_solicitud, prioridad_solicitud,
 estado_solicitud, fecha_solicitud, fecha_actualizacion,
 fecha_resolucion, motivo_rechazo, fecha_cancelacion,
 motivo_cancelacion, comentarios_solicitud, comentarios_internos)
VALUES (1, 1, 'ADOPCION', 'NORMAL', 'APROBADA',
        TIMESTAMP '2026-02-01 10:00:00', TIMESTAMP '2026-02-10 10:00:00',
        TIMESTAMP '2026-02-10 10:00:00', NULL, NULL, NULL,
        'Solicitud de adopción.', 'Solicitud aprobada.'),

       (2, 2, 'ADOPCION', 'ALTA', 'EN_TRAMITE',
        TIMESTAMP '2026-02-02 10:00:00', NULL, NULL, NULL, NULL, NULL,
        'Interesado en un perro.', NULL),

       (3, 3, 'ADOPCION', 'NORMAL', 'ESPERANDO_CUESTIONARIO',
        TIMESTAMP '2026-02-03 10:00:00', NULL, NULL, NULL, NULL, NULL,
        'Pendiente de completar cuestionario.', NULL),

       (4, 4, 'ACOGIDA', 'URGENTE', 'APROBADA',
        TIMESTAMP '2026-02-04 10:00:00', TIMESTAMP '2026-02-08 10:00:00',
        TIMESTAMP '2026-02-08 10:00:00', NULL, NULL, NULL,
        'Disponible para acogida.', 'Acogida aprobada.'),

       (5, 5, 'ACOGIDA', 'NORMAL', 'EN_TRAMITE',
        TIMESTAMP '2026-02-05 10:00:00', NULL, NULL, NULL, NULL, NULL,
        'Interesada en acogida temporal.', NULL),

       (6, 6, 'ACOGIDA', 'BAJA', 'RECHAZADA',
        TIMESTAMP '2026-02-06 10:00:00', TIMESTAMP '2026-02-12 10:00:00',
        TIMESTAMP '2026-02-12 10:00:00', 'No cumple las condiciones.',
        NULL, NULL, 'Solicitud de acogida.', NULL),

       (7, 7, 'ANUNCIO', 'NORMAL', 'EN_TRAMITE',
        TIMESTAMP '2026-02-07 10:00:00', NULL, NULL, NULL, NULL, NULL,
        'Comunicación de animal perdido.', NULL),

       (8, 8, 'ANUNCIO', 'ALTA', 'APROBADA',
        TIMESTAMP '2026-02-08 10:00:00', TIMESTAMP '2026-02-09 10:00:00',
        TIMESTAMP '2026-02-09 10:00:00', NULL, NULL, NULL,
        'Comunicación de animal encontrado.', NULL),

       (9, 9, 'ADOPCION', 'NORMAL', 'RECHAZADA',
        TIMESTAMP '2026-02-09 10:00:00', TIMESTAMP '2026-02-15 10:00:00',
        TIMESTAMP '2026-02-15 10:00:00', 'No supera la valoración.',
        NULL, NULL, 'Solicitud de adopción.', NULL),

       (10, 10, 'ADOPCION', 'BAJA', 'CANCELADA',
        TIMESTAMP '2026-02-10 10:00:00', TIMESTAMP '2026-02-11 10:00:00',
        NULL, NULL, TIMESTAMP '2026-02-11 10:00:00',
        'La persona retira la solicitud.', 'Solicitud retirada.', NULL),

       (11, 11, 'ACOGIDA', 'URGENTE', 'PENDIENTE',
        TIMESTAMP '2026-02-11 10:00:00', NULL, NULL, NULL, NULL, NULL,
        'Interés en acogida urgente.', NULL),

       (12, 12, 'ANUNCIO', 'NORMAL', 'RECHAZADA',
        TIMESTAMP '2026-02-12 10:00:00', TIMESTAMP '2026-02-13 10:00:00',
        TIMESTAMP '2026-02-13 10:00:00', 'Información insuficiente.',
        NULL, NULL, 'Aviso incompleto.', NULL),

       (13, 13, 'ADOPCION', 'NORMAL', 'PENDIENTE',
        TIMESTAMP '2026-02-13 10:00:00', NULL, NULL, NULL, NULL, NULL,
        'Solicitud reciente.', NULL),

       (14, 14, 'ACOGIDA', 'ALTA', 'APROBADA',
        TIMESTAMP '2026-02-14 10:00:00', TIMESTAMP '2026-02-20 10:00:00',
        TIMESTAMP '2026-02-20 10:00:00', NULL, NULL, NULL,
        'Acogida temporal.', 'Solicitud aprobada.'),

       (15, 15, 'ADOPCION', 'NORMAL', 'ESPERANDO_REVISION',
        TIMESTAMP '2026-02-15 10:00:00', NULL, NULL, NULL, NULL, NULL,
        'Cuestionario enviado.', NULL);


-- ============================================================
-- 9. CUESTIONARIOS INICIALES
-- ============================================================

INSERT INTO cuestionario_inicial
(solicitud_id, tipo_vivienda, numero_perros, numero_gatos,
 numero_ninos_menores_6_anios, numero_ninos_mayores_6_anios,
 numero_otros, dispone_licencia_ppp, duracion_maxima_meses)
VALUES (1, 'PISO', 0, 1, 0, 0, 0, FALSE, NULL),
       (2, 'CASA_JARDIN', 1, 0, 0, 1, 0, TRUE, NULL),
       (4, 'CASA', 0, 0, 0, 0, 1, FALSE, 6),
       (5, 'PISO', 0, 0, 0, 0, 0, FALSE, 12),
       (6, 'OTRO', 2, 1, 1, 0, 0, FALSE, 3),
       (9, 'CASA', 0, 2, 0, 0, 0, FALSE, NULL),
       (11, 'CASA_JARDIN', 0, 0, 0, 0, 0, FALSE, 6),
       (13, 'PISO', 0, 1, 0, 0, 0, FALSE, NULL),
       (14, 'CASA', 1, 0, 0, 0, 0, TRUE, 6),
       (15, 'PISO', 0, 0, 0, 0, 0, FALSE, NULL);


-- ============================================================
-- 10. DOCUMENTOS DE CUESTIONARIOS
-- ============================================================

INSERT INTO cuestionario_documento
(solicitud_id, tipo_documento, fecha_registro, hash_integridad, url_archivo)
VALUES (1, 'GENERAL', TIMESTAMP '2026-02-01 11:00:00',
        'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa',
        'https://example.com/cuestionarios/1.pdf'),

       (4, 'GENERAL', TIMESTAMP '2026-02-04 11:00:00',
        'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb',
        'https://example.com/cuestionarios/4.pdf'),

       (5, 'REDUCIDO', TIMESTAMP '2026-02-05 11:00:00',
        'cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc',
        'https://example.com/cuestionarios/5.pdf'),

       (14, 'GENERAL', TIMESTAMP '2026-02-14 11:00:00',
        'dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd',
        'https://example.com/cuestionarios/14.pdf'),

       (15, 'GENERAL', TIMESTAMP '2026-02-15 11:00:00',
        'eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee',
        'https://example.com/cuestionarios/15.pdf');


-- ============================================================
-- 11. CANDIDATURAS DE ADOPCION
-- Incluye varias candidaturas para un mismo animal.
-- ============================================================

INSERT INTO candidatura_animal
(id, solicitud_id, animal_id, fecha_inicio, fecha_fin,
 estado_candidatura, motivo_fin)
VALUES (1, 1, 1, TIMESTAMP '2026-02-01 10:00:00',
        TIMESTAMP '2026-02-10 10:00:00', 'FORMALIZADO', NULL),

       (2, 2, 2, TIMESTAMP '2026-02-02 10:00:00',
        NULL, 'PROPUESTO', NULL),

       (3, 3, 3, TIMESTAMP '2026-02-03 10:00:00',
        NULL, 'PROPUESTO', NULL),

       (4, 9, 1, TIMESTAMP '2026-02-09 10:00:00',
        TIMESTAMP '2026-02-15 10:00:00', 'DESCARTADO',
        'Solicitud rechazada'),

       (5, 10, 5, TIMESTAMP '2026-02-10 10:00:00',
        TIMESTAMP '2026-02-11 10:00:00', 'CANCELADO',
        'Solicitud cancelada'),

       (6, 13, 1, TIMESTAMP '2026-02-13 10:00:00',
        NULL, 'PROPUESTO', NULL),

       (7, 15, 9, TIMESTAMP '2026-02-15 10:00:00',
        NULL, 'PROPUESTO', NULL),

       (8, 2, 1, TIMESTAMP '2026-02-16 10:00:00',
        NULL, 'PROPUESTO', NULL),

       (9, 1, 3, TIMESTAMP '2026-02-01 12:00:00',
        TIMESTAMP '2026-02-10 10:00:00', 'FINALIZADO',
        'Se formalizó otra adopción');


-- ============================================================
-- 12. PROPUESTAS DE ACOGIDA
-- ============================================================

INSERT INTO propuesta_acogida
(id, solicitud_id, animal_id, fecha_propuesta,
 fecha_limite_respuesta, fecha_respuesta, fecha_retirada,
 estado_propuesta, motivo_rechazo, motivo_retirada, observaciones)
VALUES (1, 4, 4, TIMESTAMP '2026-02-05 10:00:00',
        TIMESTAMP '2026-02-07 10:00:00', TIMESTAMP '2026-02-06 10:00:00',
        NULL, 'ACEPTADA', NULL, NULL, 'Acogida aceptada.'),

       (2, 5, 11, TIMESTAMP '2026-02-06 10:00:00',
        TIMESTAMP '2026-02-10 10:00:00', NULL, NULL,
        'PENDIENTE', NULL, NULL, 'Pendiente de respuesta.'),

       (3, 6, 9, TIMESTAMP '2026-02-07 10:00:00',
        TIMESTAMP '2026-02-09 10:00:00', TIMESTAMP '2026-02-08 10:00:00',
        NULL, 'RECHAZADA', 'No puede asumir los cuidados.', NULL, NULL),

       (4, 11, 11, TIMESTAMP '2026-02-12 10:00:00',
        TIMESTAMP '2026-02-13 10:00:00', NULL, NULL,
        'CADUCADA', NULL, NULL, 'No hubo respuesta dentro del plazo.'),

       (5, 14, 14, TIMESTAMP '2026-02-15 10:00:00',
        TIMESTAMP '2026-02-18 10:00:00', TIMESTAMP '2026-02-16 10:00:00',
        NULL, 'ACEPTADA', NULL, NULL, 'Acogida aceptada.'),

       (6, 4, 12, TIMESTAMP '2026-02-06 12:00:00',
        TIMESTAMP '2026-02-09 10:00:00', NULL,
        TIMESTAMP '2026-02-08 10:00:00',
        'RETIRADA', NULL, 'Se retira por cambio de disponibilidad.', NULL);


-- ============================================================
-- 13. ESTANCIAS
-- Incluye estancias vigentes e historicas.
-- ============================================================

INSERT INTO estancia_animal
(id, animal_id, persona_id, solicitud_id, tipo_estancia,
 fecha_inicio, fecha_fin, motivo_fin, observaciones)
VALUES (1, 1, 1, 1, 'ADOPTANTE',
        TIMESTAMP '2026-02-10 10:00:00', NULL, NULL,
        'Adopción formalizada.'),

       (2, 4, 4, 4, 'ACOGIDA',
        TIMESTAMP '2026-02-08 10:00:00', NULL, NULL,
        'Acogida vigente.'),

       (3, 5, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-05 10:00:00', NULL, NULL,
        'Permanece en la protectora.'),

       (4, 9, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-09 10:00:00', NULL, NULL,
        'Estancia vigente en protectora.'),

       (5, 11, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-11 10:00:00', NULL, NULL,
        'Cachorro en protectora.'),

       (6, 12, 5, 5, 'ACOGIDA',
        TIMESTAMP '2026-02-06 10:00:00',
        TIMESTAMP '2026-02-20 10:00:00', 'DEVOLUCION_ANTICIPADA',
        'Acogida finalizada anticipadamente.'),

       (7, 3, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-03 10:00:00',
        TIMESTAMP '2026-02-01 10:00:00', 'ADOPCION',
        'Finaliza al pasar a adopción.'),

       (8, 14, 14, 14, 'ACOGIDA',
        TIMESTAMP '2026-02-20 10:00:00', NULL, NULL,
        'Acogida vigente.'),

       (9, 16, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-16 10:00:00', NULL, NULL,
        'Estancia en protectora.');


-- ============================================================
-- 14. CUSTODIAS
-- ============================================================

INSERT INTO custodia_animal
    (id, animal_id, persona_id, solicitud_id, fecha_inicio, fecha_fin)
VALUES (1, 1, 1, 1, TIMESTAMP '2026-02-10 10:00:00', NULL),

       (2, 3, 3, 3, TIMESTAMP '2026-02-01 10:00:00',
        TIMESTAMP '2026-02-05 10:00:00'),

       (3, 5, 10, 10, TIMESTAMP '2026-02-10 10:00:00',
        TIMESTAMP '2026-02-11 10:00:00');


-- ============================================================
-- 15. DOCUMENTOS VINCULANTES
-- ============================================================

INSERT INTO documento_vinculante
(id, fecha_firma, fecha_registro, fecha_anulacion,
 fecha_resolucion, hash_integridad, url_archivo,
 motivo_anulacion, motivo_resolucion, observaciones)
VALUES (1, DATE '2026-02-10', TIMESTAMP '2026-02-10 10:00:00',
        NULL, NULL,
        '1111111111111111111111111111111111111111111111111111111111111111',
        'https://example.com/documentos/adopcion-1.pdf',
        NULL, NULL, 'Documento de adopción.'),

       (2, DATE '2026-02-08', TIMESTAMP '2026-02-08 10:00:00',
        NULL, NULL,
        '2222222222222222222222222222222222222222222222222222222222222222',
        'https://example.com/documentos/acogida-1.pdf',
        NULL, NULL, 'Contrato de acogida.'),

       (3, DATE '2026-02-20', TIMESTAMP '2026-02-20 10:00:00',
        NULL, NULL,
        '3333333333333333333333333333333333333333333333333333333333333333',
        'https://example.com/documentos/acogida-2.pdf',
        NULL, NULL, 'Contrato de acogida.'),

       (4, DATE '2026-02-11', TIMESTAMP '2026-02-11 10:00:00',
        TIMESTAMP '2026-02-12 10:00:00', NULL,
        '4444444444444444444444444444444444444444444444444444444444444444',
        'https://example.com/documentos/anulado.pdf',
        'Error en los datos del documento.', NULL,
        'Documento anulado para probar el caso.');


-- ============================================================
-- 16. DOCUMENTOS DE ADOPCION
-- ============================================================

INSERT INTO documento_adopcion
(id, custodia_animal_id, fecha_limite_esterilizacion,
 fecha_esterilizacion_acreditada)
VALUES (1, 1, DATE '2026-08-10', NULL);


-- ============================================================
-- 17. DOCUMENTOS DE ACOGIDA
-- ============================================================

INSERT INTO documento_acogida
(id, estancia_animal_id, fecha_fin_prevista,
 tipo_documento_acogida, documento_anterior_id)
VALUES (2, 2, DATE '2026-05-08', 'CONTRATO_ACOGIDA', NULL),

       (3, 8, DATE '2026-05-20', 'CONTRATO_ACOGIDA', NULL);


-- ============================================================
-- 18. ANUNCIOS
-- Anuncio de animal perdido, encontrado y anuncio rechazado.
-- ============================================================

INSERT INTO anuncio
(id, solicitud_id, animal_id, tipo_anuncio, estado_anuncio,
 es_perdida_interna, encontrado_notificado,
 fecha_publicacion, fecha_vencimiento, fecha_ultima_renovacion,
 fecha_resolucion, fecha_notificacion_encontrado,
 localidad, provincia, zona, nombre_publicado,
 sexo_publicado, tamano_publicado, edad_meses_publicada,
 url_imagen, descripcion_publicada)
VALUES (1, 7, 18, 'PERDIDO', 'PUBLICADO',
        FALSE, FALSE,
        TIMESTAMP '2026-02-08 10:00:00', DATE '2026-05-08',
        TIMESTAMP '2026-03-08 10:00:00',
        NULL, NULL,
        'A Coruña', 'A Coruña', 'Centro', 'Perdido',
        'MACHO', 'GRANDE', 72,
        'https://example.com/anuncios/perdido.jpg',
        'Perro perdido en la zona centro.'),

       (2, 8, 19, 'ENCONTRADO', 'RESUELTO',
        FALSE, TRUE,
        TIMESTAMP '2026-02-09 10:00:00', DATE '2026-05-09',
        NULL,
        TIMESTAMP '2026-02-12 10:00:00',
        TIMESTAMP '2026-02-12 10:00:00',
        'Santiago de Compostela', 'A Coruña', 'Ensanche',
        'Encontrado',
        'HEMBRA', 'PEQUENO', 48,
        'https://example.com/anuncios/encontrado.jpg',
        'Animal encontrado y reunido con su familia.'),

       (3, 12, 17, 'ENCONTRADO', 'RECHAZADO',
        FALSE, FALSE,
        NULL, NULL, NULL, NULL, NULL,
        'A Coruña', 'A Coruña', 'Monte Alto',
        'Desconocido',
        'DESCONOCIDO', 'MEDIANO', NULL,
        'https://example.com/anuncios/aviso.jpg',
        'Aviso rechazado por falta de información.');


-- ============================================================
-- 19. CONFIGURACION DEL SISTEMA
-- ============================================================

INSERT INTO configuracion_sistema (id, clave, valor)
VALUES (1, 'nombre_aplicacion', 'Tinkuy'),
       (2, 'maximo_imagenes_animal', '10'),
       (3, 'dias_vigencia_anuncio', '90');


-- ============================================================
-- 20. REINICIO DE SECUENCIAS IDENTITY
-- ============================================================

ALTER TABLE pais
    ALTER COLUMN id RESTART WITH 4;
ALTER TABLE especie
    ALTER COLUMN id RESTART WITH 4;
ALTER TABLE raza
    ALTER COLUMN id RESTART WITH 9;
ALTER TABLE rol
    ALTER COLUMN id RESTART WITH 5;
ALTER TABLE persona
    ALTER COLUMN id RESTART WITH 16;
ALTER TABLE usuario
    ALTER COLUMN id RESTART WITH 5;
ALTER TABLE animal
    ALTER COLUMN id RESTART WITH 21;
ALTER TABLE imagen_animal
    ALTER COLUMN id RESTART WITH 11;
ALTER TABLE solicitud
    ALTER COLUMN id RESTART WITH 16;
ALTER TABLE candidatura_animal
    ALTER COLUMN id RESTART WITH 10;
ALTER TABLE propuesta_acogida
    ALTER COLUMN id RESTART WITH 7;
ALTER TABLE estancia_animal
    ALTER COLUMN id RESTART WITH 10;
ALTER TABLE custodia_animal
    ALTER COLUMN id RESTART WITH 4;
ALTER TABLE documento_vinculante
    ALTER COLUMN id RESTART WITH 5;
ALTER TABLE anuncio
    ALTER COLUMN id RESTART WITH 4;
ALTER TABLE configuracion_sistema
    ALTER COLUMN id RESTART WITH 4;
