-- 02-categories.sql：初始化物品分类
USE findit_db;

INSERT INTO item_category (id, name, icon, color, sort_order, status) VALUES
    (1, '证件卡类', 'IdCard', '#6C8EF5', 10, 1),
    (2, '电子产品', 'Laptop', '#7568E8', 20, 1),
    (3, '书籍资料', 'BookOpen', '#E5A45B', 30, 1),
    (4, '钥匙', 'KeyRound', '#8B7CF6', 40, 1),
    (5, '钱包/卡包', 'WalletCards', '#EC7FA9', 50, 1),
    (6, '雨具', 'Umbrella', '#5FAFC4', 60, 1),
    (7, '衣物饰品', 'Shirt', '#E49A9A', 70, 1),
    (8, '运动器材', 'Dumbbell', '#65B89A', 80, 1),
    (9, '其他', 'Package', '#9A9EB3', 90, 1)
ON DUPLICATE KEY UPDATE
    icon = VALUES(icon),
    color = VALUES(color),
    sort_order = VALUES(sort_order);
