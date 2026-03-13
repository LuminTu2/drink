CREATE DATABASE IF NOT EXISTS `test_01` CHARACTER SET utf8mb4;

USE `test_01`;

DROP TABLE IF EXISTS `tb_blog`;
CREATE TABLE `tb_blog`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `shop_id` bigint(20) NOT NULL COMMENT '商户id',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '用户id',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `images` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '探店的照片，最多9张，多张以\",\"隔开',
  `content` varchar(2048) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '探店的文字描述',
  `liked` int(8) UNSIGNED NULL DEFAULT 0 COMMENT '点赞数量',
  `comments` int(8) UNSIGNED NULL DEFAULT NULL COMMENT '评论数量',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Compact;


-- 插入 500,000 条，tb_blog.idb 大小为 460MB

SELECT COUNT(id) FROM `tb_blog`; -- 7.389 s

SELECT * FROM `tb_blog` WHERE id = 4998013; -- 0.448 s

SELECT * FROM `tb_blog` LIMIT 0, 100;  -- 0.459 s

-- 1. 原始 SQL  -- 2.711 s
SELECT * FROM `tb_blog` LIMIT 4900000, 100;

-- 2. 方案一: JOIN 查询  -- 1.546 s
SELECT * FROM `tb_blog` b
JOIN (SELECT id FROM `tb_blog` LIMIT 4900000, 100) tmp 
  ON b.id = tmp.id;

-- 3. 方案二：需要记录上一页最后的 id(max_id) -- 0.460s
SET @max_id = 4950000;
SELECT * FROM `tb_blog` 
WHERE id > @max_id
  LIMIT 100;
