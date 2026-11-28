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


-- ============================================================
-- ESPECIES
-- ============================================================

INSERT INTO especie (id, nombre)
VALUES (1, 'Perro'),
       (2, 'Gato'),
       (3, 'Conejo'),
       (4, 'Cobaya'),
       (5, 'Hurón'),
       (6, 'Otro');


-- ============================================================
-- RAZAS DE PERRO
-- ============================================================

INSERT INTO raza (id, especie_id, nombre)
VALUES (1, 1, 'Mestizo'),
       (2, 1, 'Pastor alemán'),
       (3, 1, 'Labrador retriever'),
       (4, 1, 'Beagle'),
       (5, 1, 'Golden retriever'),
       (6, 1, 'Yorkshire terrier'),
       (7, 1, 'Chihuahua'),
       (8, 1, 'Caniche'),
       (9, 1, 'Bulldog francés'),
       (10, 1, 'American Staffordshire terrier'),
       (11, 1, 'Border collie'),
       (12, 1, 'Podenco'),
       (13, 1, 'Galgo'),
       (14, 1, 'Bichón maltés'),
       (15, 1, 'Bóxer'),
       (16, 1, 'Bulldog inglés'),
       (17, 1, 'Husky siberiano'),
       (18, 1, 'Alaskan Malamute'),
       (19, 1, 'Samoyedo'),
       (20, 1, 'Mastín'),
       (21, 1, 'Pitbull'),
       (22, 1, 'Sin determinar');


-- ============================================================
-- RAZAS DE GATO
-- ============================================================

INSERT INTO raza (id, especie_id, nombre)
VALUES (23, 2, 'Mestizo'),
       (24, 2, 'Europeo común'),
       (25, 2, 'Siamés'),
       (26, 2, 'Persa'),
       (27, 2, 'Maine Coon'),
       (28, 2, 'Bengalí'),
       (29, 2, 'Ragdoll'),
       (30, 2, 'British Shorthair'),
       (31, 2, 'Sphynx'),
       (32, 2, 'Sin determinar');


-- ============================================================
-- RAZAS DE CONEJO
-- ============================================================

INSERT INTO raza (id, especie_id, nombre)
VALUES (33, 3, 'Enano'),
       (34, 3, 'Belier'),
       (35, 3, 'Rex'),
       (36, 3, 'Angora'),
       (37, 3, 'Cabeza de león'),
       (38, 3, 'Gigante de Flandes'),
       (39, 3, 'Mestizo'),
       (40, 3, 'Sin determinar');


-- ============================================================
-- RAZAS DE COBAYA
-- ============================================================

INSERT INTO raza (id, especie_id, nombre)
VALUES (41, 4, 'Americana'),
       (42, 4, 'Abisinia'),
       (43, 4, 'Peruana'),
       (44, 4, 'Sheltie'),
       (45, 4, 'Texel'),
       (46, 4, 'Mestizo'),
       (47, 4, 'Sin determinar');


-- ============================================================
-- RAZAS DE HURÓN
-- ============================================================

INSERT INTO raza (id, especie_id, nombre)
VALUES (48, 5, 'Sin determinar');


-- ============================================================
-- RAZAS DE OTROS ANIMALES
-- ============================================================

INSERT INTO raza (id, especie_id, nombre)
VALUES (49, 6, 'Sin determinar');


-- ============================================================
-- ROLES
-- ============================================================

INSERT INTO rol (id, nombre, descripcion, activo)
VALUES (1, 'ADMINISTRADOR', 'Acceso completo al sistema', TRUE),
       (2, 'GESTOR', 'Gestión de animales y solicitudes', TRUE),
       (3, 'VOLUNTARIO', 'Colaboración en tareas de la protectora', TRUE),
       (4, 'USUARIO', 'Usuario registrado', TRUE);


-- ============================================================
-- 2. PERSONAS
-- ============================================================

INSERT INTO persona
(id, nombre, apellido1, apellido2, email, telefono, prefijo_pais,
 fecha_registro, fecha_actualizacion, fecha_baja,
 fecha_consentimiento_rgpd)
VALUES (1, 'Aitana', 'García', 'Pérez', 'aitana@example.com', '600000001',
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
       (9, 'Noah', 'Díaz', 'Vázquez', 'noah@example.com', '600000009',
        '+34', TIMESTAMP '2026-01-18 10:00:00', NULL, NULL,
        TIMESTAMP '2026-01-18 10:00:00'),
       (10, 'Marco', 'Torres', 'López', 'marco@example.com', '600000010',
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
        '15001', 'A Coruña', 'A Coruña', 'Piso 2', 'Calle Real 10'),
       (2, DATE '1990-06-20', NULL, 1, 'DNI', '22222222B',
        '15002', 'A Coruña', 'A Coruña', NULL, 'Avenida Finisterre 20'),
       (3, DATE '1995-09-15', NULL, 1, 'DNI', '33333333C',
        '15701', 'Santiago de Compostela', 'A Coruña', NULL, 'Rúa do Vilar 15'),
       (4, DATE '1982-02-01', NULL, 1, 'DNI', '44444444D',
        '15003', 'A Coruña', 'A Coruña', 'Casa con jardín', 'Calle Norte 30'),
       (5, DATE '1992-11-10', NULL, 1, 'DNI', '55555555E',
        '15100', 'Carballo', 'A Coruña', NULL, 'Calle Sur 5'),
       (6, DATE '1978-07-25', NULL, 1, 'DNI', '66666666F',
        '15004', 'A Coruña', 'A Coruña', NULL, 'Calle Centro 8'),
       (7, DATE '1985-03-17', NULL, 1, 'DNI', '77777777G',
        '15005', 'A Coruña', 'A Coruña', NULL, 'Calle Este 12'),
       (8, DATE '1998-12-03', NULL, 1, 'DNI', '88888888H',
        '15006', 'A Coruña', 'A Coruña', NULL, 'Calle Oeste 14'),
       (9, DATE '1987-08-19', NULL, 1, 'DNI', '99999999J',
        '15702', 'Santiago de Compostela', 'A Coruña', NULL, 'Calle Nova 4'),
       (10, DATE '1975-05-05', NULL, 1, 'DNI', '10101010K',
        '15007', 'A Coruña', 'A Coruña', NULL, 'Plaza Mayor 2'),
       (11, DATE '1993-10-30', NULL, 1, 'DNI', '12121212L',
        '15160', 'Sada', 'A Coruña', NULL, 'Calle del Mar 7'),
       (12, DATE '1980-01-14', NULL, 1, 'DNI', '13131313M',
        '15008', 'A Coruña', 'A Coruña', NULL, 'Calle del Parque 9'),
       (13, DATE '2000-06-22', NULL, 1, 'DNI', '14141414N',
        '15009', 'A Coruña', 'A Coruña', NULL, 'Calle Jardines 3'),
       (14, DATE '1989-04-09', NULL, 2, 'PASAPORTE', 'PT123456',
        '4000-001', 'Oporto', 'Oporto', NULL, 'Rua Central 10'),
       (15, DATE '1991-02-18', NULL, 3, 'PASAPORTE', 'FR123456',
        '75001', 'París', 'París', NULL, 'Rue Exemple 20');

-- ============================================================
-- 4. USUARIOS Y ROLES
-- ============================================================

INSERT INTO usuario
(id, persona_id, nombre_usuario, password_hash, activo,
 fecha_creacion, fecha_actualizacion, fecha_baja, fecha_ultimo_acceso)
VALUES (1, 1, 'admin', '$2a$10$hashadmin', TRUE,
        TIMESTAMP '2026-01-10 10:00:00', NULL, NULL, TIMESTAMP '2026-11-10 09:00:00'),
       (2, 2, 'gestor', '$2a$10$hashgestor', TRUE,
        TIMESTAMP '2026-01-11 10:00:00', NULL, NULL, TIMESTAMP '2026-11-09 10:00:00'),
       (3, 3, 'voluntaria', '$2a$10$hashvoluntaria', TRUE,
        TIMESTAMP '2026-01-12 10:00:00', NULL, NULL, NULL),
       (4, 4, 'usuario', '$2a$10$hashusuario', TRUE,
        TIMESTAMP '2026-01-13 10:00:00', NULL, NULL, NULL);

INSERT INTO usuario_rol (usuario_id, rol_id)
VALUES (1, 1),
       (1, 2),
       (2, 2),
       (3, 3),
       (4, 4);


-- ============================================================
-- 5. ANIMALES
-- ============================================================

INSERT INTO animal
(id, nombre, sexo, tamano, fecha_nacimiento,
 es_fecha_nacimiento_estimada, esterilizado, ppp, raza_id)
VALUES (1, 'Luna', 'HEMBRA', 'MEDIANO', DATE '2021-03-10', FALSE, FALSE, FALSE, 1),
       (2, 'Thor', 'MACHO', 'GRANDE', DATE '2019-06-15', FALSE, FALSE, TRUE, 2),
       (3, 'Nala', 'HEMBRA', 'PEQUENO', DATE '2023-01-01', TRUE, TRUE, FALSE, 23),
       (4, 'Rocky', 'MACHO', 'GRANDE', DATE '2018-05-20', FALSE, TRUE, FALSE, 3),
       (5, 'Milo', 'MACHO', 'PEQUENO', DATE '2024-02-01', TRUE, FALSE, FALSE, 24),
       (6, 'Kira', 'HEMBRA', 'MEDIANO', DATE '2020-09-12', FALSE, TRUE, FALSE, 4),
       (7, 'Simba', 'MACHO', 'PEQUENO', DATE '2022-07-01', FALSE, TRUE, FALSE, 25),
       (8, 'Coco', 'HEMBRA', 'PEQUENO', DATE '2023-11-01', TRUE, FALSE, FALSE, 33),
       (9, 'Nilo', 'MACHO', 'MEDIANO', DATE '2017-04-15', FALSE, TRUE, FALSE, 1),
       (10, 'Mora', 'HEMBRA', 'GRANDE', DATE '2016-01-01', TRUE, TRUE, FALSE, 2),
       (11, 'Kawi', 'MACHO', 'PEQUENO', DATE '2025-01-01', TRUE, FALSE, FALSE, 23),
       (12, 'Duna', 'HEMBRA', 'MEDIANO', DATE '2020-10-10', FALSE, TRUE, FALSE, 4),
       (13, 'Bimba', 'HEMBRA', 'PEQUENO', DATE '2022-02-20', FALSE, TRUE, FALSE, 24),
       (14, 'Max', 'MACHO', 'MUY_GRANDE', DATE '2015-06-01', TRUE, FALSE, TRUE, 2),
       (15, 'Noa', 'DESCONOCIDO', 'PEQUENO', DATE '2024-01-01', TRUE, FALSE, FALSE, 23),
       (16, 'Sombra', 'MACHO', 'MEDIANO', DATE '2019-09-09', FALSE, TRUE, FALSE, 1),
       (17, 'Desconocido', 'DESCONOCIDO', 'MEDIANO', NULL, NULL, FALSE, FALSE, 1),
       (18, 'Perdido', 'MACHO', 'GRANDE', DATE '2020-01-01', TRUE, FALSE, FALSE, 3),
       (19, 'Encontrado', 'HEMBRA', 'PEQUENO', DATE '2022-01-01', TRUE, FALSE, FALSE, 23),
       (20, NULL, 'HEMBRA', 'PEQUENO', DATE '2025-05-01', FALSE, FALSE, FALSE, 24);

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
        NULL, NULL,
        'Luna llegó a la protectora después de que su familia comunicara que ya no podía hacerse cargo de ella. El cambio de entorno supuso el comienzo de una nueva etapa en su vida, en la que ha tenido que acostumbrarse a personas, espacios y rutinas diferentes. Desde su llegada, el equipo ha procurado ofrecerle un ambiente tranquilo y acompañarla durante su adaptación.

       Con el paso del tiempo se ha mostrado sociable y tranquila con las personas que se acercan a ella. Disfruta especialmente de los paseos y de los momentos en los que puede explorar su entorno sin prisas. Cuando conoce a alguien, suele acercarse con curiosidad, mostrando interés por lo que ocurre a su alrededor. Parece disfrutar de la compañía y de las interacciones cotidianas, especialmente cuando se desarrollan con calma y naturalidad.

       Luna necesita encontrar un hogar en el que pueda sentirse parte de una familia y recuperar la estabilidad de una convivencia duradera. Sería positivo que sus futuros cuidadores mantuvieran unas rutinas claras, le dedicaran tiempo y continuaran ofreciéndole oportunidades para pasear, jugar y descubrir nuevos lugares. Con paciencia, cariño y una adaptación respetuosa, podrá construir una nueva relación de confianza y comenzar una etapa feliz.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (2, TIMESTAMP '2026-01-02 10:00:00', '900000000000002', TRUE,
        'COMPORTAMIENTO', 'Necesita experiencia con perros grandes.',
        'Thor es un pastor alemán adulto que llegó a la protectora tras un cambio en las circunstancias de su familia. Desde entonces permanece bajo el cuidado de la organización, donde se trabaja para conocer mejor sus necesidades y encontrar una solución adecuada para su futuro. Su historia representa la de muchos animales que, sin haberlo elegido, tienen que comenzar de nuevo y acostumbrarse a una vida diferente.

       Por su tamaño y características, Thor necesita personas que comprendan las responsabilidades que implica convivir con un perro grande. Es importante que quienes se interesen por él tengan experiencia y sepan actuar con responsabilidad en las situaciones cotidianas. Su proceso de adaptación deberá realizarse sin prisas, evitando situaciones que puedan resultarle difíciles y permitiéndole familiarizarse progresivamente con las personas y los entornos.

       Encontrar el hogar adecuado para Thor requiere una valoración cuidadosa y un compromiso a largo plazo. Necesita una familia que esté dispuesta a dedicar tiempo a conocerlo, respetar sus necesidades y seguir las recomendaciones de los profesionales que lo acompañan. Un entorno estable, unas pautas de convivencia coherentes y una relación basada en la confianza serán fundamentales para que pueda desarrollar una nueva etapa con seguridad.',
        NULL, NULL, TRUE, FALSE, TRUE, FALSE, FALSE, FALSE, TRUE, FALSE),

       (3, TIMESTAMP '2026-01-03 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Nala fue encontrada en la calle y trasladada a la protectora para que pudiera recibir cuidados y contar con un lugar seguro. Se desconoce cómo fueron sus primeros meses de vida y qué circunstancias la llevaron a encontrarse sola. Desde su llegada, ha comenzado una nueva etapa en la que puede descansar, alimentarse con regularidad y acostumbrarse poco a poco a un entorno protegido.

       Es una gata joven y de tamaño pequeño que suele mostrar un carácter tranquilo. Durante su estancia ha ido familiarizándose con los espacios y con las personas que se encargan de atenderla. Permite el manejo habitual y continúa descubriendo las rutinas de su nuevo entorno. Como ocurre con muchos animales que han pasado por cambios importantes, es conveniente darle tiempo para que pueda sentirse cómoda y expresar su personalidad con naturalidad.

       Nala merece una familia que quiera acompañarla durante toda su vida y que entienda la importancia de una adaptación progresiva. Necesitará un espacio preparado para ella, lugares donde descansar y oportunidades para jugar y explorar. Con atención, paciencia y un entorno estable podrá seguir desarrollando su confianza y establecer un vínculo duradero con las personas que la reciban en su hogar.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (4, TIMESTAMP '2026-01-04 10:00:00', '900000000000004', TRUE,
        'SALUD', 'Necesita seguimiento veterinario.',
        'Rocky es un labrador adulto que permanece bajo el cuidado de la protectora mientras continúa su proceso de recuperación. Su situación requiere atención y seguimiento, por lo que el equipo procura que sus necesidades estén atendidas y que su evolución pueda observarse de forma adecuada. Durante esta etapa es importante ofrecerle tranquilidad y evitar cambios innecesarios en su entorno.

       Como perro adulto y de tamaño grande, Rocky necesita disponer de espacio suficiente para moverse cómodamente y de una rutina que combine actividad y descanso. La convivencia con él deberá organizarse teniendo en cuenta sus circunstancias actuales y las indicaciones del equipo que lo atiende. Los paseos, los momentos de compañía y las actividades cotidianas deberán adaptarse a su situación, sin exigirle más de lo que pueda asumir en cada momento.

       El futuro de Rocky pasa por encontrar personas responsables que comprendan que puede necesitar una atención especial y que estén dispuestas a mantener el seguimiento recomendado. Una familia comprometida deberá ofrecerle estabilidad, respetar sus tiempos y mantener una comunicación adecuada con los profesionales que conocen su evolución. Lo más importante es que pueda vivir en un entorno seguro, tranquilo y preparado para atender sus necesidades.',
        NULL, NULL, FALSE, FALSE, FALSE, TRUE, FALSE, TRUE, FALSE, TRUE),

       (5, TIMESTAMP '2026-01-05 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Milo es un gato joven de tamaño pequeño que llegó a la protectora sin que se conozcan muchos detalles sobre su vida anterior. Su historia antes de llegar es todavía una incógnita, por lo que el equipo se centra en proporcionarle los cuidados cotidianos y en conocerlo mejor a través de la convivencia. Desde entonces cuenta con un espacio en el que descansar y acostumbrarse progresivamente a las nuevas rutinas.

       Durante su estancia ha ido familiarizándose con los horarios de alimentación, los espacios de descanso y la atención de las personas que lo cuidan. Su personalidad y sus preferencias podrán conocerse mejor con el paso del tiempo, a medida que se sienta más cómodo y gane confianza. Como sucede con otros gatos jóvenes, es importante ofrecerle estímulos adecuados, momentos de juego y lugares tranquilos en los que pueda retirarse cuando lo necesite.

       Milo necesita una familia que quiera acompañarlo mientras continúa creciendo y descubriendo el mundo que le rodea. Un hogar preparado para recibir a un gato, con espacios seguros y tiempo para dedicarle, le permitirá desarrollar sus hábitos y establecer vínculos de confianza. La paciencia durante los primeros días y el respeto por su propio ritmo serán importantes para que su llegada a una nueva casa resulte positiva.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (6, TIMESTAMP '2026-01-06 10:00:00', '900000000000006', FALSE,
        NULL, NULL,
        'Kira es una podenca adulta de tamaño mediano que actualmente busca una familia con la que comenzar una nueva etapa. Es una perra que necesita oportunidades para descubrir su entorno y disfrutar de actividades al aire libre. La protectora quiere encontrar para ella un hogar en el que pueda recibir atención cotidiana y disponer de una vida adaptada a sus características.

       Por su tipo de perro y sus necesidades de actividad, resulta conveniente que sus futuros cuidadores puedan ofrecerle paseos y momentos de exploración. También será importante combinar esas actividades con periodos de descanso y tranquilidad. Como cualquier animal que cambia de hogar, necesitará un tiempo para familiarizarse con los nuevos espacios, los horarios y las personas con las que convivirá.

       Kira necesita una familia que disfrute compartiendo tiempo con ella y que comprenda que la adaptación es un proceso gradual. Un entorno estable, paseos adecuados y una convivencia basada en el respeto le permitirán sentirse segura. La protectora espera que pueda encontrar personas dispuestas a conocerla, acompañarla y ofrecerle la oportunidad de disfrutar de una vida familiar duradera.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, FALSE, TRUE, TRUE, TRUE),

       (7, TIMESTAMP '2026-01-07 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Simba es un gato siamés macho, de tamaño pequeño, nacido el 1 de julio de 2022. Llegó a la protectora y desde entonces recibe atención y cuidados adaptados a sus necesidades. En este nuevo entorno ha comenzado a familiarizarse con los espacios y las rutinas diarias, mientras espera encontrar un hogar en el que pueda continuar su vida con estabilidad.

       Es un gato independiente que agradece disponer de lugares tranquilos en los que descansar y observar lo que sucede a su alrededor. Parece sentirse más cómodo cuando puede acercarse a las personas a su propio ritmo, sin que se le fuerce a interactuar. Para él son importantes los espacios donde pueda retirarse, dormir sin interrupciones y explorar cuando tenga ganas. Su futura familia deberá comprender que cada gato tiene su propia forma de relacionarse y expresar confianza.

       Simba necesita un hogar que respete su carácter y le permita mantener sus momentos de tranquilidad. Será positivo preparar para él un espacio seguro, con zonas de descanso, lugares elevados y oportunidades para jugar y explorar. La paciencia durante la adaptación y una convivencia respetuosa ayudarán a que pueda sentirse protegido y establecer una relación de confianza con quienes compartan su vida.',
        NULL, NULL, TRUE, TRUE, TRUE, FALSE, TRUE, FALSE, TRUE, FALSE),

       (8, TIMESTAMP '2026-01-08 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Coco es una coneja enana de tamaño pequeño que llegó a la protectora siendo todavía joven. Desde su llegada cuenta con un espacio protegido en el que puede descansar y acostumbrarse a las personas que se encargan de sus cuidados. Su estancia permite que el equipo conozca mejor sus hábitos y pueda atender las necesidades propias de un animal de su especie.

       Se describe como una coneja tranquila que necesita un entorno seguro y preparado para ella. Es importante que disponga de espacio suficiente para moverse, refugios donde sentirse protegida y una rutina que le permita explorar sin sobresaltos. También será necesario prestar atención a su alimentación y a las condiciones de su alojamiento, ya que los conejos requieren cuidados específicos que deben conocerse antes de incorporarlos a una familia.

       Coco necesita encontrar un hogar que comprenda que tener una coneja implica responsabilidades y cuidados diferentes a los de otros animales de compañía. Su futura familia deberá informarse sobre sus necesidades, preparar un espacio adecuado y dedicarle tiempo para que pueda acostumbrarse a su nuevo entorno. Una convivencia tranquila, respetuosa y supervisada le permitirá disfrutar de una vida segura y enriquecedora.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (9, TIMESTAMP '2026-01-09 10:00:00', '900000000000009', TRUE,
        'SENIOR', 'Perro senior que necesita hogar.',
        'Nilo es un perro mestizo de edad avanzada que lleva un tiempo bajo el cuidado de la protectora. A lo largo de esta etapa ha podido contar con un lugar donde descansar y recibir atención, pero sigue necesitando encontrar un hogar definitivo. La organización considera prioritario que pueda disfrutar de la tranquilidad y la compañía que merece durante esta etapa de su vida.

       Es un animal muy cariñoso que disfruta de la compañía y de los momentos tranquilos. Por su edad, conviene que sus días transcurran sin demasiadas exigencias y que pueda alternar los paseos con periodos de descanso. Los pequeños momentos de atención, la presencia de personas conocidas y una rutina previsible pueden ayudarle a sentirse cómodo y seguro. Es importante respetar sus ritmos y observar sus necesidades en cada momento.

       Nilo necesita una familia que valore la compañía de un perro senior y que quiera ofrecerle un hogar estable. No busca grandes aventuras, sino personas que puedan dedicarle tiempo, cariño y atención cotidiana. Un espacio cómodo para descansar, paseos adaptados y una convivencia tranquila pueden marcar una gran diferencia en su bienestar. La protectora desea que encuentre una familia que le permita disfrutar plenamente de esta nueva etapa.',
        NULL, NULL, TRUE, TRUE, FALSE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (10, TIMESTAMP '2026-01-10 10:00:00', '900000000000010', FALSE,
        NULL, NULL,
        'Mora es una perra pastor alemán de edad avanzada que busca un entorno tranquilo donde disfrutar de esta etapa de su vida. Su historia forma parte de la de muchos perros que, después de años de vida, necesitan encontrar un lugar en el que sentirse acompañados y protegidos. La protectora quiere que su próximo hogar sea un espacio estable en el que pueda recibir atención y disfrutar de la compañía de una familia.

       Por su edad y tamaño, es recomendable que disponga de una vivienda en la que pueda moverse cómodamente y descansar sin dificultades. Sus rutinas deberán organizarse de manera que pueda mantener una actividad adecuada, sin esfuerzos innecesarios. Los paseos tranquilos, los momentos de compañía y un lugar confortable para dormir serán aspectos importantes de su día a día.

       Mora necesita personas que comprendan las necesidades de un perro senior y que estén dispuestas a acompañarla con paciencia. La familia que la reciba deberá ofrecerle estabilidad, atención y un entorno adaptado a su comodidad. La protectora espera que encuentre un hogar donde pueda disfrutar de la tranquilidad, el cariño y la seguridad que merece.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (11, TIMESTAMP '2026-01-11 10:00:00', NULL, TRUE,
        'VULNERABILIDAD', 'Cachorro encontrado solo.',
        'Kawi es un gato muy joven que fue encontrado solo y trasladado a la protectora para recibir atención y protección. Su llegada hizo necesario buscar un entorno seguro en el que pudiera descansar y comenzar a acostumbrarse a los cuidados de las personas. Al tratarse de un animal tan joven, es especialmente importante acompañar su desarrollo y prestar atención a sus necesidades cotidianas.

       Por su corta edad estimada, necesita un entorno protegido y una atención constante. Es importante que pueda familiarizarse poco a poco con los sonidos, los espacios y las rutinas de un hogar. El juego, el descanso y los momentos de interacción deben formar parte de su día a día, siempre respetando sus necesidades. También será importante que las personas que lo cuiden puedan observar su evolución y seguir las recomendaciones profesionales durante su crecimiento.

       Kawi necesita una familia de acogida que pueda dedicarle tiempo y acompañarlo durante esta etapa. La persona que lo reciba deberá comprender que un animal joven requiere atención, paciencia y supervisión. Un hogar tranquilo y preparado para atender sus necesidades le ayudará a crecer en un entorno seguro y a descubrir progresivamente la convivencia con las personas.',
        NULL, NULL, FALSE, FALSE, FALSE, TRUE, TRUE, TRUE, FALSE, TRUE),

       (12, TIMESTAMP '2026-01-12 10:00:00', '900000000000012', FALSE,
        NULL, NULL,
        'Duna es una podenca adulta de tamaño mediano que se encuentra bajo el cuidado de la protectora. A lo largo de su estancia ha podido conocer diferentes rutinas y entornos, lo que ha permitido observar su capacidad para adaptarse cuando se respetan sus tiempos. La organización quiere ayudarla a encontrar una familia con la que pueda establecer una convivencia estable y duradera.

       Se describe como una perra sociable que puede desenvolverse en diferentes entornos cuando dispone del tiempo necesario para familiarizarse con ellos. En su historia reciente ha participado en un periodo de acogida temporal que finalizó antes de lo previsto. Después de esa experiencia, ha regresado al cuidado de la protectora y necesita volver a encontrar un entorno en el que pueda sentirse segura y acompañada.

       Duna merece una oportunidad de encontrar un hogar en el que la adaptación se realice con tranquilidad y compromiso. Su futura familia deberá estar dispuesta a conocer sus hábitos, respetar sus tiempos y mantener una rutina que le aporte seguridad. Con paciencia y atención podrá volver a acostumbrarse a la vida familiar y disfrutar de la estabilidad que necesita.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (13, TIMESTAMP '2026-01-13 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Bimba es una gata adulta de tamaño pequeño que actualmente se encuentra bajo el cuidado de la protectora. No se dispone de demasiada información sobre su vida anterior, por lo que su historia todavía tiene aspectos desconocidos. Desde su llegada, el equipo se ocupa de atender sus necesidades y de ofrecerle un entorno en el que pueda descansar y desenvolverse con tranquilidad.

       Durante su estancia se continúa observando su comportamiento para conocer mejor sus hábitos y preferencias. Como cada gato, tiene su propio ritmo para relacionarse con las personas y familiarizarse con los espacios. Es importante permitirle explorar cuando se sienta preparada y disponer de lugares tranquilos donde pueda retirarse. La convivencia diaria ayudará a descubrir qué actividades disfruta y qué situaciones le resultan más cómodas.

       Bimba necesita una familia paciente que quiera conocerla y darle tiempo para adaptarse a una nueva vida. Un hogar tranquilo, con espacios preparados para ella y una rutina estable, puede ayudarla a sentirse segura. Su futura familia deberá respetar sus momentos de descanso y ofrecerle oportunidades para jugar, explorar y establecer vínculos de confianza. La protectora espera que encuentre un hogar donde pueda sentirse querida y acompañada.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (14, TIMESTAMP '2026-01-14 10:00:00', '900000000000014', TRUE,
        'SENIOR', 'Perro de edad avanzada.',
        'Max es un pastor alemán de tamaño muy grande y edad avanzada. Actualmente se encuentra bajo el cuidado de la protectora mientras espera encontrar un hogar adecuado para sus características. Por su tamaño y etapa vital, es importante valorar cuidadosamente el entorno en el que vivirá y las condiciones que podrán ofrecerle sus futuros cuidadores.

       Necesita espacio suficiente para moverse cómodamente y una rutina que tenga en cuenta sus necesidades como perro senior. Es conveniente que pueda descansar en un lugar confortable y que sus actividades se adapten a su ritmo. Las personas que convivan con él deberán ser conscientes de la responsabilidad que supone atender a un perro de gran tamaño y organizar los espacios de la vivienda para facilitar su día a día.

       Max necesita una familia comprometida que comprenda sus características y pueda ofrecerle estabilidad. La protectora busca personas que dispongan de un entorno apropiado y que estén dispuestas a dedicarle atención y cuidados durante esta etapa. Una convivencia tranquila, un espacio cómodo y una rutina adaptada pueden ayudarle a disfrutar de una vida familiar con la seguridad que necesita.',
        NULL, NULL, TRUE, TRUE, FALSE, TRUE, FALSE, TRUE, TRUE, TRUE),

       (15, TIMESTAMP '2026-01-15 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Noa es un gato de tamaño pequeño cuya identificación inicial no permitió determinar el sexo. Por este motivo, su historia comienza con algunos datos todavía desconocidos que podrán aclararse cuando se disponga de información confirmada. Actualmente se encuentra bajo el cuidado de la protectora, donde recibe atención y cuenta con un entorno seguro mientras espera una nueva oportunidad.

       No se dispone de información detallada sobre su vida anterior ni sobre las circunstancias que lo llevaron hasta la organización. Por ello, es importante evitar suposiciones y permitir que su personalidad se vaya conociendo a través de la convivencia. Como cualquier gato, necesitará espacios donde descansar, lugares seguros desde los que observar y tiempo para familiarizarse con las personas que se acerquen a él.

       Noa necesita una familia que quiera ofrecerle una oportunidad y que comprenda la importancia de una adaptación progresiva. Un hogar preparado para recibir a un gato, con espacios tranquilos y una rutina estable, le permitirá acostumbrarse a su nueva vida. Sus futuros cuidadores podrán descubrir poco a poco sus preferencias y ayudarle a establecer una relación de confianza basada en el respeto y la paciencia.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (16, TIMESTAMP '2026-01-16 10:00:00', '900000000000016', FALSE,
        NULL, NULL,
        'Sombra es un perro mestizo adulto de tamaño mediano que permanece en la protectora desde su alta en el sistema. Durante este tiempo ha contado con un lugar donde descansar y recibir atención mientras espera encontrar una familia. Su historia representa una nueva oportunidad para un animal que todavía tiene mucho que compartir con las personas que decidan incorporarlo a su vida.

       Se le describe como un perro tranquilo que necesita una convivencia estable y una rutina cotidiana. Los paseos, los momentos de compañía y la posibilidad de descansar en un espacio propio son aspectos importantes para su bienestar. Como cualquier perro que llega a un nuevo hogar, necesitará un periodo para familiarizarse con los espacios, los horarios y las personas que formarán parte de su entorno.

       Sombra necesita una familia que pueda ofrecerle estabilidad y dedicación. Será positivo que sus futuros cuidadores le permitan adaptarse sin prisas y que mantengan unas rutinas que le aporten seguridad. Con paseos adecuados, atención diaria y una convivencia basada en el respeto, podrá disfrutar de una vida familiar en la que se sienta acompañado y querido.',
        NULL, NULL, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE),

       (17, TIMESTAMP '2026-01-17 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Este registro corresponde a un animal cuya identidad no ha podido determinarse. La información disponible llegó a la protectora a través de un aviso y se incorporó al sistema para facilitar la organización y el seguimiento del caso. Al no disponer de una identificación confirmada, es importante conservar únicamente los datos conocidos y evitar atribuirle características que todavía no se han podido comprobar.

       Las circunstancias que rodean su aparición no están suficientemente documentadas. Tampoco se dispone de información fiable sobre su historia anterior, sus hábitos o su comportamiento en un entorno doméstico. Por ese motivo, cualquier actuación relacionada con el caso deberá basarse en la información que pueda obtenerse y verificarse posteriormente. La identificación y la recopilación de nuevos datos permitirán comprender mejor su situación.

       Este expediente tiene como finalidad mantener un registro ordenado de la información recibida y facilitar las actuaciones necesarias. No debe confundirse con una historia de adopción ni con la descripción de un animal cuya situación esté completamente identificada. Si en el futuro se obtiene nueva información, podrá incorporarse para completar el registro y comprender mejor las circunstancias del caso.',
        NULL, NULL, FALSE, FALSE, FALSE, NULL, NULL, NULL, FALSE, FALSE),

       (18, TIMESTAMP '2026-01-18 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Este registro representa a un perro comunicado como perdido. Se creó para centralizar los datos básicos disponibles y facilitar la gestión del anuncio correspondiente. La pérdida de un animal puede generar preocupación y angustia en las personas que conviven con él, por lo que disponer de información organizada resulta importante para coordinar las actuaciones y favorecer su localización.

       La información conocida permite identificarlo como un perro macho de tamaño grande, aunque algunos datos sobre su edad son estimados. No se han incorporado detalles adicionales sobre su comportamiento, sus costumbres o las circunstancias concretas en las que desapareció. Por ello, es importante que cualquier información nueva se contraste antes de incorporarla al expediente.

       El objetivo de este registro es facilitar el seguimiento del aviso y conservar los datos relacionados con el caso. No se trata de una historia de adopción ni de un perfil de búsqueda de familia, sino de un expediente vinculado a la comunicación de una pérdida. Mantener la información ordenada permitirá actualizar el anuncio cuando se produzcan novedades y dejar constancia de las actuaciones realizadas.',
        NULL, NULL, FALSE, FALSE, FALSE, NULL, NULL, NULL, FALSE, FALSE),

       (19, TIMESTAMP '2026-01-19 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Este registro corresponde a una hembra encontrada y comunicada a través de un aviso. La información se incorporó al sistema para conservar los datos disponibles y facilitar el seguimiento de las actuaciones realizadas por la protectora. Cuando se encuentra un animal cuya familia no está identificada en ese momento, resulta importante organizar la información y disponer de un expediente que permita documentar el caso.

       Se conoce que es una hembra de tamaño pequeño, aunque su fecha de nacimiento es estimada. No se dispone de información detallada sobre su historia anterior, sus hábitos o las circunstancias que la llevaron a encontrarse sola. Por ello, el registro debe limitarse a los datos confirmados y evitar incorporar suposiciones sobre su comportamiento o sus experiencias previas.

       El aviso asociado consta como resuelto y se indica que el animal pudo reunirse con su familia. Este expediente permite conservar la trazabilidad del caso y dejar constancia de la información que se gestionó. Aunque ya no sea necesario continuar con las actuaciones de búsqueda, mantener el registro resulta útil para consultar posteriormente los datos y el resultado del aviso.',
        NULL, NULL, FALSE, FALSE, FALSE, NULL, NULL, NULL, FALSE, FALSE),

       (20, TIMESTAMP '2026-01-20 10:00:00', NULL, FALSE,
        NULL, NULL,
        'Este expediente se conserva como registro histórico de un animal fallecido. Su finalidad es mantener la trazabilidad de la información que fue incorporada al sistema y preservar los datos que permiten reconstruir su paso por la organización. Aunque ya no se trate de un animal que requiera atención o gestión cotidiana, su registro sigue formando parte del historial de la protectora.

       La información disponible recoge como fecha de fallecimiento estimada el 1 de octubre de 2026. No se han incorporado circunstancias adicionales ni una causa concreta, ya que esos datos no constan en la información original. Es importante mantener esta distinción y no completar el expediente con explicaciones que no hayan sido confirmadas.

       Conservar este registro permite mantener un historial ordenado y consultar la información asociada al animal cuando sea necesario. También ayuda a que los datos históricos permanezcan diferenciados de los expedientes activos y de aquellos animales que se encuentran en procesos de adopción, acogida o búsqueda. De este modo, la organización puede preservar la memoria de sus registros sin atribuirles información que no esté documentada.',
        DATE '2026-10-01', TRUE, TRUE, TRUE, TRUE, NULL, NULL, NULL, FALSE, FALSE);


-- ============================================================
-- 7. IMAGENES
-- ============================================================

INSERT INTO imagen_animal
    (id, animal_id, url_archivo, texto_alternativo, orden)
VALUES (1, 1, 'luna-1.jpg', 'Luna de frente', 1),
       (2, 1, 'luna-2.jpg', 'Luna jugando', 2),
       (3, 2, 'thor-1.jpg', 'Thor mirando al horizonte', 1),
       (4, 3, 'nala-1.jpg', 'Nala descansando', 1),
       (5, 4, 'rocky-1.jpg', 'Rocky en el exterior', 1),
       (6, 5, 'milo-1.jpg', 'Milo mirando a cámara', 1),
       (7, 6, 'kira-1.jpg', 'Kira paseando', 1),
       (8, 9, 'nilo-1.jpg', 'Nilo mirando a cámara', 1),
       (9, 9, 'nilo-2.jpg', 'Nilo jugando', 2),
       (10, 14, 'max-1.jpg', 'Max de perfil', 1),
       (11, 7, 'simba-1.jpg', 'Simba sentado mirando a cámara', 1),
       (12, 7, 'simba-2.jpg', 'Simba descansando en un lugar tranquilo', 2),
       (13, 7, 'simba-3.jpg', 'Simba explorando su entorno', 3),
       (14, 7, 'simba-4.jpg', 'Primer plano de la cara de Simba', 4),
       (15, 7, 'simba-5.jpg', 'Simba tumbado descansando', 5);

-- ============================================================
-- 8. SOLICITUDES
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
(id, solicitud_id, tipo_vivienda, numero_perros, numero_gatos,
 numero_ninos_menores_6_anios, numero_ninos_mayores_6_anios,
 numero_otros, dispone_licencia_ppp, duracion_maxima_meses)
VALUES (1, 1, 'PISO', 0, 1, 0, 0, 0, FALSE, NULL),
       (2, 2, 'CASA_JARDIN', 1, 0, 0, 1, 0, TRUE, NULL),
       (3, 4, 'CASA', 0, 0, 0, 0, 1, FALSE, 6),
       (4, 5, 'PISO', 0, 0, 0, 0, 0, FALSE, 12),
       (5, 6, 'OTRO', 2, 1, 1, 0, 0, FALSE, 3),
       (6, 9, 'CASA', 0, 2, 0, 0, 0, FALSE, NULL),
       (7, 11, 'CASA_JARDIN', 0, 0, 0, 0, 0, FALSE, 6),
       (8, 13, 'PISO', 0, 1, 0, 0, 0, FALSE, NULL),
       (9, 14, 'CASA', 1, 0, 0, 0, 0, TRUE, 6),
       (10, 15, 'PISO', 0, 0, 0, 0, 0, FALSE, NULL);

-- ============================================================
-- 10. DOCUMENTOS DE CUESTIONARIOS
-- ============================================================

INSERT INTO cuestionario_documento
(id, solicitud_id, tipo_documento, fecha_registro,
 hash_integridad, url_archivo)
VALUES (1, 1, 'GENERAL', TIMESTAMP '2026-02-01 11:00:00',
        'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa',
        'https://example.com/cuestionarios/1.pdf'),
       (2, 4, 'GENERAL', TIMESTAMP '2026-02-04 11:00:00',
        'bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb',
        'https://example.com/cuestionarios/4.pdf'),
       (3, 5, 'REDUCIDO', TIMESTAMP '2026-02-05 11:00:00',
        'cccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc',
        'https://example.com/cuestionarios/5.pdf'),
       (4, 14, 'GENERAL', TIMESTAMP '2026-02-14 11:00:00',
        'dddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddddd',
        'https://example.com/cuestionarios/14.pdf'),
       (5, 15, 'GENERAL', TIMESTAMP '2026-02-15 11:00:00',
        'eeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeeee',
        'https://example.com/cuestionarios/15.pdf');

-- ============================================================
-- 11. CANDIDATURAS DE ADOPCION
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
        TIMESTAMP '2026-02-15 10:00:00', 'DESCARTADO', 'Solicitud rechazada'),
       (5, 10, 5, TIMESTAMP '2026-02-10 10:00:00',
        TIMESTAMP '2026-02-11 10:00:00', 'CANCELADO', 'Solicitud cancelada'),
       (6, 13, 1, TIMESTAMP '2026-02-13 10:00:00',
        NULL, 'PROPUESTO', NULL),
       (7, 15, 9, TIMESTAMP '2026-02-15 10:00:00',
        NULL, 'PROPUESTO', NULL),
       (8, 2, 1, TIMESTAMP '2026-02-16 10:00:00',
        NULL, 'PROPUESTO', NULL),
       (9, 1, 3, TIMESTAMP '2026-02-01 12:00:00',
        TIMESTAMP '2026-02-10 10:00:00', 'FINALIZADO', 'Se formalizó otra adopción');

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
-- ============================================================

INSERT INTO estancia_animal
(id, animal_id, persona_id, solicitud_id, tipo_estancia,
 fecha_inicio, fecha_fin, motivo_fin, observaciones)
VALUES (1, 1, 1, 1, 'ADOPCION',
        TIMESTAMP '2026-02-10 10:00:00', NULL, NULL, 'Adopción formalizada.'),
       (2, 4, 4, 4, 'ACOGIDA',
        TIMESTAMP '2026-02-08 10:00:00', NULL, NULL, 'Acogida vigente.'),
       (3, 5, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-05 10:00:00', NULL, NULL, 'Permanece en la protectora.'),
       (4, 9, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-09 10:00:00', NULL, NULL, 'Estancia vigente en protectora.'),
       (5, 11, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-11 10:00:00', NULL, NULL, 'Cachorro en protectora.'),
       (6, 12, 5, 5, 'ACOGIDA',
        TIMESTAMP '2026-02-06 10:00:00', TIMESTAMP '2026-02-20 10:00:00',
        'DEVOLUCION_ANTICIPADA', 'Acogida finalizada anticipadamente.'),
       (7, 3, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-03 10:00:00', TIMESTAMP '2026-02-01 10:00:00',
        'ADOPCION', 'Finaliza al pasar a adopción.'),
       (8, 14, 14, 14, 'ACOGIDA',
        TIMESTAMP '2026-02-20 10:00:00', NULL, NULL, 'Acogida vigente.'),
       (9, 16, NULL, NULL, 'PROTECTORA',
        TIMESTAMP '2026-01-16 10:00:00', NULL, NULL, 'Estancia en protectora.');

-- ============================================================
-- 14. CUSTODIAS
-- ============================================================

INSERT INTO custodia_animal
    (id, animal_id, persona_id, solicitud_id, fecha_inicio, fecha_fin)
VALUES (1, 1, 1, 1, TIMESTAMP '2026-02-10 10:00:00', NULL),
       (2, 3, 3, 3, TIMESTAMP '2026-02-01 10:00:00', TIMESTAMP '2026-02-05 10:00:00'),
       (3, 5, 10, 10, TIMESTAMP '2026-02-10 10:00:00', TIMESTAMP '2026-02-11 10:00:00');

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
        'contrato-1.pdf',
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
        TIMESTAMP '2026-03-08 10:00:00', NULL, NULL,
        'A Coruña', 'A Coruña', 'Centro', 'Perdido',
        'MACHO', 'GRANDE', 72,
        'https://example.com/anuncios/perdido.jpg',
        'Perro perdido en la zona centro.'),
       (2, 8, 19, 'ENCONTRADO', 'RESUELTO',
        FALSE, TRUE,
        TIMESTAMP '2026-02-09 10:00:00', DATE '2026-05-09',
        NULL, TIMESTAMP '2026-02-12 10:00:00',
        TIMESTAMP '2026-02-12 10:00:00',
        'Santiago de Compostela', 'A Coruña', 'Ensanche', 'Encontrado',
        'HEMBRA', 'PEQUENO', 48,
        'https://example.com/anuncios/encontrado.jpg',
        'Animal encontrado y reunido con su familia.'),
       (3, 12, 17, 'ENCONTRADO', 'RECHAZADO',
        FALSE, FALSE, NULL, NULL, NULL, NULL, NULL,
        'A Coruña', 'A Coruña', 'Monte Alto', 'Desconocido',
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
    ALTER COLUMN id RESTART WITH 7;
ALTER TABLE raza
    ALTER COLUMN id RESTART WITH 49;
ALTER TABLE rol
    ALTER COLUMN id RESTART WITH 5;
ALTER TABLE persona
    ALTER COLUMN id RESTART WITH 16;
ALTER TABLE usuario
    ALTER COLUMN id RESTART WITH 5;
ALTER TABLE animal
    ALTER COLUMN id RESTART WITH 21;
ALTER TABLE imagen_animal
    ALTER COLUMN id RESTART WITH 16;
ALTER TABLE solicitud
    ALTER COLUMN id RESTART WITH 16;
ALTER TABLE cuestionario_inicial
    ALTER COLUMN id RESTART WITH 11;
ALTER TABLE cuestionario_documento
    ALTER COLUMN id RESTART WITH 6;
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

