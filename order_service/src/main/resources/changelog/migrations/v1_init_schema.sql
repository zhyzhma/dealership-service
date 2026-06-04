--liquibase formatted sql

--changeset kirillvodu:1 splitStatements:false
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'bodywork_type') THEN
CREATE TYPE bodywork_type AS ENUM ('SEDAN', 'STATION_WAGON', 'COUPE');
END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'color_type') THEN
CREATE TYPE color_type AS ENUM ('BLACK', 'GREY', 'WHITE', 'RED', 'ORANGE', 'YELLOW', 'GREEN', 'BLUE', 'PURPLE', 'PINK');
END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'drive_type') THEN
CREATE TYPE drive_type AS ENUM ('FRONT', 'REAR');
END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'fuel_type') THEN
CREATE TYPE fuel_type AS ENUM ('PETROL', 'DIESEL', 'ELECTRICITY');
END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'transmission_box_type') THEN
CREATE TYPE transmission_box_type AS ENUM ('MANUAL', 'AUTOMATIC');
END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'available_car_order_state') THEN
CREATE TYPE available_car_order_state AS ENUM ('PLACED', 'APPROVED', 'WAITING_FOR_PAYMENT', 'CANCELLED', 'PAID', 'READY_FOR_ISSUING', 'COMPLETED');
END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'custom_car_order_state') THEN
CREATE TYPE custom_car_order_state AS ENUM ('PLACED', 'APPROVED', 'WAITING_FOR_PAYMENT', 'CANCELLED', 'PAID', 'WAITING_FOR_DELIVERY', 'READY_FOR_ISSUING', 'COMPLETED');
END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'car_type') THEN
CREATE TYPE car_type AS ENUM ('AVAILABLE', 'CUSTOM');
END IF;
END $$;

--changeset kirillvodu:2
CREATE TABLE IF NOT EXISTS clients (
    id UUID PRIMARY KEY,
    account_balance DECIMAL(19,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

CREATE TABLE IF NOT EXISTS dealership_managers (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

CREATE TABLE IF NOT EXISTS system_admins (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

--changeset kirillvodu:3
CREATE TABLE IF NOT EXISTS engines (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(19,2) NOT NULL,
    fuel_type fuel_type NOT NULL,
    volume DOUBLE PRECISION NOT NULL,
    power INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

CREATE TABLE IF NOT EXISTS bodyworks (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(19,2) NOT NULL,
    bodywork_type bodywork_type NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

CREATE TABLE IF NOT EXISTS interiors (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(19,2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

CREATE TABLE IF NOT EXISTS steering_wheels (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(19,2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

CREATE TABLE IF NOT EXISTS transmissions (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(19,2) NOT NULL,
    transmission_box_type transmission_box_type NOT NULL,
    drive_type drive_type NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

CREATE TABLE IF NOT EXISTS wheels (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(19,2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

--changeset kirillvodu:4
CREATE TABLE IF NOT EXISTS car_models (
    id UUID PRIMARY KEY,
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    CONSTRAINT uq_car_models_brand_model UNIQUE (brand, model)
    );

--changeset kirillvodu:5
CREATE TABLE IF NOT EXISTS engine_compatible_models (
    engine_id UUID NOT NULL,
    car_model_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    PRIMARY KEY (engine_id, car_model_id),
    CONSTRAINT fk_ecm_engine FOREIGN KEY (engine_id) REFERENCES engines(id),
    CONSTRAINT fk_ecm_model FOREIGN KEY (car_model_id) REFERENCES car_models(id)
    );

CREATE TABLE IF NOT EXISTS bodywork_compatible_models (
    bodywork_id UUID NOT NULL,
    car_model_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    PRIMARY KEY (bodywork_id, car_model_id),
    CONSTRAINT fk_bcm_bodywork FOREIGN KEY (bodywork_id) REFERENCES bodyworks(id),
    CONSTRAINT fk_bcm_model FOREIGN KEY (car_model_id) REFERENCES car_models(id)
    );

CREATE TABLE IF NOT EXISTS interior_compatible_models (
    interior_id UUID NOT NULL,
    car_model_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    PRIMARY KEY (interior_id, car_model_id),
    CONSTRAINT fk_icm_interior FOREIGN KEY (interior_id) REFERENCES interiors(id),
    CONSTRAINT fk_icm_model FOREIGN KEY (car_model_id) REFERENCES car_models(id)
    );

CREATE TABLE IF NOT EXISTS steering_wheel_compatible_models (
    steering_wheel_id UUID NOT NULL,
    car_model_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    PRIMARY KEY (steering_wheel_id, car_model_id),
    CONSTRAINT fk_swcm_steering_wheel FOREIGN KEY (steering_wheel_id) REFERENCES steering_wheels(id),
    CONSTRAINT fk_swcm_model FOREIGN KEY (car_model_id) REFERENCES car_models(id)
    );

CREATE TABLE IF NOT EXISTS transmission_compatible_models (
    transmission_id UUID NOT NULL,
    car_model_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    PRIMARY KEY (transmission_id, car_model_id),
    CONSTRAINT fk_tcm_transmission FOREIGN KEY (transmission_id) REFERENCES transmissions(id),
    CONSTRAINT fk_tcm_model FOREIGN KEY (car_model_id) REFERENCES car_models(id)
    );

CREATE TABLE IF NOT EXISTS wheels_compatible_models (
    wheels_id UUID NOT NULL,
    car_model_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    PRIMARY KEY (wheels_id, car_model_id),
    CONSTRAINT fk_wcm_wheels FOREIGN KEY (wheels_id) REFERENCES wheels(id),
    CONSTRAINT fk_wcm_model FOREIGN KEY (car_model_id) REFERENCES car_models(id)
    );

--changeset kirillvodu:6
CREATE TABLE IF NOT EXISTS basic_configurations (
    id UUID PRIMARY KEY,
    base_price DECIMAL(19,2) NOT NULL,
    color color_type NOT NULL,
    car_model_id UUID NOT NULL,
    engine_id UUID NOT NULL,
    bodywork_id UUID NOT NULL,
    interior_id UUID NOT NULL,
    steering_wheel_id UUID NOT NULL,
    transmission_id UUID NOT NULL,
    wheels_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    CONSTRAINT fk_bc_car_model FOREIGN KEY (car_model_id) REFERENCES car_models(id),
    CONSTRAINT fk_bc_engine FOREIGN KEY (engine_id) REFERENCES engines(id),
    CONSTRAINT fk_bc_bodywork FOREIGN KEY (bodywork_id) REFERENCES bodyworks(id),
    CONSTRAINT fk_bc_interior FOREIGN KEY (interior_id) REFERENCES interiors(id),
    CONSTRAINT fk_bc_steering_wheel FOREIGN KEY (steering_wheel_id) REFERENCES steering_wheels(id),
    CONSTRAINT fk_bc_transmission FOREIGN KEY (transmission_id) REFERENCES transmissions(id),
    CONSTRAINT fk_bc_wheels FOREIGN KEY (wheels_id) REFERENCES wheels(id)
    );

--changeset kirillvodu:7
CREATE TABLE IF NOT EXISTS available_equipment_nodes (
    id UUID PRIMARY KEY,
    node_id UUID NOT NULL,
    type VARCHAR(255) NOT NULL,
    quantity INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

--changeset kirillvodu:8
CREATE TABLE IF NOT EXISTS available_car_orders (
    id UUID PRIMARY KEY,
    client_id UUID NOT NULL,
    car_id UUID NOT NULL,
    manager_id UUID NOT NULL,
    state available_car_order_state NOT NULL DEFAULT 'PLACED',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    CONSTRAINT fk_aco_client FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_aco_manager FOREIGN KEY (manager_id) REFERENCES dealership_managers(id)
    );

CREATE TABLE IF NOT EXISTS custom_car_orders (
    id UUID PRIMARY KEY,
    client_id UUID NOT NULL,
    base_price DECIMAL(19,2) NOT NULL,
    car_model_id UUID NOT NULL,
    color color_type NOT NULL,
    engine_id UUID NOT NULL,
    bodywork_id UUID NOT NULL,
    interior_id UUID NOT NULL,
    steering_wheel_id UUID NOT NULL,
    transmission_id UUID NOT NULL,
    wheels_id UUID NOT NULL,
    manager_id UUID NOT NULL,
    state custom_car_order_state NOT NULL DEFAULT 'PLACED',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    CONSTRAINT fk_cco_client FOREIGN KEY (client_id) REFERENCES clients(id),
    CONSTRAINT fk_cco_manager FOREIGN KEY (manager_id) REFERENCES dealership_managers(id)
    );

CREATE TABLE IF NOT EXISTS test_drive_orders (
    id UUID PRIMARY KEY,
    client_id UUID NOT NULL,
    car_id UUID NOT NULL,
    start_time TIMESTAMP NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false,
    CONSTRAINT fk_tdo_client FOREIGN KEY (client_id) REFERENCES clients(id)
    );