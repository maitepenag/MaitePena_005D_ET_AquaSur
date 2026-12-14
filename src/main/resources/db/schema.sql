USE aquasur;

CREATE TABLE cliente (
            rut VARCHAR(10) NOT NULL PRIMARY KEY,
            nombres VARCHAR(100) NOT NULL,
            apellidos VARCHAR(100) NOT NULL,
            telefono VARCHAR(20) NOT NULL,
            correo VARCHAR(120) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE orden_servicio (
            codigo VARCHAR(20) NOT NULL PRIMARY KEY,
            rut_cliente VARCHAR(10) NOT NULL,
            fecha_ingreso DATE NOT NULL,
            tipo_servicio VARCHAR(20) NOT NULL,
            modalidad VARCHAR(15) NOT NULL,
            estado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE',
            peso_kg DOUBLE NULL,
            categoria_prenda VARCHAR(20) NULL,
            cantidad_prendas INT(11) NULL,
            FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
            ON UPDATE CASCADE
            ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;