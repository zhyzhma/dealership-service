--liquibase formatted sql

--changeset kirillvodu:assembly_1 splitStatements:false
DO $$
BEGIN
IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'assembly_order_status') THEN
    CREATE TYPE assembly_order_status AS ENUM ('CREATED', 'ASSEMBLED', 'FAIL');
END IF;
END $$;

--changeset kirillvodu:assembly_2
CREATE TABLE IF NOT EXISTS assembly_orders (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    order_type VARCHAR(50) NOT NULL,
    status assembly_order_status NOT NULL DEFAULT 'CREATED',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    removed BOOLEAN NOT NULL DEFAULT false
);
