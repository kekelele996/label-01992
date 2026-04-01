-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 初始化测试数据

-- 插入测试用户
INSERT INTO `user` (`id`, `phone`, `nickname`, `avatar`, `role`, `family_id`) VALUES
(1, '13800000001', '爸爸', '', 1, 1),
(2, '13800000002', '妈妈', '', 0, 1),
(3, '13800000003', '小明', '', 0, 1)
ON DUPLICATE KEY UPDATE `phone` = VALUES(`phone`);

-- 插入测试家庭
INSERT INTO `family` (`id`, `name`, `owner_id`, `invite_code`) VALUES
(1, '温馨之家', 1, 'ABC123')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 插入测试菜品
INSERT INTO `dish` (`family_id`, `name`, `image`, `category`, `description`) VALUES
(1, '红烧肉', '', '荤菜', '肥而不腻，入口即化'),
(1, '清炒时蔬', '', '素菜', '新鲜时令蔬菜'),
(1, '番茄炒蛋', '', '家常菜', '酸甜可口'),
(1, '糖醋排骨', '', '荤菜', '酸甜适中'),
(1, '麻婆豆腐', '', '家常菜', '麻辣鲜香'),
(1, '蒜蓉西兰花', '', '素菜', '清淡健康'),
(1, '可乐鸡翅', '', '荤菜', '甜香软嫩'),
(1, '酸辣土豆丝', '', '素菜', '开胃下饭');

-- 插入测试心愿菜品
INSERT INTO `wish_dish` (`family_id`, `user_id`, `name`, `reason`, `status`) VALUES
(1, 2, '水煮鱼', '好久没吃了，想念那个味道', 0),
(1, 3, '炸鸡腿', '学校门口的炸鸡腿好好吃', 0);
