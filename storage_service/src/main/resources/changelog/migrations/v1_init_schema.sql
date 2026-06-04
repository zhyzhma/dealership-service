--liquibase formatted sql

--changeset kirillvodu:1 splitStatements:false
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'color_type') THEN
CREATE TYPE color_type AS ENUM ('BLACK', 'GREY', 'WHITE', 'RED', 'ORANGE', 'YELLOW', 'GREEN', 'BLUE', 'PURPLE', 'PINK');
END IF;
END $$;

--changeset kirillvodu:2
CREATE TABLE IF NOT EXISTS storage_admins (
    id UUID PRIMARY KEY,
    keycloak_id uuid NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

--changeset kirillvodu:3
CREATE TABLE IF NOT EXISTS cars (
    id UUID PRIMARY KEY,
    base_price DECIMAL(19,2) NOT NULL,
    car_model_id UUID NOT NULL,
    color color_type NOT NULL,
    engine_id UUID NOT NULL,
    bodywork_id UUID NOT NULL,
    interior_id UUID NOT NULL,
    steering_wheel_id UUID NOT NULL,
    transmission_id UUID NOT NULL,
    wheels_id UUID NOT NULL,
    reserved BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );

--changeset kirillvodu:4
CREATE TABLE IF NOT EXISTS available_equipment_nodes (
    id UUID PRIMARY KEY,
    node_id UUID NOT NULL,
    type VARCHAR(255) NOT NULL,
    in_storage INT NOT NULL,
    reserved INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
    );