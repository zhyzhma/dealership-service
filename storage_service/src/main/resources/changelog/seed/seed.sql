--liquibase formatted sql

--changeset seed:2
INSERT INTO storage_admins (id, keycloak_id)
VALUES (gen_random_uuid(), '28dfa540-90e4-42fa-8945-e3433d5dad75');

--changeset seed:15
INSERT INTO cars (id, base_price, car_model_id, color, engine_id, bodywork_id, interior_id, steering_wheel_id, transmission_id, wheels_id)
VALUES
    (gen_random_uuid(), 25000.00, '10000000-0000-0000-0000-000000000001', 'BLACK', '20000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', '40000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000001', '60000000-0000-0000-0000-000000000001', '70000000-0000-0000-0000-000000000001'),
    (gen_random_uuid(), 55000.00, '10000000-0000-0000-0000-000000000002', 'WHITE', '20000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000002', '40000000-0000-0000-0000-000000000002', '50000000-0000-0000-0000-000000000002', '60000000-0000-0000-0000-000000000002', '70000000-0000-0000-0000-000000000002');

--changeset seed:16
INSERT INTO available_equipment_nodes (id, node_id, type, in_storage, reserved)
VALUES
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000001', 'engine', 10, 2),
    (gen_random_uuid(), '20000000-0000-0000-0000-000000000002', 'engine', 5,  1);
