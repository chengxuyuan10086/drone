-- 使用评价数据库
USE drone_review;

-- 评价表示例数据
INSERT INTO drone_comment (id, order_id, order_no, user_id, product_id, product_type, product_name, rating, content, pictures, is_anonymous, status, reply_content, reply_time, create_time, update_time) VALUES
(1, 1, 'ORD202312010001', 1, 1, 1, '大疆(DJI) 御 Mavic 3 双摄航拍无人机', 5, '非常好用的无人机，画质清晰，操控流畅，非常满意！', '/images/review1.jpg,/images/review2.jpg', 0, 1, '感谢您的好评，我们会继续努力提供更好的产品和服务！', NOW(), NOW(), NOW()),
(2, 2, 'ORD202312010002', 2, 2, 1, '大疆(DJI) Air 3 双摄航拍无人机', 4, '性能不错，续航能力很强，就是价格有点贵。', '/images/review3.jpg', 1, 1, NULL, NULL, NOW(), NOW()),
(3, 3, 'ORD202312020003', 3, 3, 1, '大疆(DJI) Mini 3 航拍无人机', 5, '轻便小巧，画质很棒，非常适合旅行携带，飞行很稳定。', '/images/review4.jpg,/images/review5.jpg,/images/review6.jpg', 0, 1, '很高兴您喜欢我们的产品，Mini 3确实是很受欢迎的型号！', NOW(), NOW(), NOW()),
(4, 4, 'ORD202312020004', 4, 4, 1, '大疆(DJI) Phantom 4 Pro 无人机', 4, '专业级无人机，拍摄效果出色，但操作起来需要一些技巧。', '/images/review7.jpg', 0, 1, NULL, NULL, NOW(), NOW()),
(5, 5, 'ORD202312030005', 5, 5, 2, '大疆(DJI) 智能飞行电池', 5, '电池续航能力很强，充电速度快，是无人机的好配件。', '/images/review8.jpg,/images/review9.jpg', 1, 1, '感谢您对我们配件的认可！', NOW(), NOW(), NOW()),
(6, 6, 'ORD202312030006', 6, 6, 2, '大疆(DJI) 充电管家', 4, '充电效率不错，可以同时为多块电池充电，节省了不少时间。', '/images/review10.jpg', 0, 1, NULL, NULL, NOW(), NOW()),
(7, 7, 'ORD202312040007', 1, 7, 1, '大疆(DJI) Inspire 2 专业航拍无人机', 5, '专业设备，性能卓越，影像质量非常出色，适合专业拍摄。', '/images/review11.jpg,/images/review12.jpg,/images/review13.jpg', 0, 1, '感谢您选择我们的专业设备，欢迎再次购买！', NOW(), NOW(), NOW()),
(8, 8, 'ORD202312040008', 2, 8, 2, '大疆(DJI) ND 滤镜套装', 4, '滤镜质量很好，对拍摄效果有明显提升，性价比不错。', '/images/review14.jpg', 1, 1, NULL, NULL, NOW(), NOW()),
(9, 9, 'ORD202312050009', 3, 9, 1, '大疆(DJI) Avata 穿越无人机', 5, '飞行体验很棒，第一人称视角很刺激，操控灵活，适合娱乐飞行。', '/images/review15.jpg,/images/review16.jpg', 0, 1, '很高兴您喜欢Avata的独特飞行体验！', NOW(), NOW(), NOW()),
(10, 10, 'ORD202312050010', 4, 10, 2, '大疆(DJI) 遥控器带屏版', 4, '带屏遥控器功能实用，屏幕清晰，操控体验比普通遥控器好很多。', '/images/review17.jpg', 0, 1, NULL, NULL, NOW(), NOW()),
(11, 11, 'ORD202312060011', 5, 1, 1, '大疆(DJI) 御 Mavic 3 双摄航拍无人机', 5, '第二次购买了，产品质量确实不错，航拍效果很棒，服务也很周到。', '/images/review18.jpg', 0, 1, '感谢您的再次购买，期待您继续支持我们的产品！', NOW(), NOW(), NOW()),
(12, 12, 'ORD202312060012', 6, 11, 2, '大疆(DJI) 桨叶保护罩', 3, '保护罩有一定作用，但感觉材质稍显脆弱，希望可以更耐用些。', '/images/review19.jpg,/images/review20.jpg', 1, 1, '感谢您的建议，我们会持续改进产品质量。', NOW(), NOW(), NOW());