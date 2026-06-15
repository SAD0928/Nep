-- ===============================
-- 东软环保公众监督系统 - 数据库初始化脚本
-- 执行方式: mysql -u root -p < init.sql
-- 注意: 此脚本仅建表+网格区域。
--       用户账号和业务种子数据由 DataInitializer 启动时自动生成
-- ===============================

-- 删除并重建数据库
DROP DATABASE IF EXISTS nep_db;
CREATE DATABASE nep_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE nep_db;

-- ===============================
-- 1. 网格区域表 (全国34个省级行政区)
-- ===============================
CREATE TABLE grid_region (
                             id INT AUTO_INCREMENT PRIMARY KEY,
                             province VARCHAR(50) NOT NULL,
                             city VARCHAR(50) NOT NULL,
                             city_code VARCHAR(20),
                             is_capital TINYINT DEFAULT 0,
                             is_active TINYINT DEFAULT 1,
                             create_time DATETIME DEFAULT NOW()
);

-- 插入全国网格区域数据
INSERT INTO grid_region (province, city, is_capital) VALUES
-- 直辖市
('北京市','东城区',1),('北京市','西城区',0),('北京市','朝阳区',0),('北京市','丰台区',0),
('北京市','石景山区',0),('北京市','海淀区',0),('北京市','通州区',0),('北京市','大兴区',0),
('上海市','黄浦区',1),('上海市','徐汇区',0),('上海市','浦东新区',0),('上海市','静安区',0),
('上海市','杨浦区',0),('上海市','闵行区',0),('上海市','宝山区',0),('上海市','松江区',0),
('天津市','和平区',1),('天津市','河西区',0),('天津市','南开区',0),('天津市','滨海新区',0),
('天津市','东丽区',0),('天津市','西青区',0),('天津市','北辰区',0),
('重庆市','渝中区',1),('重庆市','江北区',0),('重庆市','沙坪坝区',0),('重庆市','渝北区',0),
('重庆市','南岸区',0),('重庆市','九龙坡区',0),('重庆市','巴南区',0),
-- 华北
('河北省','石家庄',1),('河北省','唐山',0),('河北省','保定',0),('河北省','邯郸',0),
('河北省','廊坊',0),('河北省','沧州',0),('河北省','邢台',0),('河北省','张家口',0),('河北省','承德',0),('河北省','秦皇岛',0),
('山西省','太原',1),('山西省','大同',0),('山西省','阳泉',0),('山西省','长治',0),
('山西省','晋城',0),('山西省','临汾',0),('山西省','运城',0),('山西省','吕梁',0),
('内蒙古自治区','呼和浩特',1),('内蒙古自治区','包头',0),('内蒙古自治区','鄂尔多斯',0),
('内蒙古自治区','赤峰',0),('内蒙古自治区','呼伦贝尔',0),('内蒙古自治区','乌兰察布',0),
-- 东北
('辽宁省','沈阳',1),('辽宁省','大连',0),('辽宁省','鞍山',0),('辽宁省','抚顺',0),
('辽宁省','本溪',0),('辽宁省','锦州',0),('辽宁省','营口',0),('辽宁省','丹东',0),('辽宁省','盘锦',0),('辽宁省','辽阳',0),
('吉林省','长春',1),('吉林省','吉林',0),('吉林省','四平',0),('吉林省','辽源',0),
('吉林省','通化',0),('吉林省','延边',0),('吉林省','松原',0),
('黑龙江省','哈尔滨',1),('黑龙江省','齐齐哈尔',0),('黑龙江省','大庆',0),
('黑龙江省','牡丹江',0),('黑龙江省','佳木斯',0),('黑龙江省','绥化',0),('黑龙江省','鸡西',0),
-- 华东
('江苏省','南京',1),('江苏省','苏州',0),('江苏省','无锡',0),('江苏省','常州',0),
('江苏省','南通',0),('江苏省','徐州',0),('江苏省','扬州',0),('江苏省','镇江',0),('江苏省','盐城',0),('江苏省','泰州',0),
('浙江省','杭州',1),('浙江省','宁波',0),('浙江省','温州',0),('浙江省','嘉兴',0),
('浙江省','湖州',0),('浙江省','绍兴',0),('浙江省','金华',0),('浙江省','台州',0),
('安徽省','合肥',1),('安徽省','芜湖',0),('安徽省','蚌埠',0),('安徽省','马鞍山',0),
('安徽省','安庆',0),('安徽省','滁州',0),('安徽省','阜阳',0),('安徽省','黄山',0),
('福建省','福州',1),('福建省','厦门',0),('福建省','泉州',0),('福建省','漳州',0),
('福建省','莆田',0),('福建省','龙岩',0),('福建省','三明',0),
('江西省','南昌',1),('江西省','九江',0),('江西省','景德镇',0),('江西省','赣州',0),
('江西省','宜春',0),('江西省','上饶',0),('江西省','吉安',0),
('山东省','济南',1),('山东省','青岛',0),('山东省','烟台',0),('山东省','潍坊',0),
('山东省','临沂',0),('山东省','淄博',0),('山东省','济宁',0),('山东省','泰安',0),('山东省','威海',0),('山东省','日照',0),
-- 华中
('河南省','郑州',1),('河南省','洛阳',0),('河南省','开封',0),('河南省','南阳',0),
('河南省','新乡',0),('河南省','安阳',0),('河南省','信阳',0),('河南省','商丘',0),('河南省','许昌',0),
('湖北省','武汉',1),('湖北省','宜昌',0),('湖北省','襄阳',0),('湖北省','荆州',0),
('湖北省','黄石',0),('湖北省','十堰',0),('湖北省','孝感',0),('湖北省','鄂州',0),
('湖南省','长沙',1),('湖南省','株洲',0),('湖南省','湘潭',0),('湖南省','衡阳',0),
('湖南省','岳阳',0),('湖南省','常德',0),('湖南省','郴州',0),('湖南省','张家界',0),
-- 华南
('广东省','广州',1),('广东省','深圳',0),('广东省','珠海',0),('广东省','佛山',0),
('广东省','东莞',0),('广东省','惠州',0),('广东省','中山',0),('广东省','汕头',0),('广东省','湛江',0),('广东省','江门',0),
('广西壮族自治区','南宁',1),('广西壮族自治区','柳州',0),('广西壮族自治区','桂林',0),
('广西壮族自治区','北海',0),('广西壮族自治区','梧州',0),('广西壮族自治区','玉林',0),
('海南省','海口',1),('海南省','三亚',0),('海南省','儋州',0),('海南省','琼海',0),('海南省','文昌',0),
-- 西南
('四川省','成都',1),('四川省','绵阳',0),('四川省','德阳',0),('四川省','宜宾',0),
('四川省','南充',0),('四川省','泸州',0),('四川省','乐山',0),('四川省','达州',0),('四川省','自贡',0),
('贵州省','贵阳',1),('贵州省','遵义',0),('贵州省','六盘水',0),('贵州省','安顺',0),
('贵州省','毕节',0),('贵州省','黔东南',0),
('云南省','昆明',1),('云南省','大理',0),('云南省','丽江',0),('云南省','曲靖',0),
('云南省','玉溪',0),('云南省','西双版纳',0),('云南省','红河',0),
('西藏自治区','拉萨',1),('西藏自治区','日喀则',0),('西藏自治区','林芝',0),('西藏自治区','昌都',0),
-- 西北
('陕西省','西安',1),('陕西省','咸阳',0),('陕西省','宝鸡',0),('陕西省','渭南',0),
('陕西省','延安',0),('陕西省','汉中',0),('陕西省','榆林',0),
('甘肃省','兰州',1),('甘肃省','天水',0),('甘肃省','酒泉',0),('甘肃省','张掖',0),
('甘肃省','庆阳',0),('甘肃省','武威',0),
('青海省','西宁',1),('青海省','海东',0),('青海省','海西',0),('青海省','玉树',0),
('宁夏回族自治区','银川',1),('宁夏回族自治区','石嘴山',0),('宁夏回族自治区','吴忠',0),('宁夏回族自治区','固原',0),
('新疆维吾尔自治区','乌鲁木齐',1),('新疆维吾尔自治区','克拉玛依',0),
('新疆维吾尔自治区','喀什',0),('新疆维吾尔自治区','伊犁',0),('新疆维吾尔自治区','昌吉',0),('新疆维吾尔自治区','阿克苏',0),
-- 特别行政区
('台湾省','台北',1),('台湾省','高雄',0),('台湾省','台中',0),('台湾省','台南',0),('台湾省','新北',0),
('香港特别行政区','中西区',1),('香港特别行政区','东区',0),('香港特别行政区','九龙城区',0),
('香港特别行政区','观塘区',0),('香港特别行政区','沙田区',0),
('澳门特别行政区','花地玛堂区',1),('澳门特别行政区','圣安多尼堂区',0),('澳门特别行政区','路氹填海区',0);

-- ===============================
-- 2-7. 业务表 (用户账号+数据由 DataInitializer 启动时自动生成)
-- ===============================

-- 公众监督员表
CREATE TABLE neps_user (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           phone VARCHAR(20) UNIQUE NOT NULL,
                           password VARCHAR(255) NOT NULL,
                           real_name VARCHAR(50) NOT NULL,
                           age INT,
                           gender TINYINT,
                           grid_id INT,
                           address_detail VARCHAR(255),
                           status TINYINT DEFAULT 1,
                           create_time DATETIME DEFAULT NOW(),
                           FOREIGN KEY (grid_id) REFERENCES grid_region(id)
);

-- 网格员表（由HR系统管理，不能自行注册）
CREATE TABLE nepg_user (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           employee_code VARCHAR(50) UNIQUE NOT NULL,
                           password VARCHAR(255) NOT NULL,
                           real_name VARCHAR(50) NOT NULL,
                           phone VARCHAR(20),
                           grid_id INT,
                           is_working TINYINT DEFAULT 1,
                           status TINYINT DEFAULT 1,
                           create_time DATETIME DEFAULT NOW(),
                           FOREIGN KEY (grid_id) REFERENCES grid_region(id)
);

-- 系统管理员表
CREATE TABLE nepm_user (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           employee_code VARCHAR(50) UNIQUE NOT NULL,
                           password VARCHAR(255) NOT NULL,
                           real_name VARCHAR(50) NOT NULL,
                           status TINYINT DEFAULT 1,
                           create_time DATETIME DEFAULT NOW()
);

-- 监督报告表
CREATE TABLE supervision_report (
                                    id INT AUTO_INCREMENT PRIMARY KEY,
                                    user_id INT NOT NULL,
                                    grid_id INT,
                                    address_detail VARCHAR(255),
                                    visual_status TINYINT,
                                    smell_status TINYINT,
                                    body_status TINYINT,
                                    surrounding VARCHAR(255),
                                    estimated_level TINYINT NOT NULL,
                                    description TEXT,
                                    status TINYINT DEFAULT 0,
                                    create_time DATETIME DEFAULT NOW(),
                                    FOREIGN KEY (user_id) REFERENCES neps_user(id),
                                    FOREIGN KEY (grid_id) REFERENCES grid_region(id)
);

-- 任务指派表
CREATE TABLE task_assignment (
                                 id INT AUTO_INCREMENT PRIMARY KEY,
                                 report_id INT UNIQUE NOT NULL,
                                 grid_user_id INT NOT NULL,
                                 assign_type TINYINT,
                                 assign_by INT,
                                 assign_time DATETIME DEFAULT NOW(),
                                 FOREIGN KEY (report_id) REFERENCES supervision_report(id),
                                 FOREIGN KEY (grid_user_id) REFERENCES nepg_user(id),
                                 FOREIGN KEY (assign_by) REFERENCES nepm_user(id)
);

-- 实测AQI数据表
CREATE TABLE aqi_measurement (
                                 id INT AUTO_INCREMENT PRIMARY KEY,
                                 assignment_id INT UNIQUE NOT NULL,
                                 grid_user_id INT NOT NULL,
                                 pm25_level TINYINT NOT NULL,
                                 so2_level TINYINT NOT NULL,
                                 co_level TINYINT NOT NULL,
                                 aqi_level TINYINT NOT NULL,
                                 remark TEXT,
                                 measure_time DATETIME DEFAULT NOW(),
                                 create_time DATETIME DEFAULT NOW(),
                                 FOREIGN KEY (assignment_id) REFERENCES task_assignment(id),
                                 FOREIGN KEY (grid_user_id) REFERENCES nepg_user(id)
);

-- 测试账号（密码由 DataInitializer 启动时自动创建/重置，使用 BCrypt 加密）:
-- 管理端: ADMIN001 / admin123
-- 网格员: GRID001~035 / grid123（34个省级行政区各至少1名）
-- 公众监督员: 13900000001~13900000010 / test123