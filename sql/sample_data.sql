-- 商品分类表数据
INSERT INTO product_category (id, name, parent_id, depth, keywords, sort, icon, enable, is_parent, is_display, create_time, update_time) VALUES
(1, '无人机整机', 0, 1, '无人机,飞行器,航拍', 1, '/images/q1.jpg', 1, 1, 1, NOW(), NOW()),
(2, '无人机配件', 0, 1, '配件,螺旋桨,电池,遥控器', 2, '/images/q2.jpg', 1, 1, 1, NOW(), NOW()),
(3, '消费级无人机', 1, 2, '消费级,入门级,航拍', 1, '/images/4.jpg', 1, 0, 1, NOW(), NOW()),
(4, '专业级无人机', 1, 2, '专业级,工业级,测绘', 2, '/images/780.jpg', 1, 0, 1, NOW(), NOW()),
(5, '相机镜头', 2, 2, '镜头,相机,光学', 1, '/images/4316.jpg_wh860.jpg', 1, 0, 1, NOW(), NOW()),
(6, '电池配件', 2, 2, '电池,充电器,电源', 2, '/images/LmrysSTAkK_small.jpg', 1, 0, 1, NOW(), NOW());

-- 品牌表数据
INSERT INTO drone_brand (id, name, english_name, logo, description, website, sort, is_enabled, create_time, update_time) VALUES
(1, '大疆', 'DJI', '/images/74d1641c0bbb1a9c013f83a21101b878.jpg', '全球领先的无人机制造商', 'https://www.dji.com', 1, 1, NOW(), NOW()),
(2, '零度智控', 'DOBBY', '/images/3751-hzxsvnn6932246.jpg', '专注于智能无人机研发', 'http://www.dobby.com', 2, 1, NOW(), NOW()),
(3, '亿航', 'EHANG', '/images/downloaded-image.png', '致力于智能无人机技术', 'http://www.ehang.com', 3, 1, NOW(), NOW()),
(4, '哈博森', 'Hubsan', '/images/downloaded-image (1).png', '创新型无人机及配件厂商', 'http://www.hubsan.com', 4, 1, NOW(), NOW()),
(5, '司马航模', 'Syma', '/images/downloaded-image (2).png', '知名的航模及无人机品牌', 'http://www.syma.com', 5, 1, NOW(), NOW());

-- 属性模板表数据
INSERT INTO drone_attribute_template (id, name, pinyin, keywords, sort, create_time, update_time) VALUES
(1, '无人机通用模板', 'wu_ren_ji_tong_yong_mu_ban', '无人机,通用,基础', 1, NOW(), NOW()),
(2, '配件通用模板', 'pei_jian_tong_yong_mu_ban', '配件,通用', 2, NOW(), NOW()),
(3, '电池模板', 'dian_chi_mu_ban', '电池,电源,充电', 3, NOW(), NOW());

-- 属性表数据
INSERT INTO drone_attribute (id, template_id, name, description, type, input_type, value_list, unit, sort, is_allow_customize, create_time, update_time) VALUES
(1, 1, '最大起飞重量', '含电池、桨叶和收纳箱', 0, 0, NULL, '克', 1, 0, NOW(), NOW()),
(2, 1, '对角轴距', '螺旋桨间的距离', 0, 0, NULL, '毫米', 2, 0, NOW(), NOW()),
(3, 1, '最大上升速度', '垂直方向的最大速度', 0, 0, NULL, '米/秒', 3, 0, NOW(), NOW()),
(4, 1, '颜色', '机身颜色选项', 1, 3, '黑,白,灰,红,蓝', NULL, 4, 1, NOW(), NOW()),
(5, 2, '适用型号', '适用于哪些无人机型号', 0, 0, NULL, NULL, 1, 1, NOW(), NOW()),
(6, 3, '电池容量', '电池的电容量', 0, 0, NULL, '毫安时', 1, 0, NOW(), NOW());

-- SPU表数据
INSERT INTO drone_spu (id, name, type_number, title, description, list_price, stock, stock_threshold, unit, brand_id, brand_name, category_id, category_name, attribute_template_id, album_id, pictures, video_url, keywords, tags, sales, comment_count, positive_comment_count, sort, is_deleted, is_published, is_new_arrival, is_recommend, is_checked, auditor, audit_time, create_time, update_time) VALUES
(1, '御 Mavic 3', 'MAV-001', '大疆(DJI) 御 Mavic 3 双摄航拍无人机', '哈苏专业双影像系统，一英寸CMOS主摄像头，最长46分钟续航', 12999.00, 100, 10, '台', 1, '大疆', 3, '消费级无人机', 1, 1, '["/images/downloaded-image (3).png","/images/2021051521244130.jpg","/images/74d1641c0bbb1a9c013f83a21101b878.jpg"]', NULL, '大疆,御,Mavic3,航拍,双摄', '热销,旗舰款', 50, 20, 18, 1, 0, 1, 1, 1, 1, 'admin', NOW(), NOW(), NOW()),
(2, 'Air 3', 'AIR-003', '大疆(DJI) Air 3 双摄航拍无人机', '一机双影，4K HDR双摄像头，最长46分钟续航', 6999.00, 150, 15, '台', 1, '大疆', 3, '消费级无人机', 1, 2, '["/images/downloaded-image (2).png","/images/downloaded-image (1).png","/images/downloaded-image.png"]', NULL, '大疆,Air3,航拍,双摄', '热销,性价比', 120, 45, 42, 2, 0, 1, 0, 1, 1, 'admin', NOW(), NOW(), NOW()),
(3, 'Mini 3 Pro', 'MIN-002', '大疆(DJI) Mini 3 Pro 无人机', '轻于249克，4K HDR，最长38分钟续航', 4999.00, 200, 20, '台', 1, '大疆', 3, '消费级无人机', 1, 3, '["/images/3751-hzxsvnn6932246.jpg","/images/4.jpg","/images/q1.jpg"]', NULL, '大疆,Mini3Pro,轻便,入门', '轻便,入门', 200, 80, 75, 3, 0, 1, 1, 0, 1, 'admin', NOW(), NOW(), NOW()),
(4, '智能飞行电池', 'BAT-001', '大疆(DJI) 御 Mavic 3 智能飞行电池', '高密度锂聚合物电池，安全可靠', 599.00, 500, 50, '块', 1, '大疆', 6, '电池配件', 3, 4, '["/images/LmrysSTAkK_small.jpg","/images/780.jpg"]', NULL, '大疆,电池,Mavic3', '原装,续航', 80, 15, 14, 1, 0, 1, 0, 0, 1, 'admin', NOW(), NOW(), NOW()),
(5, '专用遥控器', 'CTR-001', '大疆(DJI) 御 Mavic 3 专用遥控器', 'O3+ 图传技术，最远遥控距离15公里', 1299.00, 80, 8, '个', 1, '大疆', 2, '无人机配件', 2, 5, '["/images/q2.jpg","/images/4316.jpg_wh860.jpg"]', NULL, '大疆,遥控器,Mavic3', '原装配件', 30, 8, 7, 1, 0, 1, 0, 0, 1, 'admin', NOW(), NOW(), NOW());

-- SKU表数据
INSERT INTO drone_sku (id, spu_id, title, bar_code, attribute_template_id, specifications, album_id, pictures, video_url, price, stock, stock_threshold, sales, comment_count, positive_comment_count, sort, create_time, update_time) VALUES
(1, 1, '大疆(DJI) 御 Mavic 3 双摄航拍无人机 标准版 黑色', '6954321789012', 1, '{"颜色":"黑色"}', 1, '["/images/downloaded-image (3).png","/images/2021051521244130.jpg"]', NULL, 12999.00, 60, 6, 30, 12, 11, 1, NOW(), NOW()),
(2, 1, '大疆(DJI) 御 Mavic 3 双摄航拍无人机 标准版 白色', '6954321789013', 1, '{"颜色":"白色"}', 1, '["/images/74d1641c0bbb1a9c013f83a21101b878.jpg","/images/3751-hzxsvnn6932246.jpg"]', NULL, 12999.00, 40, 4, 20, 8, 7, 2, NOW(), NOW()),
(3, 2, '大疆(DJI) Air 3 双摄航拍无人机 标准版 黑色', '6954321789021', 1, '{"颜色":"黑色"}', 2, '["/images/downloaded-image (2).png","/images/downloaded-image (1).png"]', NULL, 6999.00, 100, 10, 80, 30, 28, 1, NOW(), NOW()),
(4, 2, '大疆(DJI) Air 3 双摄航拍无人机 标准版 蓝色', '6954321789022', 1, '{"颜色":"蓝色"}', 2, '["/images/downloaded-image.png","/images/LmrysSTAkK_small.jpg"]', NULL, 6999.00, 50, 5, 40, 15, 14, 2, NOW(), NOW()),
(5, 3, '大疆(DJI) Mini 3 Pro 无人机 标准版 灰色', '6954321789031', 1, '{"颜色":"灰色"}', 3, '["/images/4.jpg","/images/q1.jpg"]', NULL, 4999.00, 120, 12, 100, 40, 38, 1, NOW(), NOW()),
(6, 3, '大疆(DJI) Mini 3 Pro 无人机 标准版 绿色', '6954321789032', 1, '{"颜色":"绿色"}', 3, '["/images/q2.jpg","/images/4316.jpg_wh860.jpg"]', NULL, 4999.00, 80, 8, 100, 40, 37, 2, NOW(), NOW()),
(7, 4, '大疆(DJI) 御 Mavic 3 智能飞行电池', '6954321789041', 3, '{}', 4, '["/images/LmrysSTAkK_small.jpg","/images/780.jpg"]', NULL, 599.00, 500, 50, 80, 15, 14, 1, NOW(), NOW()),
(8, 5, '大疆(DJI) 御 Mavic 3 专用遥控器', '6954321789051', 2, '{}', 5, '["/images/q2.jpg","/images/4316.jpg_wh860.jpg"]', NULL, 1299.00, 80, 8, 30, 8, 7, 1, NOW(), NOW());

-- 购物车表示例数据
INSERT INTO drone_cart (id, user_id, sku_id, quantity, selected, create_time, update_time) VALUES
(1, 1, 1, 1, 1, NOW(), NOW()),
(2, 1, 3, 2, 1, NOW(), NOW()),
(3, 2, 5, 1, 0, NOW(), NOW());

-- 订单表示例数据
INSERT INTO drone_order (id, order_no, user_id, total_amount, payment_amount, discount_amount, shipping_fee, payment_type, status, shipping_address, consignee, phone, note, payment_time, shipping_time, complete_time, create_time, update_time) VALUES
(1, 'ORD202312010001', 1, 12999.00, 12999.00, 0.00, 0.00, 1, 3, '北京市朝阳区xxx街道', '张三', '13800138000', '请小心包装', NOW(), NOW(), NOW(), NOW(), NOW()),
(2, 'ORD202312010002', 1, 13998.00, 13998.00, 0.00, 0.00, 2, 1, '北京市海淀区xxx街道', '李四', '13900139000', '', NOW(), NULL, NULL, NOW(), NOW());

-- 订单明细表示例数据
INSERT INTO drone_order_item (id, order_id, order_no, product_id, product_name, product_image, product_type, product_spec, price, quantity, total_price, create_time, update_time) VALUES
(1, 1, 'ORD202312010001', 1, '大疆(DJI) 御 Mavic 3 双摄航拍无人机', '/images/downloaded-image (3).png', 1, '{"颜色":"黑色"}', 12999.00, 1, 12999.00, NOW(), NOW()),
(2, 2, 'ORD202312010002', 2, '大疆(DJI) Air 3 双摄航拍无人机', '/images/downloaded-image (2).png', 1, '{"颜色":"黑色"}', 6999.00, 2, 13998.00, NOW(), NOW());

-- 插入轮播图数据
INSERT INTO drone_banner (title, image_url, video_url, link_type, link_value, sort, is_active, start_time, end_time) VALUES
('新款无人机发布', '/images/downloaded-image (3).png', '/images/2021051521244130.jpg', 1, '1001', 1, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('节日促销活动', '/images/downloaded-image (2).png', '/images/2021051521244130.jpg', 3, 'https://shop.example.com/promotion', 2, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59'),
('航拍大赛开启', '/images/downloaded-image (1).png', '/images/2021051521244130.jpg', 2, '5', 3, 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59');

-- 插入视频数据
INSERT INTO drone_video (title, cover_url, video_url, duration, description, link_type, link_value, is_recommend, sort, view_count) VALUES
('无人机新手入门教程', '/images/2021051521244130.jpg', '/images/2021051521244130.jpg', 300, '适合初学者的基础操作指南', 1, '2001', 1, 1, 1500),
('专业航拍技巧分享', '/images/74d1641c0bbb1a9c013f83a21101b878.jpg', '/images/2021051521244130.jpg', 600, '提升拍摄质量的专业技巧', 2, NULL, 1, 2, 2300);

-- 插入广告数据
INSERT INTO drone_advertisement (name, position, content_type, content_url, html_content, link_target, is_active, start_time, end_time, sort) VALUES
('首页顶部横幅', 'home_top', 1, '/images/3751-hzxsvnn6932246.jpg', NULL, 'https://shop.example.com/special', 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1),
('侧边栏推广', 'sidebar_promo', 3, NULL, '<div style="background:#f5f5f5;padding:20px;"><h3>限时特惠</h3><p>精选无人机配件8折起</p></div>', 'https://shop.example.com/discount', 1, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 1);

-- 插入页面区块配置数据
INSERT INTO drone_page_block (page_name, block_key, title, content_type, content_value, is_visible, sort) VALUES
('home', 'featured_products', '精选商品', 1, '[1001,1002,1003]', 1, 1),
('home', 'popular_categories', '热门分类', 2, '[1,2,3]', 1, 2),
('home', 'brand_story', '品牌故事', 3, '{"title":"我们的故事","content":"致力于为用户提供最好的无人机产品与服务"}', 1, 3);

-- 插入素材库数据
INSERT INTO drone_media_library (file_name, file_url, file_type, file_size, category, uploader_id) VALUES
('downloaded-image (3).png', '/images/downloaded-image (3).png', 1, 1649, 'product', 1),
('downloaded-image (2).png', '/images/downloaded-image (2).png', 1, 1067, 'product', 1),
('downloaded-image (1).png', '/images/downloaded-image (1).png', 1, 850, 'product', 1),
('downloaded-image.png', '/images/downloaded-image.png', 1, 926, 'product', 1),
('2021051521244130.jpg', '/images/2021051521244130.jpg', 1, 771, 'product', 1),
('74d1641c0bbb1a9c013f83a21101b878.jpg', '/images/74d1641c0bbb1a9c013f83a21101b878.jpg', 1, 125, 'product', 1),
('3751-hzxsvnn6932246.jpg', '/images/3751-hzxsvnn6932246.jpg', 1, 119, 'product', 1),
('LmrysSTAkK_small.jpg', '/images/LmrysSTAkK_small.jpg', 1, 90, 'product', 1),
('780.jpg', '/images/780.jpg', 1, 107, 'product', 1),
('4.jpg', '/images/4.jpg', 1, 57, 'product', 1),
('4316.jpg_wh860.jpg', '/images/4316.jpg_wh860.jpg', 1, 115, 'product', 1),
('q1.jpg', '/images/q1.jpg', 1, 17, 'product', 1),
('q2.jpg', '/images/q2.jpg', 1, 19, 'product', 1);