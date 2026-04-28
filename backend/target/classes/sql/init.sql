CREATE DATABASE IF NOT EXISTS diqiuonline DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE diqiuonline;

CREATE TABLE IF NOT EXISTS identity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '身份名称',
    description VARCHAR(500) COMMENT '身份描述',
    icon VARCHAR(255) COMMENT '图标',
    color VARCHAR(20) COMMENT '主题色'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='身份表';

CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像',
    identity_id BIGINT COMMENT '身份ID',
    total_favorability INT DEFAULT 0 COMMENT '总好感度',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (identity_id) REFERENCES identity(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL COMMENT '任务标题',
    description VARCHAR(500) COMMENT '任务描述',
    category VARCHAR(50) COMMENT '任务分类',
    difficulty INT DEFAULT 1 COMMENT '难度等级 1-5',
    reward_favorability INT DEFAULT 10 COMMENT '奖励好感度'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

CREATE TABLE IF NOT EXISTS user_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    task_id BIGINT NOT NULL,
    status INT DEFAULT 0 COMMENT '状态 0:进行中 1:已完成 2:已放弃',
    assigned_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (task_id) REFERENCES task(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户任务关联表';

CREATE TABLE IF NOT EXISTS chat_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_user_id BIGINT NOT NULL COMMENT '发送者ID',
    to_user_id BIGINT COMMENT '接收者ID（私聊用）',
    channel_id BIGINT COMMENT '频道ID（频道聊天用）',
    content TEXT NOT NULL COMMENT '消息内容',
    message_type INT DEFAULT 0 COMMENT '0:频道消息 1:私聊消息',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_user_id) REFERENCES user(id),
    FOREIGN KEY (to_user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

CREATE TABLE IF NOT EXISTS favorability (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_user_id BIGINT NOT NULL,
    to_user_id BIGINT NOT NULL,
    favorability INT DEFAULT 0 COMMENT '好感度值',
    UNIQUE KEY uk_from_to (from_user_id, to_user_id),
    FOREIGN KEY (from_user_id) REFERENCES user(id),
    FOREIGN KEY (to_user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好感度表';

INSERT INTO identity (name, description, icon, color) VALUES
('富商', '拥有巨额财富的商业精英，擅长投资和商业谈判，在游戏中拥有更多资源优势。', '💰', '#FFD700'),
('官商', '游走于政商两界的精英，拥有广泛的人脉资源和政治影响力。', '🎭', '#4169E1'),
('科学家', '致力于科学研究的学者，拥有丰富的知识储备和创新思维能力。', '🔬', '#32CD32'),
('学生', '充满活力的年轻一代，拥有无限的可能性和学习能力。', '📚', '#FF69B4'),
('艺术家', '追求艺术极致的创作者，拥有独特的审美和创造力。', '🎨', '#FF6347'),
('运动员', '身体强健的体育精英，拥有出色的体能和竞技精神。', '⚽', '#00CED1');

INSERT INTO task (title, description, category, difficulty, reward_favorability) VALUES
('早安问候', '早上起床后，向身边的人说一声早安，开启美好的一天。', '日常', 1, 5),
('帮助他人', '在日常生活中主动帮助需要帮助的人，传递正能量。', '社交', 2, 15),
('学习新技能', '每天花30分钟学习一项新技能，可以是语言、编程或其他兴趣爱好。', '成长', 3, 20),
('运动健身', '进行30分钟的有氧运动，保持身体健康和活力。', '健康', 2, 10),
('阅读书籍', '阅读一本好书的一个章节，拓展知识视野。', '成长', 2, 10),
('环保行动', '进行一次环保行动，如垃圾分类、节约用水用电等。', '社会', 2, 12),
('与家人交流', '花时间与家人进行深入交流，增进亲情。', '社交', 2, 15),
('冥想放松', '进行10分钟的冥想或正念练习，放松身心。', '健康', 1, 8),
('记录感恩', '写下今天值得感恩的三件事，培养积极心态。', '成长', 1, 6),
('尝试新食物', '尝试一种从未吃过的食物，拓展味蕾体验。', '生活', 1, 8),
('整理空间', '整理自己的生活空间，创造整洁舒适的环境。', '生活', 2, 12),
('联系老朋友', '主动联系一位很久没联系的老朋友，重温旧情。', '社交', 2, 15),
('户外探索', '去一个从未去过的地方探索，发现新的美好。', '探险', 3, 20),
('创作分享', '创作并分享一项自己的作品，可以是文字、图片或视频。', '创造', 2, 15),
('志愿活动', '参与一次志愿活动，为社会贡献自己的力量。', '社会', 3, 25);
