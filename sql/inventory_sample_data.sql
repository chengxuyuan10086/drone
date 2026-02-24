-- SKU库存表示例数据
INSERT INTO drone_sku_stock (id, sku_id, current_stock, stock_threshold, create_time, update_time) VALUES
(1, 1, 60, 10, NOW(), NOW()),
(2, 2, 40, 10, NOW(), NOW()),
(3, 3, 100, 20, NOW(), NOW()),
(4, 4, 50, 10, NOW(), NOW()),
(5, 5, 120, 20, NOW(), NOW()),
(6, 6, 80, 15, NOW(), NOW()),
(7, 7, 500, 50, NOW(), NOW()),
(8, 8, 80, 10, NOW(), NOW());

-- 库存操作日志表示例数据
INSERT INTO drone_stock_log (id, sku_id, change_amount, current_stock, operation_type, order_id, operator, remark, create_time) VALUES
(1, 1, -1, 59, 1, 1, 'system', '订单扣减库存', NOW()),
(2, 3, -2, 98, 1, 2, 'system', '订单扣减库存', NOW()),
(3, 7, 10, 510, 3, NULL, 'admin', '手动补货', NOW()),
(4, 5, -5, 115, 1, 3, 'system', '订单扣减库存', NOW()),
(5, 2, 20, 60, 2, NULL, 'admin', '库存调整', NOW());