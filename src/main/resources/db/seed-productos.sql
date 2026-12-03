-- Datos de demostración del inventario. Solo se cargan si la tabla está vacía.
INSERT INTO productos (codigo, nombre, descripcion, categoria, precio, stock, stock_minimo, activo) VALUES
('HER-001', 'Taladro percutor 650 W', 'Taladro con función de percusión, mandril de 13 mm y velocidad variable.', 'Herramientas', 289900.00, 8, 3, TRUE),
('HER-002', 'Martillo de uña 16 oz', 'Mango de fibra de vidrio y cabeza de acero forjado.', 'Herramientas', 45900.00, 15, 5, TRUE),
('HER-003', 'Cinta métrica 5 m', 'Cinta retráctil con freno y cuerpo antideslizante.', 'Herramientas', 23900.00, 3, 5, TRUE),
('FER-004', 'Caja de tornillos 1 pulgada x 100', 'Tornillos autorroscantes para madera, punta en estrella.', 'Ferretería', 18900.00, 40, 10, TRUE),
('FER-005', 'Candado de seguridad 50 mm', 'Candado con arco de acero templado y dos llaves.', 'Ferretería', 32900.00, 0, 4, TRUE),
('PIN-006', 'Pintura acrílica blanca 1 galón', 'Pintura lavable para interiores y exteriores, acabado mate.', 'Pinturas', 74900.00, 6, 2, TRUE),
('PIN-007', 'Brocha de cerda 3 pulgadas', 'Brocha de cerda natural con mango de madera.', 'Pinturas', 12900.00, 25, 8, TRUE),
('ELE-008', 'Cable THHN 12 AWG por metro', 'Cable de cobre para instalaciones eléctricas residenciales.', 'Eléctrico', 3900.00, 120, 30, TRUE),
('ELE-009', 'Tomacorriente doble 110 V', 'Tomacorriente polarizado con placa de acabado blanco.', 'Eléctrico', 15900.00, 18, 6, TRUE),
('PLO-010', 'Llave de paso 1/2 pulgada', 'Llave de bola en bronce para control de agua potable.', 'Plomería', 27500.00, 4, 6, TRUE),
('PLO-011', 'Tubo PVC 1/2 pulgada x 3 m', 'Tubo de PVC sanitario de alta resistencia.', 'Plomería', 9800.00, 30, 10, FALSE),
('JAR-012', 'Manguera reforzada 1/2 pulgada x 15 m', 'Manguera para riego con refuerzo interno y conectores.', 'Jardín', 48900.00, 7, 3, TRUE),
('SEG-013', 'Guantes de seguridad industrial', 'Guantes de carnaza con refuerzo en palma y puño.', 'Seguridad industrial', 8500.00, 50, 15, TRUE),
('SEG-014', 'Casco de seguridad', 'Casco con suspensión ajustable y barbiquejo.', 'Seguridad industrial', 21500.00, 2, 5, TRUE);
