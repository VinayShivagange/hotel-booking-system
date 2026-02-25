-- Sample data for testing (optional - can be removed in production)

-- Insert sample hotels
INSERT INTO hotels (name, address, city) VALUES
('Grand Hotel', '123 Main Street', 'New York'),
('Seaside Resort', '456 Beach Road', 'Miami'),
('Mountain View Inn', '789 Hill Avenue', 'Denver')
ON CONFLICT DO NOTHING;

-- Insert sample rooms for hotel 1
INSERT INTO rooms (room_number, max_occupants, hotel_id) VALUES
('101', 4, 1),
('102', 4, 1),
('103', 4, 1),
('201', 4, 1),
('202', 4, 1)
ON CONFLICT DO NOTHING;

-- Insert sample rooms for hotel 2
INSERT INTO rooms (room_number, max_occupants, hotel_id) VALUES
('101', 4, 2),
('102', 4, 2),
('201', 4, 2)
ON CONFLICT DO NOTHING;
