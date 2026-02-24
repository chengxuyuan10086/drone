DROP TABLE IF EXISTS drone_attribute;
CREATE TABLE drone_attribute
(
    id                 bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '数据id',
    template_id        bigint(20) unsigned DEFAULT NULL COMMENT '所属属性模版id',
    name               varchar(50)         DEFAULT NULL COMMENT '属性名称',
    description        varchar(255)        DEFAULT NULL COMMENT '属性简介（某些属性名称可能相同，通过简介补充描述）',
    type               tinyint(3) unsigned DEFAULT NULL COMMENT '属性类型，1=销售属性，0=非销售属性',
    input_type         tinyint(3) unsigned DEFAULT NULL COMMENT '输入类型，0=手动录入，1=单选，2=多选，3=单选（下拉列表），4=多选（下拉列表）',
    value_list         varchar(255)        DEFAULT NULL COMMENT '备选值列表',
    unit               varchar(50)         DEFAULT NULL COMMENT '计量单位',
    sort               tinyint(3) unsigned DEFAULT NULL COMMENT '排序序号',
    is_allow_customize tinyint(3) unsigned DEFAULT NULL COMMENT '是否允许自定义，1=允许，0=禁止',
    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) DEFAULT CHARSET = utf8mb4 COMMENT ='属性';


DROP TABLE IF EXISTS product_category;
CREATE TABLE product_category
(
    id           bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '数据id',
    name         varchar(50)         DEFAULT NULL COMMENT '类别名称',
    parent_id    bigint(20) unsigned DEFAULT NULL COMMENT '父级类别id，如果无父级，则为0',
    depth        tinyint(3) unsigned DEFAULT NULL COMMENT '深度，最顶级类别的深度为1，次级为2，以此类推',
    keywords     varchar(255)        DEFAULT NULL COMMENT '关键词列表，各关键词使用英文的逗号分隔',
    sort         tinyint(3) unsigned DEFAULT NULL COMMENT '排序序号',
    icon         varchar(255)        DEFAULT NULL COMMENT '图标图片的URL',
    enable       tinyint(3) unsigned DEFAULT NULL COMMENT '是否启用，1=启用，0=未启用',
    is_parent    tinyint(3) unsigned DEFAULT NULL COMMENT '是否为父级（是否包含子级），1=是父级，0=不是父级',
    is_display   tinyint(3) unsigned DEFAULT NULL COMMENT '是否显示在导航栏中，1=启用，0=未启用',
    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) DEFAULT CHARSET = utf8mb4 COMMENT ='类别';

DROP TABLE IF EXISTS drone_attribute_template;
CREATE TABLE drone_attribute_template
(
    id           bigint(20) NOT NULL AUTO_INCREMENT COMMENT '数据id',
    name         varchar(50)         DEFAULT NULL COMMENT '属性模版名称',
    pinyin       varchar(50)         DEFAULT NULL COMMENT '属性模版名称的拼音',
    keywords     varchar(255)        DEFAULT NULL COMMENT '关键词列表，各关键词使用英文的逗号分隔',
    sort         tinyint(3) DEFAULT NULL COMMENT '排序序号',
    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '数据创建时间',
    update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据更新时间',
    PRIMARY KEY (id)
) DEFAULT CHARSET = utf8mb4 COMMENT ='属性模版';

DROP TABLE IF EXISTS drone_spu;
CREATE TABLE drone_spu
(
    id                     bigint(20) unsigned NOT NULL COMMENT '数据id',
    name                   varchar(50)         DEFAULT NULL COMMENT 'SPU名称',
    type_number            varchar(50)         DEFAULT NULL COMMENT 'SPU编号',
    title                  varchar(255)        DEFAULT NULL COMMENT '标题',
    description            varchar(255)        DEFAULT NULL COMMENT 'SPU简介',
    list_price             decimal(10, 2)      DEFAULT NULL COMMENT '价格（显示在列表中）',
    stock                  int(10) unsigned    DEFAULT NULL COMMENT '当前库存（冗余）',
    stock_threshold        int(10) unsigned    DEFAULT NULL COMMENT '库存预警阈值（冗余）',
    unit                   varchar(50)         DEFAULT NULL COMMENT '计件单位',
    brand_id               bigint(20) unsigned DEFAULT NULL COMMENT '品牌id',
    brand_name             varchar(50)         DEFAULT NULL COMMENT '品牌名称（冗余）',
    category_id            bigint(20) unsigned DEFAULT NULL COMMENT '类别id',
    category_name          varchar(50)         DEFAULT NULL COMMENT '类别名称（冗余）',
    attribute_template_id  bigint(20) unsigned DEFAULT NULL COMMENT '属性模版id',
    album_id               bigint(20) unsigned DEFAULT NULL COMMENT '相册id',
    pictures               varchar(1000)       DEFAULT NULL COMMENT '组图URLs，使用JSON数组表示',
    video_url              varchar(255)        DEFAULT NULL COMMENT '商品详情视频URL',
    keywords               varchar(255)        DEFAULT NULL COMMENT '关键词列表，各关键词使用英文的逗号分隔',
    tags                   varchar(255)        DEFAULT NULL COMMENT '标签列表，各标签使用英文的逗号分隔，原则上最多3个',
    sales                  int(10) unsigned    DEFAULT NULL COMMENT '销量（冗余）',
    comment_count          int(10) unsigned    DEFAULT NULL COMMENT '买家评论数量总和（冗余）',
    positive_comment_count int(10) unsigned    DEFAULT NULL COMMENT '买家好评数量总和（冗余）',
    sort                   tinyint(3) unsigned DEFAULT NULL COMMENT '排序序号',
    is_deleted             tinyint(3) unsigned DEFAULT NULL COMMENT '是否标记为删除，1=已删除，0=未删除',
    is_published           tinyint(3) unsigned DEFAULT NULL COMMENT '是否上架（发布），1=已上架，0=未上架（下架）',
    is_new_arrival         tinyint(3) unsigned DEFAULT NULL COMMENT '是否新品，1=新品，0=非新品',
    is_recommend           tinyint(3) unsigned DEFAULT NULL COMMENT '是否推荐，1=推荐，0=不推荐',
    is_checked             tinyint(3) unsigned DEFAULT NULL COMMENT '是否已审核，1=已审核，0=未审核',
    auditor                varchar(50)         DEFAULT NULL COMMENT '审核人（冗余）',
    audit_time              datetime            DEFAULT NULL COMMENT '审核通过时间（冗余）',
    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '数据创建时间',
    update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据更新时间',
    PRIMARY KEY (id)
) DEFAULT CHARSET = utf8mb4 COMMENT ='SPU（Standard Product Unit）';

DROP TABLE IF EXISTS drone_sku;
CREATE TABLE drone_sku
(
    id                     bigint(20) unsigned NOT NULL COMMENT '数据id',
    spu_id                 bigint(20) unsigned DEFAULT NULL COMMENT 'SPU id',
    title                  varchar(255)        DEFAULT NULL COMMENT '标题',
    bar_code               varchar(255)        DEFAULT NULL COMMENT '条型码',
    attribute_template_id  bigint(20) unsigned DEFAULT NULL COMMENT '属性模版id',
    specifications         varchar(2500)       DEFAULT NULL COMMENT '全部属性，使用JSON格式表示',
    album_id               bigint(20) unsigned DEFAULT NULL COMMENT '相册id',
    pictures               varchar(1000)       DEFAULT NULL COMMENT '组图URLs，使用JSON格式表示',
    video_url              varchar(255)        DEFAULT NULL COMMENT '商品详情视频URL',
    price                  decimal(10, 2)      DEFAULT NULL COMMENT '单价',
    stock                  int(10) unsigned    DEFAULT NULL COMMENT '当前库存',
    stock_threshold        int(10) unsigned    DEFAULT NULL COMMENT '库存预警阈值',
    sales                  int(10) unsigned    DEFAULT NULL COMMENT '销量（冗余）',
    comment_count          int(10) unsigned    DEFAULT NULL COMMENT '买家评论数量总和（冗余）',
    positive_comment_count int(10) unsigned    DEFAULT NULL COMMENT '买家好评数量总和（冗余）',
    sort                   tinyint(3) unsigned DEFAULT NULL COMMENT '排序序号',
    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '数据创建时间',
    update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据更新时间',
    PRIMARY KEY (id)
) DEFAULT CHARSET = utf8mb4 COMMENT ='SKU（Stock Keeping Unit）';


DROP TABLE IF EXISTS drone_user;
CREATE TABLE drone_user
(
    id           bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '用户id',
    name         varchar(50)         DEFAULT NULL COMMENT '用户名',
    password     varchar(255)         DEFAULT NULL COMMENT '密码',
    gender       int          DEFAULT NULL COMMENT '性别(0:男,1:女)',
    birthday     datetime                 DEFAULT NULL COMMENT '生日',
    phone        varchar(20)                 DEFAULT NULL COMMENT '手机号',
    email        varchar(100)         DEFAULT NULL COMMENT '邮箱',
    create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) DEFAULT CHARSET = utf8mb4 COMMENT ='用户';

DROP TABLE IF EXISTS drone_order;
CREATE TABLE drone_order (
                             id bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
                             order_no varchar(32) NOT NULL COMMENT '订单编号',
                             user_id bigint NOT NULL COMMENT '用户ID',
                             total_amount decimal(10,2) NOT NULL COMMENT '订单总金额',
                             payment_amount decimal(10,2) NOT NULL COMMENT '实付金额',
                             discount_amount decimal(10,2) DEFAULT '0.00' COMMENT '优惠金额',
                             shipping_fee decimal(10,2) DEFAULT '0.00' COMMENT '运费',
                             payment_type tinyint DEFAULT NULL COMMENT '支付方式(1:支付宝 2:微信 3:银联)',
                             status tinyint NOT NULL COMMENT '订单状态(0:待支付 1:已支付待发货 2:已发货 3:已完成 4:已取消 5:已退款)',
                             shipping_address varchar(255) NOT NULL COMMENT '收货地址',
                             consignee varchar(50) NOT NULL COMMENT '收货人',
                             phone varchar(20) NOT NULL COMMENT '联系电话',
                             note varchar(500) DEFAULT NULL COMMENT '订单备注',
                             payment_time datetime DEFAULT NULL COMMENT '支付时间',
                             shipping_time datetime DEFAULT NULL COMMENT '发货时间',
                             complete_time datetime DEFAULT NULL COMMENT '完成时间',
                             create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             PRIMARY KEY (id),
                             UNIQUE KEY idx_order_no (order_no),
                             KEY idx_user_id (user_id),
                             KEY idx_create_time (create_time)
) DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

DROP TABLE IF EXISTS drone_order_item;
CREATE TABLE drone_order_item (
                                  id bigint NOT NULL AUTO_INCREMENT COMMENT '订单明细ID',
                                  order_id bigint NOT NULL COMMENT '订单ID',
                                  order_no varchar(32) NOT NULL COMMENT '订单编号',
                                  product_id bigint NOT NULL COMMENT '产品ID',
                                  product_name varchar(100) NOT NULL COMMENT '产品名称',
                                  product_image varchar(255) DEFAULT NULL COMMENT '产品图片',
                                  product_type tinyint NOT NULL COMMENT '产品类型(1:无人机 2:配件)',
                                  product_spec varchar(255) DEFAULT NULL COMMENT '规格属性(JSON格式)',
                                  price decimal(10,2) NOT NULL COMMENT '单价',
                                  quantity int NOT NULL COMMENT '购买数量',
                                  total_price decimal(10,2) NOT NULL COMMENT '总价',
                                  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (id),
                                  KEY idx_order_id (order_id),
                                  KEY idx_order_no (order_no),
                                  KEY idx_product_id (product_id)
) DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

DROP TABLE IF EXISTS drone_payment;
CREATE TABLE drone_payment (
                               id bigint NOT NULL AUTO_INCREMENT COMMENT '支付ID',
                               order_id bigint NOT NULL COMMENT '订单ID',
                               order_no varchar(32) NOT NULL COMMENT '订单编号',
                               user_id bigint NOT NULL COMMENT '用户ID',
                               payment_type tinyint NOT NULL COMMENT '支付方式(1:支付宝 2:微信 3:银联)',
                               transaction_id varchar(64) DEFAULT NULL COMMENT '第三方交易号',
                               payment_amount decimal(10,2) NOT NULL COMMENT '支付金额',
                               payment_status tinyint NOT NULL COMMENT '支付状态(0:未支付 1:支付成功 2:支付失败 3:已退款)',
                               payment_time datetime DEFAULT NULL COMMENT '支付时间',
                               callback_content text DEFAULT NULL COMMENT '回调内容',
                               callback_time datetime DEFAULT NULL COMMENT '回调时间',
                               create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               PRIMARY KEY (id),
                               UNIQUE KEY idx_order_id (order_id),
                               KEY idx_order_no (order_no),
                               KEY idx_transaction_id (transaction_id)
) DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

DROP TABLE IF EXISTS drone_comment;
CREATE TABLE drone_comment (
                               id bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
                               order_id bigint NOT NULL COMMENT '订单ID',
                               order_no varchar(32) NOT NULL COMMENT '订单编号',
                               user_id bigint NOT NULL COMMENT '用户ID',
                               product_id bigint NOT NULL COMMENT '产品ID',
                               product_type tinyint NOT NULL COMMENT '产品类型(1:无人机 2:配件)',
                               product_name varchar(100) NOT NULL COMMENT '产品名称',
                               rating tinyint NOT NULL COMMENT '评分(1-5)',
                               content text DEFAULT NULL COMMENT '评价内容',
                               pictures varchar(1000) DEFAULT NULL COMMENT '评价图片(多张图片URL,逗号分隔)',
                               is_anonymous tinyint DEFAULT '0' COMMENT '是否匿名(0:否 1:是)',
                               status tinyint DEFAULT '1' COMMENT '状态(0:待审核 1:已发布 2:已屏蔽)',
                               reply_content text DEFAULT NULL COMMENT '商家回复内容',
                               reply_time datetime DEFAULT NULL COMMENT '商家回复时间',
                               create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               PRIMARY KEY (id),
                               KEY idx_order_id (order_id),
                               KEY idx_product_id (product_id),
                               KEY idx_user_id (user_id),
                               KEY idx_create_time (create_time)
) DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

DROP TABLE IF EXISTS drone_brand;
CREATE TABLE drone_brand (
                             id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '品牌ID',
                             name varchar(50) NOT NULL COMMENT '品牌名称',
                             english_name varchar(100) DEFAULT NULL COMMENT '品牌英文名',
                             logo varchar(255) DEFAULT NULL COMMENT '品牌Logo URL',
                             description text DEFAULT NULL COMMENT '品牌描述',
                             website varchar(255) DEFAULT NULL COMMENT '品牌官网',
                             sort tinyint(3) unsigned DEFAULT 0 COMMENT '排序序号',
                             is_enabled tinyint(1) unsigned DEFAULT 1 COMMENT '是否启用(1:启用 0:禁用)',
                             create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             PRIMARY KEY (id),
                             UNIQUE KEY uk_name (name)
) DEFAULT CHARSET=utf8mb4 COMMENT='品牌表';

DROP TABLE IF EXISTS drone_address;
CREATE TABLE drone_address (
                               id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '地址ID',
                               user_id bigint(20) unsigned NOT NULL COMMENT '用户ID',
                               receiver_name varchar(50) NOT NULL COMMENT '收货人姓名',
                               receiver_phone varchar(20) NOT NULL COMMENT '收货人电话',
                               province varchar(50) NOT NULL COMMENT '省',
                               city varchar(50) NOT NULL COMMENT '市',
                               district varchar(50) NOT NULL COMMENT '区/县',
                               detail_address varchar(255) NOT NULL COMMENT '详细地址',
                               postal_code varchar(20) DEFAULT NULL COMMENT '邮政编码',
                               is_default tinyint(1) unsigned DEFAULT 0 COMMENT '是否默认地址(1:是 0:否)',
                               create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                               update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                               PRIMARY KEY (id),
                               KEY idx_user_id (user_id)
) DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

DROP TABLE IF EXISTS drone_audit;
CREATE TABLE drone_audit (
                             id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '审核ID',
                             business_id bigint(20) unsigned NOT NULL COMMENT '业务ID',
                             business_type tinyint(3) unsigned NOT NULL COMMENT '业务类型(1:SPU 2:评论 3:其他)',
                             status tinyint(3) unsigned NOT NULL COMMENT '审核状态(0:待审核 1:已通过 2:已拒绝)',
                             content text DEFAULT NULL COMMENT '审核内容(JSON格式)',
                             remark varchar(500) DEFAULT NULL COMMENT '审核备注',
                             auditor varchar(50) DEFAULT NULL COMMENT '审核人',
                             audit_time datetime DEFAULT NULL COMMENT '审核时间',
                             create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             PRIMARY KEY (id),
                             KEY idx_business (business_id, business_type),
                             KEY idx_status (status)
) DEFAULT CHARSET=utf8mb4 COMMENT='审核记录表';


DROP TABLE IF EXISTS drone_cart;
CREATE TABLE drone_cart (
                            id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
                            user_id bigint(20) unsigned NOT NULL COMMENT '用户ID',
                            sku_id bigint(20) unsigned NOT NULL COMMENT 'SKU ID',
                            quantity int(10) unsigned NOT NULL DEFAULT 1 COMMENT '商品数量',
                            selected tinyint(1) unsigned DEFAULT 1 COMMENT '是否选中(1:是 0:否)',
                            create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                            update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                            PRIMARY KEY (id),
                            UNIQUE KEY uk_user_sku (user_id, sku_id) COMMENT '用户和SKU唯一索引',
                            KEY idx_user_id (user_id)
) DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

DROP TABLE IF EXISTS drone_coupon;
CREATE TABLE drone_coupon (
                              id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
                              name varchar(100) NOT NULL COMMENT '优惠券名称',
                              type tinyint(3) unsigned NOT NULL COMMENT '类型(1:满减 2:折扣 3:无门槛)',
                              amount decimal(10,2) NOT NULL COMMENT '优惠金额/折扣率',
                              min_amount decimal(10,2) DEFAULT NULL COMMENT '最低消费金额(仅满减券需要)',
                              start_time datetime NOT NULL COMMENT '有效期开始时间',
                              end_time datetime NOT NULL COMMENT '有效期结束时间',
                              total_count int(10) unsigned NOT NULL COMMENT '发放总量',
                              remaining_count int(10) unsigned NOT NULL COMMENT '剩余数量',
                              status tinyint(3) unsigned DEFAULT 1 COMMENT '状态(1:未开始 2:进行中 3:已结束)',
                              create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                              PRIMARY KEY (id)
) DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

DROP TABLE IF EXISTS drone_user_coupon;
CREATE TABLE drone_user_coupon (
                                   id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '关联ID',
                                   user_id bigint(20) unsigned NOT NULL COMMENT '用户ID',
                                   coupon_id bigint(20) unsigned NOT NULL COMMENT '优惠券ID',
                                   status tinyint(3) unsigned DEFAULT 0 COMMENT '状态(0:未使用 1:已使用 2:已过期)',
                                   order_id bigint(20) unsigned DEFAULT NULL COMMENT '使用的订单ID',
                                   use_time datetime DEFAULT NULL COMMENT '使用时间',
                                   create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
                                   update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                   PRIMARY KEY (id),
                                   KEY idx_user_id (user_id),
                                   KEY idx_coupon_id (coupon_id)
) DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券关联表';


DROP TABLE IF EXISTS drone_shipping;
CREATE TABLE drone_shipping (
                                id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '物流ID',
                                order_id bigint(20) unsigned NOT NULL COMMENT '订单ID',
                                shipping_company varchar(50) NOT NULL COMMENT '物流公司',
                                shipping_no varchar(50) NOT NULL COMMENT '物流单号',
                                shipping_status tinyint(3) unsigned DEFAULT 0 COMMENT '物流状态(0:待发货 1:已发货 2:运输中 3:已签收)',
                                shipping_time datetime DEFAULT NULL COMMENT '发货时间',
                                receive_time datetime DEFAULT NULL COMMENT '签收时间',
                                tracking_info text DEFAULT NULL COMMENT '物流跟踪信息(JSON格式)',
                                create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                PRIMARY KEY (id),
                                UNIQUE KEY uk_order_id (order_id),
                                KEY idx_shipping_no (shipping_no)
) DEFAULT CHARSET=utf8mb4 COMMENT='物流信息表';


DROP TABLE IF EXISTS drone_favorite;
CREATE TABLE drone_favorite (
                                id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
                                user_id bigint(20) unsigned NOT NULL COMMENT '用户ID',
                                spu_id bigint(20) unsigned NOT NULL COMMENT 'SPU ID',
                                create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                PRIMARY KEY (id),
                                UNIQUE KEY uk_user_spu (user_id, spu_id) COMMENT '用户和商品唯一索引',
                                KEY idx_user_id (user_id)
) DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';


DROP TABLE IF EXISTS drone_stock_log;
CREATE TABLE drone_stock_log (
                                 id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '日志ID',
                                 sku_id bigint(20) unsigned NOT NULL COMMENT 'SKU ID',
                                 change_amount int(11) NOT NULL COMMENT '库存变动数量(正:增加 负:减少)',
                                 current_stock int(10) unsigned NOT NULL COMMENT '变动后库存',
                                 operation_type tinyint(3) unsigned NOT NULL COMMENT '操作类型(1:订单扣减 2:手动调整 3:退货入库)',
                                 order_id bigint(20) unsigned DEFAULT NULL COMMENT '关联订单ID',
                                 operator varchar(50) DEFAULT NULL COMMENT '操作人',
                                 remark varchar(255) DEFAULT NULL COMMENT '备注',
                                 create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                 PRIMARY KEY (id),
                                 KEY idx_sku_id (sku_id),
                                 KEY idx_create_time (create_time)
) DEFAULT CHARSET=utf8mb4 COMMENT='库存操作日志表';

DROP TABLE IF EXISTS drone_banner;
CREATE TABLE drone_banner (
                              id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
                              title varchar(100) DEFAULT NULL COMMENT '标题',
                              image_url varchar(255) NOT NULL COMMENT '图片URL',
                              video_url varchar(255) DEFAULT NULL COMMENT '视频URL（可选）',
                              link_type tinyint(3) unsigned NOT NULL COMMENT '链接类型(1:商品 2:分类 3:自定义URL)',
                              link_value varchar(255) NOT NULL COMMENT '链接值（商品ID/分类ID/URL）',
                              sort tinyint(3) unsigned DEFAULT 0 COMMENT '排序序号',
                              is_active tinyint(1) unsigned DEFAULT 1 COMMENT '是否启用(1:是 0:否)',
                              start_time datetime DEFAULT NULL COMMENT '展示开始时间',
                              end_time datetime DEFAULT NULL COMMENT '展示结束时间',
                              create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                              update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                              PRIMARY KEY (id),
                              KEY idx_sort (sort),
                              KEY idx_active (is_active)
) DEFAULT CHARSET=utf8mb4 COMMENT='首页轮播图表';


DROP TABLE IF EXISTS drone_video;
CREATE TABLE drone_video (
                             id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '视频ID',
                             title varchar(100) NOT NULL COMMENT '视频标题',
                             cover_url varchar(255) DEFAULT NULL COMMENT '封面图URL',
                             video_url varchar(255) NOT NULL COMMENT '视频文件URL',
                             duration int(10) unsigned DEFAULT NULL COMMENT '视频时长（秒）',
                             description text DEFAULT NULL COMMENT '视频描述',
                             link_type tinyint(3) unsigned DEFAULT NULL COMMENT '关联类型(1:商品 2:无链接)',
                             link_value varchar(255) DEFAULT NULL COMMENT '关联值',
                             is_recommend tinyint(1) unsigned DEFAULT 0 COMMENT '是否推荐(1:是 0:否)',
                             sort tinyint(3) unsigned DEFAULT 0 COMMENT '排序序号',
                             view_count int(10) unsigned DEFAULT 0 COMMENT '播放次数',
                             create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             PRIMARY KEY (id),
                             KEY idx_recommend (is_recommend),
                             KEY idx_sort (sort)
) DEFAULT CHARSET=utf8mb4 COMMENT='视频内容表';


DROP TABLE IF EXISTS drone_advertisement;
CREATE TABLE drone_advertisement (
                                     id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '广告ID',
                                     name varchar(50) NOT NULL COMMENT '广告位名称',
                                     position varchar(50) NOT NULL COMMENT '页面位置标识（如：home_top）',
                                     content_type tinyint(3) unsigned NOT NULL COMMENT '内容类型(1:图片 2:视频 3:HTML)',
                                     content_url varchar(255) DEFAULT NULL COMMENT '内容URL',
                                     html_content text DEFAULT NULL COMMENT 'HTML内容',
                                     link_target varchar(255) DEFAULT NULL COMMENT '跳转目标',
                                     is_active tinyint(1) unsigned DEFAULT 1 COMMENT '是否启用',
                                     start_time datetime DEFAULT NULL COMMENT '开始展示时间',
                                     end_time datetime DEFAULT NULL COMMENT '结束展示时间',
                                     sort tinyint(3) unsigned DEFAULT 0 COMMENT '排序',
                                     create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                     update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                     PRIMARY KEY (id),
                                     UNIQUE KEY uk_position (position, sort) COMMENT '位置和排序唯一索引',
                                     KEY idx_active_time (is_active, start_time, end_time)
) DEFAULT CHARSET=utf8mb4 COMMENT='广告位表';

DROP TABLE IF EXISTS drone_page_block;
CREATE TABLE drone_page_block (
                                  id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '区块ID',
                                  page_name varchar(50) NOT NULL COMMENT '页面名称（如：home）',
                                  block_key varchar(50) NOT NULL COMMENT '区块标识（如：recommend）',
                                  title varchar(100) DEFAULT NULL COMMENT '区块标题',
                                  content_type tinyint(3) unsigned NOT NULL COMMENT '内容类型(1:商品列表 2:分类 3:自定义)',
                                  content_value text DEFAULT NULL COMMENT '内容配置（JSON格式）',
                                  is_visible tinyint(1) unsigned DEFAULT 1 COMMENT '是否显示',
                                  sort tinyint(3) unsigned DEFAULT 0 COMMENT '排序',
                                  create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                  update_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                  PRIMARY KEY (id),
                                  UNIQUE KEY uk_page_block (page_name, block_key) COMMENT '页面和区块唯一索引'
) DEFAULT CHARSET=utf8mb4 COMMENT='页面区块配置表';

DROP TABLE IF EXISTS drone_media_library;
CREATE TABLE drone_media_library (
                                     id bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '素材ID',
                                     file_name varchar(255) NOT NULL COMMENT '文件名称',
                                     file_url varchar(255) NOT NULL COMMENT '文件URL',
                                     file_type tinyint(3) unsigned NOT NULL COMMENT '文件类型(1:图片 2:视频 3:文档)',
                                     file_size int(10) unsigned DEFAULT NULL COMMENT '文件大小（KB）',
                                     category varchar(50) DEFAULT NULL COMMENT '分类（如：banner/product）',
                                     uploader_id bigint(20) unsigned DEFAULT NULL COMMENT '上传人ID',
                                     create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
                                     PRIMARY KEY (id),
                                     KEY idx_category (category),
                                     KEY idx_file_type (file_type)
) DEFAULT CHARSET=utf8mb4 COMMENT='素材库表';

