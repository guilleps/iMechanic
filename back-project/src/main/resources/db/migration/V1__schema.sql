-- =====================================================================
-- iMechanic: esquema inicial
-- Fechas en UTC (DATETIME(6)); importes en DECIMAL(10,2); booleanos en BIT(1).
-- =====================================================================

-- ---------- Cuentas y sesiones ----------

CREATE TABLE user_account (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(100) NOT NULL,
    password_hash VARCHAR(100) NULL COMMENT 'NULL = invitación sin aceptar',
    role          VARCHAR(30)  NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    created_at    DATETIME(6)  NOT NULL,
    updated_at    DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_account_email UNIQUE (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE account_token (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL,
    purpose    VARCHAR(30) NOT NULL,
    token_hash VARCHAR(64)    NOT NULL COMMENT 'SHA-256 del token enviado por correo',
    created_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used_at    DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_account_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_account_token_user FOREIGN KEY (user_id) REFERENCES user_account (id) ON DELETE CASCADE,
    INDEX ix_account_token_user_purpose (user_id, purpose)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE user_session (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    user_id             BIGINT       NOT NULL,
    token_hash          VARCHAR(64)     NOT NULL COMMENT 'SHA-256 del refresh token vigente',
    previous_token_hash VARCHAR(64)     NULL COMMENT 'Refresh token anterior: detecta su reutilización',
    created_at          DATETIME(6)  NOT NULL,
    rotated_at          DATETIME(6)  NOT NULL,
    expires_at          DATETIME(6)  NOT NULL,
    revoked_at          DATETIME(6)  NULL,
    user_agent          VARCHAR(255) NULL,
    ip_address          VARCHAR(45)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_user_session_token UNIQUE (token_hash),
    CONSTRAINT fk_user_session_user FOREIGN KEY (user_id) REFERENCES user_account (id) ON DELETE CASCADE,
    INDEX ix_user_session_previous (previous_token_hash),
    INDEX ix_user_session_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Talleres y personal ----------

CREATE TABLE workshop (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    name              VARCHAR(120) NOT NULL,
    tax_id            VARCHAR(20)  NULL COMMENT 'RUC u otro identificador fiscal',
    address           VARCHAR(200) NOT NULL,
    phone             VARCHAR(20)  NOT NULL,
    next_order_number INT          NOT NULL DEFAULT 1,
    created_at        DATETIME(6)  NOT NULL,
    updated_at        DATETIME(6)  NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE staff_member (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    workshop_id BIGINT      NOT NULL,
    user_id     BIGINT      NOT NULL,
    first_name  VARCHAR(60) NOT NULL,
    last_name   VARCHAR(60) NOT NULL,
    phone       VARCHAR(20) NULL,
    created_at  DATETIME(6) NOT NULL,
    updated_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_staff_member_user UNIQUE (user_id),
    CONSTRAINT fk_staff_member_workshop FOREIGN KEY (workshop_id) REFERENCES workshop (id),
    CONSTRAINT fk_staff_member_user FOREIGN KEY (user_id) REFERENCES user_account (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Catálogo de servicios ----------

CREATE TABLE service_template (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500) NULL,
    category    VARCHAR(20)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_service_template_name UNIQUE (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE service_template_step (
    template_id BIGINT       NOT NULL,
    position    INT          NOT NULL,
    name        VARCHAR(150) NOT NULL,
    PRIMARY KEY (template_id, position),
    CONSTRAINT fk_service_template_step FOREIGN KEY (template_id) REFERENCES service_template (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE service_offering (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    workshop_id BIGINT        NOT NULL,
    name        VARCHAR(100)  NOT NULL,
    description VARCHAR(500)  NULL,
    category    VARCHAR(20)   NOT NULL,
    base_price  DECIMAL(10, 2) NOT NULL,
    active      BIT(1)        NOT NULL,
    created_at  DATETIME(6)   NOT NULL,
    updated_at  DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_service_offering_name UNIQUE (workshop_id, name),
    CONSTRAINT fk_service_offering_workshop FOREIGN KEY (workshop_id) REFERENCES workshop (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE service_offering_step (
    service_offering_id BIGINT       NOT NULL,
    position            INT          NOT NULL,
    name                VARCHAR(150) NOT NULL,
    PRIMARY KEY (service_offering_id, position),
    CONSTRAINT fk_service_offering_step FOREIGN KEY (service_offering_id) REFERENCES service_offering (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- Qué servicios puede realizar cada mecánico
CREATE TABLE mechanic_specialty (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    staff_member_id     BIGINT      NOT NULL,
    service_offering_id BIGINT      NOT NULL,
    created_at          DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_mechanic_specialty UNIQUE (staff_member_id, service_offering_id),
    CONSTRAINT fk_mechanic_specialty_staff FOREIGN KEY (staff_member_id) REFERENCES staff_member (id) ON DELETE CASCADE,
    CONSTRAINT fk_mechanic_specialty_service FOREIGN KEY (service_offering_id) REFERENCES service_offering (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Clientes (compartidos entre talleres) ----------

CREATE TABLE customer (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    user_id         BIGINT      NULL COMMENT 'Cuenta para el portal; NULL = cliente sin correo',
    first_name      VARCHAR(60) NOT NULL,
    last_name       VARCHAR(60) NOT NULL,
    document_number VARCHAR(20) NULL,
    phone           VARCHAR(20) NULL,
    created_at      DATETIME(6) NOT NULL,
    updated_at      DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_customer_user UNIQUE (user_id),
    CONSTRAINT uk_customer_document UNIQUE (document_number),
    CONSTRAINT fk_customer_user FOREIGN KEY (user_id) REFERENCES user_account (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- Clientes atendidos por cada taller (cada taller solo ve los suyos)
CREATE TABLE workshop_customer (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    workshop_id BIGINT      NOT NULL,
    customer_id BIGINT      NOT NULL,
    created_at  DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_workshop_customer UNIQUE (workshop_id, customer_id),
    CONSTRAINT fk_workshop_customer_workshop FOREIGN KEY (workshop_id) REFERENCES workshop (id),
    CONSTRAINT fk_workshop_customer_customer FOREIGN KEY (customer_id) REFERENCES customer (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Vehículos ----------

CREATE TABLE vehicle_brand (
    id   BIGINT      NOT NULL AUTO_INCREMENT,
    name VARCHAR(60) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_vehicle_brand_name UNIQUE (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE vehicle_model (
    id       BIGINT      NOT NULL AUTO_INCREMENT,
    brand_id BIGINT      NOT NULL,
    name     VARCHAR(60) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_vehicle_model_name UNIQUE (brand_id, name),
    CONSTRAINT fk_vehicle_model_brand FOREIGN KEY (brand_id) REFERENCES vehicle_brand (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE vehicle (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    owner_id   BIGINT      NOT NULL,
    plate      VARCHAR(10) NOT NULL COMMENT 'Normalizada: mayúsculas, sin espacios ni guiones',
    model_id   BIGINT      NULL COMMENT 'NULL = marca/modelo fuera del catálogo',
    brand      VARCHAR(60) NOT NULL,
    model      VARCHAR(60) NOT NULL,
    year       INT         NULL,
    color      VARCHAR(30) NULL,
    type       VARCHAR(20) NOT NULL,
    active     BIT(1)      NOT NULL COMMENT '0 = el cliente lo retiró de su garaje',
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_vehicle_plate UNIQUE (plate),
    CONSTRAINT fk_vehicle_owner FOREIGN KEY (owner_id) REFERENCES customer (id),
    CONSTRAINT fk_vehicle_model FOREIGN KEY (model_id) REFERENCES vehicle_model (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Órdenes de servicio ----------

CREATE TABLE service_order (
    id            BIGINT         NOT NULL AUTO_INCREMENT,
    workshop_id   BIGINT         NOT NULL,
    number        INT            NOT NULL COMMENT 'Correlativo por taller (ORD-0001)',
    vehicle_id    BIGINT         NOT NULL,
    customer_id   BIGINT         NOT NULL COMMENT 'Dueño del vehículo al abrir la orden',
    created_by_id BIGINT         NOT NULL,
    description   VARCHAR(1000)  NULL COMMENT 'Motivo de la visita / problema reportado',
    mileage       INT            NULL COMMENT 'Kilometraje al ingresar',
    status        VARCHAR(20)    NOT NULL,
    total_amount  DECIMAL(10, 2) NOT NULL,
    ready_at      DATETIME(6)    NULL,
    delivered_at  DATETIME(6)    NULL,
    cancelled_at  DATETIME(6)    NULL,
    cancel_reason VARCHAR(500)   NULL,
    created_at    DATETIME(6)    NOT NULL,
    updated_at    DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_service_order_number UNIQUE (workshop_id, number),
    CONSTRAINT fk_service_order_workshop FOREIGN KEY (workshop_id) REFERENCES workshop (id),
    CONSTRAINT fk_service_order_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (id),
    CONSTRAINT fk_service_order_customer FOREIGN KEY (customer_id) REFERENCES customer (id),
    CONSTRAINT fk_service_order_created_by FOREIGN KEY (created_by_id) REFERENCES staff_member (id),
    INDEX ix_service_order_workshop_status (workshop_id, status),
    INDEX ix_service_order_workshop_delivered (workshop_id, delivered_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE order_item (
    id                  BIGINT         NOT NULL AUTO_INCREMENT,
    order_id            BIGINT         NOT NULL,
    service_offering_id BIGINT         NOT NULL,
    mechanic_id         BIGINT         NOT NULL,
    service_name        VARCHAR(100)   NOT NULL COMMENT 'Copia: el catálogo puede cambiar después',
    category            VARCHAR(20)    NOT NULL,
    price               DECIMAL(10, 2) NOT NULL COMMENT 'Precio base al crear la orden',
    status              VARCHAR(20)    NOT NULL,
    started_at          DATETIME(6)    NULL,
    completed_at        DATETIME(6)    NULL,
    created_at          DATETIME(6)    NOT NULL,
    updated_at          DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_order_item_service UNIQUE (order_id, service_offering_id),
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES service_order (id) ON DELETE CASCADE,
    CONSTRAINT fk_order_item_service FOREIGN KEY (service_offering_id) REFERENCES service_offering (id),
    CONSTRAINT fk_order_item_mechanic FOREIGN KEY (mechanic_id) REFERENCES staff_member (id),
    INDEX ix_order_item_mechanic_status (mechanic_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- Checklist del ítem (copia de los pasos del servicio al crear la orden)
CREATE TABLE order_item_step (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    order_item_id BIGINT       NOT NULL,
    position      INT          NOT NULL,
    name          VARCHAR(150) NOT NULL,
    completed     BIT(1)       NOT NULL,
    completed_at  DATETIME(6)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_item_step_item FOREIGN KEY (order_item_id) REFERENCES order_item (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- Fotos de evidencia: de la orden (recepción) o de un ítem (mecánico)
CREATE TABLE evidence (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    order_id       BIGINT       NOT NULL,
    order_item_id  BIGINT       NULL,
    uploaded_by_id BIGINT       NOT NULL,
    description    VARCHAR(500) NULL,
    storage_key    VARCHAR(255) NOT NULL,
    url            VARCHAR(500) NOT NULL,
    content_type   VARCHAR(50)  NOT NULL,
    size_bytes     BIGINT       NOT NULL,
    created_at     DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_evidence_order FOREIGN KEY (order_id) REFERENCES service_order (id) ON DELETE CASCADE,
    CONSTRAINT fk_evidence_item FOREIGN KEY (order_item_id) REFERENCES order_item (id) ON DELETE CASCADE,
    CONSTRAINT fk_evidence_uploaded_by FOREIGN KEY (uploaded_by_id) REFERENCES staff_member (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- Historial de la orden (timeline visible para el taller y el cliente)
CREATE TABLE order_event (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    order_id   BIGINT       NOT NULL,
    item_id    BIGINT       NULL COMMENT 'Sin FK: el evento se conserva si se quita el ítem',
    type       VARCHAR(30)  NOT NULL,
    message    VARCHAR(255) NOT NULL,
    actor_name VARCHAR(120) NOT NULL,
    created_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_event_order FOREIGN KEY (order_id) REFERENCES service_order (id) ON DELETE CASCADE,
    INDEX ix_order_event_order (order_id, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
