-- liquibase formatted sql

--changeset kirillvodu:keycloak_1
ALTER TABLE clients
ADD COLUMN IF NOT EXISTS keycloak_id uuid NOT NULL;

ALTER TABLE dealership_managers
ADD COLUMN IF NOT EXISTS keycloak_id uuid NOT NULL;

ALTER TABLE system_admins
ADD COLUMN IF NOT EXISTS keycloak_id uuid NOT NULL;