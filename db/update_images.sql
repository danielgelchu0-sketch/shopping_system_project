-- Run this ONCE in phpMyAdmin -> SQL tab to attach the 12 bundled product images
-- to an already-existing online_shopping_db without wiping your orders or users!

USE online_shopping_db;

UPDATE products SET image_path = 'images/seed_p001.jpg' WHERE product_code = 'P001';
UPDATE products SET image_path = 'images/seed_p002.jpg' WHERE product_code = 'P002';
UPDATE products SET image_path = 'images/seed_p003.jpg' WHERE product_code = 'P003';
UPDATE products SET image_path = 'images/seed_p004.jpg' WHERE product_code = 'P004';
UPDATE products SET image_path = 'images/seed_p005.jpg' WHERE product_code = 'P005';
UPDATE products SET image_path = 'images/seed_p006.jpg' WHERE product_code = 'P006';
UPDATE products SET image_path = 'images/seed_p007.png' WHERE product_code = 'P007';
UPDATE products SET image_path = 'images/seed_p008.png' WHERE product_code = 'P008';
UPDATE products SET image_path = 'images/seed_p009.png' WHERE product_code = 'P009';
UPDATE products SET image_path = 'images/seed_p010.png' WHERE product_code = 'P010';
UPDATE products SET image_path = 'images/seed_p011.png' WHERE product_code = 'P011';
UPDATE products SET image_path = 'images/seed_p012.png' WHERE product_code = 'P012';
