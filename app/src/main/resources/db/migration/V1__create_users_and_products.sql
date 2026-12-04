-- Flyway migration V1: runs once per database, recorded in flyway_schema_history.
-- Never edit this file after it has run anywhere; add V2__... instead.
-- Constraints are the last line of defence: even if the UI validation had a bug,
-- the database itself refuses duplicates and negative values.

CREATE TABLE app_users (
    id            INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_app_users PRIMARY KEY,
    username      NVARCHAR(50)      NOT NULL CONSTRAINT uq_app_users_username UNIQUE,
    password_hash NVARCHAR(100)     NOT NULL,   -- BCrypt hash, never the password
    enabled       BIT               NOT NULL CONSTRAINT df_app_users_enabled DEFAULT 1,
    created_at    DATETIME2(3)      NOT NULL CONSTRAINT df_app_users_created_at DEFAULT SYSUTCDATETIME()
);

CREATE TABLE products (
    id          INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_products PRIMARY KEY,
    sku         NVARCHAR(30)      NOT NULL CONSTRAINT uq_products_sku UNIQUE,
    name        NVARCHAR(100)     NOT NULL,
    quantity    INT               NOT NULL CONSTRAINT ck_products_quantity CHECK (quantity >= 0),
    unit_price  DECIMAL(10,2)     NOT NULL CONSTRAINT ck_products_unit_price CHECK (unit_price >= 0),
    created_by  NVARCHAR(50)      NOT NULL,
    created_at  DATETIME2(3)      NOT NULL CONSTRAINT df_products_created_at DEFAULT SYSUTCDATETIME(),
    updated_by  NVARCHAR(50)      NULL,
    updated_at  DATETIME2(3)      NULL
);

CREATE INDEX ix_products_name ON products (name);
