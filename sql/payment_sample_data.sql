-- 使用订单数据库
USE drone_order;

-- 支付记录表示例数据
INSERT INTO drone_payment (id, order_id, order_no, user_id, payment_type, transaction_id, payment_amount, payment_status, payment_time, callback_content, callback_time, create_time, update_time) VALUES
(1, 1, 'ORD202312010001', 1, 1, '202312010001', 12999.00, 1, NOW(), '{"result":"success"}', NOW(), NOW(), NOW()),
(2, 2, 'ORD202312010002', 1, 2, '202312010002', 13998.00, 1, NOW(), '{"result":"success"}', NOW(), NOW(), NOW());