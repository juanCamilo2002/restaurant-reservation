INSERT INTO users (id, name, email, phone, password, role, created_at, updated_at)
VALUES (
           RANDOM_UUID(),
           'María Pérez',
           'maria@example.com',
           '+573001112233',
           'password123',  -- reemplazar por hash en producción
           'CUSTOMER',
           NOW(),
           NOW()
       );

INSERT INTO users (id, name, email, phone, password, role, created_at, updated_at)
VALUES (
           RANDOM_UUID(),
           'Admin Local',
           'admin@example.com',
           '+573002223344',
           'admin123',
           'ADMIN',
           NOW(),
           NOW()
       );
