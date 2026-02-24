-- 使用营销数据库
USE drone_marketing;

-- 广告位表示例数据
INSERT INTO drone_advertisement (id, name, position, content_type, content_url, link_target, is_active, start_time, end_time, sort, create_time, update_time) VALUES
(1, '首页顶部广告', 'home_top', 1, '/images/ad1.jpg', 'https://www.example.com', 1, NOW(), DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, NOW(), NOW()),
(2, '商品列表页广告', 'product_list', 1, '/images/ad2.jpg', 'https://www.example.com/sale', 1, NOW(), DATE_ADD(NOW(), INTERVAL 1 YEAR), 1, NOW(), NOW());

-- 首页轮播图表示例数据
INSERT INTO drone_banner (id, title, image_url, link_type, link_value, sort, is_active, start_time, end_time, create_time, update_time) VALUES
(1, '新年特惠', '/images/banner1.jpg', 3, 'https://www.example.com/sale', 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 1 MONTH), NOW(), NOW()),
(2, '新品上市', '/images/banner2.jpg', 1, '1', 2, 1, NOW(), DATE_ADD(NOW(), INTERVAL 1 MONTH), NOW(), NOW());

-- 优惠券表示例数据
INSERT INTO drone_coupon (id, name, type, amount, min_amount, start_time, end_time, total_count, remaining_count, status, create_time, update_time) VALUES
(1, '满100减10元优惠券', 1, 10.00, 100.00, NOW(), DATE_ADD(NOW(), INTERVAL 1 YEAR), 1000, 1000, 2, NOW(), NOW()),
(2, '九折优惠券', 2, 0.9, NULL, NOW(), DATE_ADD(NOW(), INTERVAL 1 YEAR), 500, 500, 2, NOW(), NOW()),
(3, '无门槛5元优惠券', 1, 5.00, NULL, NOW(), DATE_ADD(NOW(), INTERVAL 1 YEAR), 2000, 2000, 2, NOW(), NOW());

-- 视频内容表示例数据
INSERT INTO drone_video (id, title, cover_url, video_url, duration, description, link_type, link_value, is_recommend, sort, view_count, create_time, update_time) VALUES
(1, '新品介绍视频', '/images/video_cover1.jpg', '/videos/product1.mp4', 120, '全新无人机产品介绍', 1, '1', 1, 1, 0, NOW(), NOW()),
(2, '使用教程视频', '/images/video_cover2.jpg', '/videos/tutorial1.mp4', 300, '无人机使用教程', 2, NULL, 1, 2, 0, NOW(), NOW());

-- 页面区块配置表示例数据
INSERT INTO drone_page_block (id, page_name, block_key, title, content_type, content_value, is_visible, sort, create_time, update_time) VALUES
(1, 'home', 'recommend_products', '推荐商品', 1, '[1,2,3,4]', 1, 1, NOW(), NOW()),
(2, 'home', 'hot_products', '热门商品', 1, '[5,6,7,8]', 1, 2, NOW(), NOW());