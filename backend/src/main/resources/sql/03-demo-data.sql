-- 03-demo-data.sql：课程验收演示数据
-- 演示密码统一为 123456（BCrypt 存储）。管理员：admin / 123456
-- 该脚本仅用于本地课程演示，部署前必须修改管理员密码。
USE findit_db;

INSERT INTO sys_user
    (id, username, email, password_hash, nickname, avatar, contact, role, status, created_at)
VALUES
    (1, 'admin', 'admin@findit.edu.cn', '$2a$10$yrBrVNcnhMx9dOoyPjw60uFihb2T6ZlIRvLJLalmeS6jS6KTlLPfy', '平台管理员', NULL, 'admin@findit.edu.cn', 'ADMIN', 1, DATE_SUB(NOW(), INTERVAL 90 DAY)),
    (2, 'xiaoman', 'xiaoman@findit.edu.cn', '$2a$10$yrBrVNcnhMx9dOoyPjw60uFihb2T6ZlIRvLJLalmeS6jS6KTlLPfy', '林小满', NULL, '微信：linxm_0421', 'USER', 1, DATE_SUB(NOW(), INTERVAL 60 DAY)),
    (3, 'chenyu', 'chenyu@findit.edu.cn', '$2a$10$yrBrVNcnhMx9dOoyPjw60uFihb2T6ZlIRvLJLalmeS6jS6KTlLPfy', '陈屿', NULL, 'QQ：10248675', 'USER', 1, DATE_SUB(NOW(), INTERVAL 55 DAY)),
    (4, 'suqing', 'suqing@findit.edu.cn', '$2a$10$yrBrVNcnhMx9dOoyPjw60uFihb2T6ZlIRvLJLalmeS6jS6KTlLPfy', '苏晴', NULL, '电话：138****6210', 'USER', 1, DATE_SUB(NOW(), INTERVAL 48 DAY)),
    (5, 'zhouyuan', 'zhouyuan@findit.edu.cn', '$2a$10$yrBrVNcnhMx9dOoyPjw60uFihb2T6ZlIRvLJLalmeS6jS6KTlLPfy', '周予安', NULL, '微信：zhouya_11', 'USER', 1, DATE_SUB(NOW(), INTERVAL 40 DAY)),
    (6, 'xuzhixia', 'xuzhixia@findit.edu.cn', '$2a$10$yrBrVNcnhMx9dOoyPjw60uFihb2T6ZlIRvLJLalmeS6jS6KTlLPfy', '许知夏', NULL, 'QQ：99120388', 'USER', 1, DATE_SUB(NOW(), INTERVAL 33 DAY)),
    (7, 'shenxingye', 'shenxingye@findit.edu.cn', '$2a$10$yrBrVNcnhMx9dOoyPjw60uFihb2T6ZlIRvLJLalmeS6jS6KTlLPfy', '沈星野', NULL, '电话：159****0377', 'USER', 1, DATE_SUB(NOW(), INTERVAL 22 DAY)),
    (8, 'tangke', 'tangke@findit.edu.cn', '$2a$10$yrBrVNcnhMx9dOoyPjw60uFihb2T6ZlIRvLJLalmeS6jS6KTlLPfy', '唐可', NULL, '微信：tangke_kk', 'USER', 1, DATE_SUB(NOW(), INTERVAL 12 DAY));

INSERT INTO lost_item
    (id, user_id, category_id, name, color, lost_time, lost_location, description, features, contact, status, created_at)
VALUES
    (1, 2, 1, '校园一卡通', '白色', DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 3 HOUR, '图书馆一楼大厅',
     '白色卡套装的校园卡，卡套是浅蓝色透明款。',
     '卡套背面贴着一只黄色小猫贴纸，卡面姓名是林小满。', '微信：linxm_0421', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 55 HOUR)),
    (2, 3, 2, 'AirPods Pro 无线耳机', '白色', DATE_SUB(NOW(), INTERVAL 3 DAY) + INTERVAL 9 HOUR, '东区第二教学楼 301 教室',
     '白色充电盒，用透明保护壳装着，可能落在靠窗的第三排座位。',
     '充电盒盖内侧贴有一张蓝色卡通贴纸，左耳偶尔有轻微电流声。', 'QQ：10248675', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 50 HOUR)),
    (3, 4, 6, '黑色自动折叠伞', '黑色', DATE_SUB(NOW(), INTERVAL 5 DAY) + INTERVAL 4 HOUR, '一食堂正门口伞架',
     '纯黑色八骨自动伞，木质伞柄，昨天中午用餐时可能忘在门口。',
     '伞柄与伞面连接处缠着一圈透明胶带，伞扣上有一个小划痕。', '电话：138****6210', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 4 DAY)),
    (4, 5, 3, '《数据结构（C语言版）》', '蓝色', DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 8 HOUR, '图书馆三楼东侧自习区',
     '蓝白封面教材，书里夹着课程笔记和几张便利贴。',
     '扉页右下角写着“周予安”，第 82 页有一张绿色荧光贴。', '微信：zhouya_11', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 30 HOUR)),
    (5, 6, 4, '钥匙串', '银色', DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 5 HOUR, '西门共享单车停车区',
     '一串银色钥匙，共三把，可能从帆布包里滑落。',
     '钥匙扣是一个灰色小猫头，最大的钥匙贴着数字贴纸“302”。', 'QQ：99120388', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (6, 7, 8, '粉色运动水杯', '粉色', DATE_SUB(NOW(), INTERVAL 3 DAY) + INTERVAL 6 HOUR, '风雨操场东侧看台',
     '磨砂粉色直饮杯，容量 600ml，可能落在看台第二排。',
     '杯底有一张草莓贴纸，杯盖绳是浅紫色的。', '电话：159****0377', 'FOUND', DATE_SUB(NOW(), INTERVAL 3 DAY)),
    (7, 8, 1, '学生证', '蓝色', DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 7 HOUR, '实验楼 B 栋 204',
     '蓝色封皮学生证，外面套了透明卡套。',
     '封皮内页姓名为唐可，学院为计算机科学与技术学院。', '微信：tangke_kk', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 6 DAY)),
    (8, 2, 5, '黑色短款钱包', '黑色', DATE_SUB(NOW(), INTERVAL 9 DAY) + INTERVAL 6 HOUR, '南苑食堂二楼',
     '黑色皮质短款钱包，里面有少量现金和两张校园卡。',
     '钱包右下角有一道浅浅压痕，内层夹层里有一张蓝色交通卡。', '微信：linxm_0421', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 8 DAY));

INSERT INTO found_item
    (id, user_id, category_id, name, color, found_time, found_location, public_description, public_features, private_features, contact, status, created_at)
VALUES
    (1, 3, 1, '白色校园卡', '白色', DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 2 HOUR, '图书馆一楼大厅借阅台',
     '在借阅台旁捡到一张装在浅蓝色卡套里的校园卡，已交由图书馆服务台临时保管。',
     '卡套是透明浅蓝色，背面有小贴纸。', '卡面姓名：林小满；卡号尾号 0421；卡套背面为黄色小猫贴纸。', '请通过站内认领联系', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 50 HOUR)),
    (2, 4, 2, '白色蓝牙耳机', '白色', DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 20 HOUR, '东区第二教学楼 308 教室',
     '在 308 教室靠窗座位捡到一副白色无线耳机，充电盒有透明保护壳。',
     '白色充电盒，透明保护壳，盒盖内有一小块贴纸痕迹。', '盒盖内侧为蓝色卡通贴纸，左耳播放时有轻微电流声。', 'QQ：67120943', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 20 HOUR)),
    (3, 2, 6, '黑色折叠雨伞', '黑色', DATE_SUB(NOW(), INTERVAL 5 DAY) + INTERVAL 5 HOUR, '一食堂正门口',
     '一食堂门口伞架上多了一把无人认领的黑色自动伞，暂时放在宿管阿姨处。',
     '黑色八骨自动伞，木质伞柄。', '伞柄连接处缠绕透明胶带，伞扣位置有白色划痕。', '微信：linxm_0421', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 4 DAY)),
    (4, 6, 3, '蓝色封面教材', '蓝色', DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 10 HOUR, '图书馆三楼自习区',
     '在三楼东侧自习桌捡到一本蓝白封面教材，夹着课程笔记。',
     '蓝色封面，书中夹有手写笔记和绿色便利贴。', '扉页写有“周予安”，第 82 页夹有一张绿色荧光贴。', 'QQ：99120388', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 28 HOUR)),
    (5, 5, 4, '一串银色钥匙', '银色', DATE_SUB(NOW(), INTERVAL 5 DAY) + INTERVAL 7 HOUR, '西门停车区',
     '在西门外共享单车车筐里发现一串钥匙，请失主描述钥匙扣特征。',
     '银色钥匙三把，带灰色钥匙扣。', '钥匙扣是灰色小猫头，最大钥匙贴有“302”数字贴纸。', '微信：zhouya_11', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (6, 7, 8, '粉色保温杯', '粉色', DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 11 HOUR, '风雨操场看台第二排',
     '在看台第二排发现一个粉色运动水杯，杯身有磨砂质感。',
     '粉色杯身，容量约 600ml。', '杯底贴有草莓贴纸，杯盖挂绳为浅紫色。', '电话：159****0377', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (7, 4, 5, '黑色皮质钱包', '黑色', DATE_SUB(NOW(), INTERVAL 7 DAY) + INTERVAL 12 HOUR, '南苑食堂二楼',
     '在南苑食堂二楼靠窗位置捡到一只黑色短款钱包。',
     '黑色皮质，短款，右下角有压痕。', '钱包内夹层有一张蓝色交通卡，卡号尾号 7812。', 'QQ：67120943', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 7 DAY)),
    (8, 2, 3, '蓝色线圈笔记本', '蓝色', DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 9 HOUR, '实验楼 B 栋一楼休息区',
     '在实验楼一楼休息区捡到一本蓝色线圈笔记本。',
     'B5 大小，蓝色磨砂封面，没有写姓名。', '笔记本第一页画有一个黑色机器人，最后一页夹着两张实验报告单。', '微信：linxm_0421', 'ACTIVE', DATE_SUB(NOW(), INTERVAL 6 DAY)),
    (9, 2, 8, '蓝色运动水杯', '蓝色', DATE_SUB(NOW(), INTERVAL 12 DAY) + INTERVAL 3 HOUR, '风雨操场入口',
     '在操场入口长椅上捡到一只蓝色运动水杯，已完成认领交接。',
     '蓝色杯身，黑色杯盖。', '杯身有白色字母贴纸，杯底刻有“SY”两个字母。', '微信：linxm_0421', 'RETURNED', DATE_SUB(NOW(), INTERVAL 11 DAY));

INSERT INTO item_image
    (id, item_type, item_id, uploader_id, url, original_name, size, content_type, sort_order)
VALUES
    (1, 'LOST', 1, 2, '/demo/campus-card.svg', 'campus-card.svg', 5400, 'image/svg+xml', 0),
    (2, 'LOST', 2, 3, '/demo/earbuds.svg', 'earbuds.svg', 6200, 'image/svg+xml', 0),
    (3, 'LOST', 4, 5, '/demo/book.svg', 'book.svg', 4800, 'image/svg+xml', 0),
    (4, 'LOST', 8, 2, '/demo/wallet.svg', 'wallet.svg', 5100, 'image/svg+xml', 0),
    (5, 'FOUND', 1, 3, '/demo/campus-card.svg', 'campus-card.svg', 5400, 'image/svg+xml', 0),
    (6, 'FOUND', 2, 4, '/demo/earbuds.svg', 'earbuds.svg', 6200, 'image/svg+xml', 0),
    (7, 'FOUND', 3, 2, '/demo/umbrella.svg', 'umbrella.svg', 4300, 'image/svg+xml', 0),
    (8, 'FOUND', 4, 6, '/demo/book.svg', 'book.svg', 4800, 'image/svg+xml', 0),
    (9, 'FOUND', 5, 5, '/demo/keys.svg', 'keys.svg', 4700, 'image/svg+xml', 0),
    (10, 'FOUND', 6, 7, '/demo/water-bottle.svg', 'water-bottle.svg', 5000, 'image/svg+xml', 0),
    (11, 'FOUND', 8, 2, '/demo/notebook.svg', 'notebook.svg', 4200, 'image/svg+xml', 0);

INSERT INTO claim_record
    (id, found_item_id, lost_item_id, claimant_id, owner_id, statement, proof, status, review_note, reviewed_at, completed_at, created_at)
VALUES
    (1, 1, 1, 2, 3, '这张校园卡应该是我的，丢失地点和时间都能对应上。', '卡套背面的黄色小猫贴纸是我亲手贴的，卡号尾号 0421，可以现场核验学生信息。', 'PENDING', NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (2, 2, 2, 3, 4, '耳机是我在 301 教室自习时落下的，特征与招领描述一致。', '充电盒内的蓝色卡通贴纸是原装保护壳自带的，左耳有电流声，可以播放测试。', 'PENDING', NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 12 HOUR)),
    (3, 3, 3, 4, 2, '这把伞是我的，伞柄上的透明胶带是我自己缠的。', '伞扣有白色划痕，木质伞柄末端有一个小凹点。', 'PENDING', NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (4, 6, 7, 8, 7, '这个水杯可能是我的。', '杯底有贴纸。', 'REJECTED', '特征描述与物品实际情况不符，暂无法确认所有权。', DATE_SUB(NOW(), INTERVAL 20 HOUR), NULL, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (5, 9, 6, 7, 2, '蓝色水杯是我在操场遗失的，杯底有姓名缩写。', '杯底刻有 SY，杯身白色字母贴纸是本人所贴，可提供购买记录。', 'COMPLETED', '已线下核验并完成交接。', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 11 DAY));

INSERT INTO favorite (user_id, item_type, item_id, created_at) VALUES
    (2, 'FOUND', 2, DATE_SUB(NOW(), INTERVAL 10 HOUR)),
    (2, 'LOST', 4, DATE_SUB(NOW(), INTERVAL 8 HOUR)),
    (3, 'LOST', 1, DATE_SUB(NOW(), INTERVAL 30 HOUR)),
    (4, 'FOUND', 7, DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (5, 'FOUND', 1, DATE_SUB(NOW(), INTERVAL 3 HOUR));

INSERT INTO notification
    (user_id, type, title, content, link, is_read, created_at)
VALUES
    (2, 'MATCH', '发现 2 条较高匹配', '你的「黑色短款钱包」可能找到了，点击查看匹配依据。', '/matching', 0, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
    (2, 'CLAIM', '收到新的认领申请', '陈屿申请认领你发布的「黑色折叠雨伞」，请及时核验。', '/profile?tab=received', 0, DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (3, 'CLAIM', '收到新的认领申请', '林小满申请认领你发布的「白色校园卡」。', '/profile?tab=received', 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (4, 'CLAIM', '收到新的认领申请', '陈屿申请认领你发布的「白色蓝牙耳机」。', '/profile?tab=received', 0, DATE_SUB(NOW(), INTERVAL 12 HOUR)),
    (7, 'ITEM', '认领交接已完成', '你的「粉色运动水杯」相关认领已完成，物品状态已更新。', '/profile', 1, DATE_SUB(NOW(), INTERVAL 9 DAY)),
    (8, 'ANNOUNCEMENT', '平台公告', '请勿在公开描述中填写银行卡号、完整学号等敏感信息。', '/messages', 0, DATE_SUB(NOW(), INTERVAL 3 DAY)),
    (2, 'ANNOUNCEMENT', '平台使用提醒', '认领时请尽量描述物品的私密特征，线下交接请注意安全。', '/messages', 1, DATE_SUB(NOW(), INTERVAL 5 DAY));

INSERT INTO report_record
    (reporter_id, item_type, item_id, reason, description, status, handle_note, handled_by, handled_at, created_at)
VALUES
    (5, 'FOUND', 8, '信息描述过于模糊', '公开描述中没有任何可核对的信息，担心有人冒领。', 'PENDING', NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
    (6, 'LOST', 7, '疑似包含隐私信息', '公开描述中出现了完整姓名，建议处理。', 'HANDLED', '已提醒发布者修改公开描述，姓名已做模糊处理。', 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY));

INSERT INTO announcement
    (id, title, content, status, author_id, created_at)
VALUES
    (1, 'FindIt 智能匹配功能正式上线', '当失物和招领同时进入平台后，系统会从名称、地点、时间、颜色和特征五个维度计算相似度。匹配分数仅作为线索，请在认领时提供充足的所有权证明。', 'PUBLISHED', 1, DATE_SUB(NOW(), INTERVAL 6 DAY)),
    (2, '关于线下认领交接的安全提醒', '请在校内公共场所进行交接，核验物品特征后再确认完成。勿向陌生人转账，也不要提前透露全部私密特征。', 'PUBLISHED', 1, DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (3, '平台维护通知（历史）', '平台已于上周完成数据库例行维护。', 'OFFLINE', 1, DATE_SUB(NOW(), INTERVAL 12 DAY));
