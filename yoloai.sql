-- MySQL dump 10.13  Distrib 9.6.0, for macos26.2 (arm64)
--
-- Host: 127.0.0.1    Database: yoloai
-- ------------------------------------------------------
-- Server version	9.6.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '930304fa-182d-11f1-b93f-7fc24c372e40:1-236507';

--
-- Table structure for table `camerarecords`
--

DROP TABLE IF EXISTS `camerarecords`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `camerarecords` (
  `id` int NOT NULL AUTO_INCREMENT,
  `weight` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `conf` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `start_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `out_video` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `kind` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `camerarecords`
--

LOCK TABLES `camerarecords` WRITE;
/*!40000 ALTER TABLE `camerarecords` DISABLE KEYS */;
/*!40000 ALTER TABLE `camerarecords` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `imgrecords`
--

DROP TABLE IF EXISTS `imgrecords`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `imgrecords` (
  `id` int NOT NULL AUTO_INCREMENT,
  `input_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `out_img` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `confidence` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci,
  `all_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `conf` decimal(5,2) DEFAULT NULL,
  `weight` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `start_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `label` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci,
  `ai` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `suggestion` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=952 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `imgrecords`
--

LOCK TABLES `imgrecords` WRITE;
/*!40000 ALTER TABLE `imgrecords` DISABLE KEYS */;
INSERT INTO `imgrecords` VALUES (941,'http://localhost:9999/files/9b0952825ee043a1a52f7c62c8e9f32e_1.jpg','http://localhost:9999/files/3c5cf7ea875946b18fd0a21bf33b9a9e_result.jpg','[\"97.48%\"]','0.129秒',0.50,'best.pt','admin','2026-03-19 13:55:00','[\"\\u767d\\u672f\"]','DeepSeek','根据检测结果，仅识别到“白术”这一种中药材，可进行以下实质性分析：\n\n1. **识别准确性评估**：检测系统成功识别出白术，表明模型对白术的特征学习有效。建议进一步验证在不同光照、角度及背景下的识别稳定性，并检查是否有其他药材因相似特征（如苍术）被误判或漏检。\n\n2. **样本单一性提示**：当前场景可能仅存在白术，或样本库多样性不足。若为实际应用场景（如药房分拣），需确认是否其他药材未被放置或遮挡；若为模型测试，建议扩充数据集中药材种类以提升泛化能力。\n\n3. **质量控制参考**：白术的完整性、大小或形态可通过边界框信息初步判断。若检测到的白术数量异常（如过多碎片），可能提示药材存在破损或加工问题。\n\n4. **后续优化方向**：\n   - 增加多类别样本训练，减少单一药材导致的过拟合风险。\n   - 结合上下文信息（如常见药材配伍）优化误报率，例如白术常与茯苓、甘草同现，若长期仅检测到单一药材，需排查环境局限性。\n\n请提供更多检测结果或具体场景信息，以便进一步分析。'),(942,'http://localhost:9999/files/9b0952825ee043a1a52f7c62c8e9f32e_1.jpg','http://localhost:9999/files/b12fb09b321644bc85f13e853cebb5e4_result.jpg','[\"97.48%\"]','0.145秒',0.50,'best.pt','admin','2026-03-19 14:00:47','[\"\\u767d\\u672f\"]','DeepSeek','根据检测到“白术”这一结果，可进行以下实质性分析：\n\n1. **识别准确性评估**：确认模型是否准确区分了白术与其他外观相似的中药材（如苍术、茯苓），需检查是否存在误检或漏检。\n\n2. **质量控制参考**：白术的检测可用于评估药材完整性（如是否破损、霉变），或通过尺寸检测初步判断药材等级。\n\n3. **库存管理应用**：若在仓储环境中检测到白术，可自动记录库存位置和数量，实现动态盘点。\n\n4. **炮制工艺关联**：若检测到切片形态的白术，可进一步分析切面特征（如厚度、均匀度），辅助判断炮制加工质量。\n\n5. **后续检测建议**：建议增加近红外或光谱检测模块，结合外观检测结果综合分析白术水分含量、有效成分等内在品质指标。\n\n是否需要针对上述某一方向展开具体分析？'),(943,'http://localhost:9999/files/bfb8d2da839041b0a40fa2e98036b3b2_V8oCb_J8PDpl7f9d60d97bea7ef938e0f91e05f5b309.jpg','http://localhost:9999/files/17e32c4d15bc4024bb88cb19ff83d2e5_result.jpg','[\"97.48%\"]','0.214秒',0.40,'best.pt','test','2026-03-20 12:09:45','[\"\\u767d\\u672f\"]','商城识别','商城拍照识别已完成，已同步推荐可购买的中药药材。'),(944,'http://localhost:9999/files/033eb116e86e4f9cb197c22fc64383dc_8.jpg','http://localhost:9999/files/5dc5415d60ca4e1d8bfff8f80c6fb0c0_result.jpg','[\"86.75%\"]','0.491秒',0.50,'best.pt','admin','2026-03-22 07:20:27','[\"\\u767d\\u672f\"]','DeepSeek','未配置 DeepSeek API Key，已跳过 AI 建议。'),(945,'http://localhost:9999/files/033eb116e86e4f9cb197c22fc64383dc_8.jpg','http://localhost:9999/files/674d3d41c0da4e47a6c23cf9e791a214_result.jpg','[\"86.75%\"]','2.760秒',0.50,'best.pt','admin','2026-03-22 07:25:17','[\"\\u767d\\u672f\"]','DeepSeek','未配置 DeepSeek API Key，已跳过 AI 建议。'),(946,'http://localhost:9999/files/033eb116e86e4f9cb197c22fc64383dc_8.jpg','http://localhost:9999/files/09eb5b8865a74b1eae3a8e5722cd251a_result.jpg','[\"86.75%\"]','0.176秒',0.50,'best.pt','admin','2026-03-22 07:29:30','[\"\\u767d\\u672f\"]','DeepSeek','未配置 DeepSeek API Key，已跳过 AI 建议。'),(947,'http://localhost:9999/files/fbba785acf9346b1bf02d2a4be8919fb_3.jpg','http://localhost:9999/files/5dde2640559a4cd7af08a640e655170a_result.jpg','[\"72.74%\", \"70.84%\"]','0.112秒',0.50,'best.pt','admin','2026-03-22 07:30:05','[\"\\u515a\\u53c2\", \"\\u5ddd\\u828e\"]','DeepSeek','未配置 DeepSeek API Key，已跳过 AI 建议。'),(948,'http://localhost:9999/files/fbba785acf9346b1bf02d2a4be8919fb_3.jpg','http://localhost:9999/files/d3a063eb5db148dc9be0da1fa8859a4f_result.jpg','[\"72.74%\", \"70.84%\"]','0.115秒',0.50,'best.pt','admin','2026-03-22 07:31:05','[\"\\u515a\\u53c2\", \"\\u5ddd\\u828e\"]','DeepSeek','根据检测到的目标（党参、川芎），以下为实质性分析：\n\n1. **药材配伍分析**：  \n   党参（补气健脾）与川芎（活血行气）常配伍使用，形成“气血双调”的经典组合。党参增强脾胃运化，川芎促进气血流通，适用于气血两虚或气滞血瘀证候，如乏力、头晕、月经不调等症状。\n\n2. **潜在方剂关联**：  \n   两味药材常见于传统方剂中，例如：\n   - **八珍汤**（党参、川芎与熟地、当归等配伍）：用于气血两虚证。\n   - **补中益气汤加减**：若患者兼有气滞，可能加入川芎以增强行气效果。\n\n3. **质量与炮制提示**：  \n   - 党参需注意是否呈黄白色、质地柔韧，劣质品可能因储存不当出现霉变或虫蛀。\n   - 川芎应观察切面是否呈黄白色、有油性，劣质品可能因干燥不足导致香气淡薄或泛油。\n\n4. **检测场景推断**：  \n   - 若在制药车间检测到，可能为方剂原料分拣或配药流程。\n   - 若在仓储环境检测到，需检查两类药材是否分区存放，避免川芎的挥发性气味影响党参。\n\n5. **后续建议**：  \n   - 可进一步检测是否有常见配伍药材缺失（如当归、白芍），以判断是否为完整方剂原料。\n   - 若为自动化分拣系统，建议校准传感器对川芎片状形态与党参条状形态的识别精度。\n\n请根据实际应用场景调整分析维度。'),(949,'http://localhost:9999/files/ec338774d76747d999c1fdc39ddb2749_etxsuqS5zgpae97a03cf4c9008693715eb4a58af3616.jpg','http://localhost:9999/files/e3c31259b91f47118e459d884c75e166_result.jpg','[\"72.74%\", \"70.84%\", \"47.11%\", \"44.69%\"]','0.126秒',0.40,'best.pt','test','2026-03-23 11:12:10','[\"\\u515a\\u53c2\", \"\\u5ddd\\u828e\", \"\\u67b8\\u675e\", \"\\u83b2\\u8089\"]','商城识别','商城拍照识别已完成，已同步推荐可购买的中药药材。'),(950,'http://localhost:9999/files/0c8ccaaede7d4d1888ca6059a5432d0a_bBvDWposFzyc7f9d60d97bea7ef938e0f91e05f5b309.jpg','http://localhost:9999/files/6305b6e919de41e18511b4bfbcef3955_result.jpg','[\"97.48%\"]','0.170秒',0.40,'best.pt','111','2026-06-23 13:46:33','[\"\\u767d\\u672f\"]','商城识别','商城拍照识别已完成，已同步推荐可购买的中药药材。'),(951,'http://localhost:9999/files/09cb6acb0a784556bb12036cdfd7d6b3_Bak724KBIA8r7f9d60d97bea7ef938e0f91e05f5b309.jpg','http://localhost:9999/files/98433810f21a4032959e2da0f1c5d1bb_result.jpg','[\"97.48%\"]','0.169秒',0.40,'best.pt','111','2026-06-23 16:27:13','[\"\\u767d\\u672f\"]','商城识别','商城拍照识别已完成，已同步推荐可购买的中药药材。');
/*!40000 ALTER TABLE `imgrecords` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medicine_order`
--

DROP TABLE IF EXISTS `medicine_order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medicine_order` (
  `id` int NOT NULL AUTO_INCREMENT,
  `order_no` varchar(64) NOT NULL,
  `username` varchar(64) NOT NULL,
  `receiver_name` varchar(64) DEFAULT NULL,
  `phone` varchar(32) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `status` varchar(32) DEFAULT NULL,
  `total_amount` decimal(10,2) DEFAULT '0.00',
  `pay_code_text` varchar(128) DEFAULT NULL,
  `pay_qr_url` varchar(255) DEFAULT NULL,
  `risk_level` varchar(32) DEFAULT NULL,
  `risk_summary` text,
  `reject_reason` varchar(255) DEFAULT NULL,
  `shipping_no` varchar(64) DEFAULT NULL,
  `review_time` datetime DEFAULT NULL,
  `ship_time` datetime DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medicine_order`
--

LOCK TABLES `medicine_order` WRITE;
/*!40000 ALTER TABLE `medicine_order` DISABLE KEYS */;
INSERT INTO `medicine_order` VALUES (1,'ZY20260320121301A2D33F','test','CM','12131231','1231312312','已完成',34.00,'WECHAT-PAY-ZY20260320121301A2D33F','http://localhost:9999/mall/qrcode?text=WECHAT-PAY-ZY20260320121301A2D33F','高','DeepSeek 模拟审方：白术：阴虚燥渴者慎用','','fdafda1122','2026-03-23 09:58:23','2026-03-23 11:10:53','2026-03-20 12:13:01','2026-03-20 12:13:01'),(2,'ZY20260323142807F2FC38','test','CM','12131231','1231312312','已发货',72.70,'WECHAT-PAY-ZY20260323142807F2FC38','http://localhost:9999/mall/qrcode?text=WECHAT-PAY-ZY20260323142807F2FC38','高','DeepSeek 模拟审方：党参：实热证慎用；枸杞：外感实热、脾虚泄泻者慎用','','YD0012','2026-03-23 20:21:31','2026-03-23 20:21:56','2026-03-23 14:28:07','2026-03-23 14:28:07'),(3,'ZY202606231355575FF93B','111','1','1','11','已拒绝',28.80,'WECHAT-PAY-ZY202606231355575FF93B','http://localhost:9999/mall/qrcode?text=WECHAT-PAY-ZY202606231355575FF93B','高','DeepSeek 模拟审方：甘草：湿盛胀满者慎用，长期大量服用需遵医嘱','12',NULL,'2026-06-23 14:37:33',NULL,'2026-06-23 13:55:57','2026-06-23 13:55:57'),(4,'ZY20260623143756389A0C','111','1','1','11','待审核',28.80,'WECHAT-PAY-ZY20260623143756389A0C','http://localhost:9999/mall/qrcode?text=WECHAT-PAY-ZY20260623143756389A0C','高','DeepSeek 模拟审方：甘草：湿盛胀满者慎用，长期大量服用需遵医嘱','',NULL,NULL,NULL,'2026-06-23 14:37:56','2026-06-23 14:37:56');
/*!40000 ALTER TABLE `medicine_order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medicine_order_item`
--

DROP TABLE IF EXISTS `medicine_order_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medicine_order_item` (
  `id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `product_id` int NOT NULL,
  `product_name` varchar(64) DEFAULT NULL,
  `spec` varchar(64) DEFAULT NULL,
  `price` decimal(10,2) DEFAULT '0.00',
  `quantity` int DEFAULT '1',
  `taboo` varchar(255) DEFAULT NULL,
  `location_code` varchar(64) DEFAULT NULL,
  `unlock_status` varchar(32) DEFAULT '未解锁',
  `unlock_token` varchar(128) DEFAULT NULL,
  `qr_code_text` varchar(255) DEFAULT NULL,
  `qr_code_url` varchar(255) DEFAULT NULL,
  `unlock_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medicine_order_item`
--

LOCK TABLES `medicine_order_item` WRITE;
/*!40000 ALTER TABLE `medicine_order_item` DISABLE KEYS */;
INSERT INTO `medicine_order_item` VALUES (1,1,4,'白术','120g/袋',34.00,1,'阴虚燥渴者慎用','A-04','已解锁','e72ae08609a8428bbf65058b20e3ce1b','unlock:ZY20260320121301A2D33F:e72ae08609a8428bbf65058b20e3ce1b','http://localhost:9999/mall/qrcode?text=unlock%3AZY20260320121301A2D33F%3Ae72ae08609a8428bbf65058b20e3ce1b','2026-03-23 11:11:34'),(2,2,3,'党参','120g/袋',39.90,1,'实热证慎用','A-03','已解锁','8f3745e337dc4610bbe7acbd7f07e857','unlock:ZY20260323142807F2FC38:8f3745e337dc4610bbe7acbd7f07e857','http://localhost:9999/mall/qrcode?text=unlock%3AZY20260323142807F2FC38%3A8f3745e337dc4610bbe7acbd7f07e857','2026-03-23 20:22:04'),(3,2,6,'枸杞','180g/罐',32.80,1,'外感实热、脾虚泄泻者慎用','A-06','未解锁','bcb8d9084f4b45d99d7f556d1cd9f56d','unlock:ZY20260323142807F2FC38:bcb8d9084f4b45d99d7f556d1cd9f56d','http://localhost:9999/mall/qrcode?text=unlock%3AZY20260323142807F2FC38%3Abcb8d9084f4b45d99d7f556d1cd9f56d',NULL),(4,3,1,'甘草','100g/袋',28.80,1,'湿盛胀满者慎用，长期大量服用需遵医嘱','A-01','未解锁','c809e9893a6343b7835d78e994d2e5f8','unlock:ZY202606231355575FF93B:c809e9893a6343b7835d78e994d2e5f8','http://localhost:9999/mall/qrcode?text=unlock%3AZY202606231355575FF93B%3Ac809e9893a6343b7835d78e994d2e5f8',NULL),(5,4,1,'甘草','100g/袋',28.80,1,'湿盛胀满者慎用，长期大量服用需遵医嘱','A-01','未解锁','3e70ee97870a44ae84e104e5f2850963','unlock:ZY20260623143756389A0C:3e70ee97870a44ae84e104e5f2850963','http://localhost:9999/mall/qrcode?text=unlock%3AZY20260623143756389A0C%3A3e70ee97870a44ae84e104e5f2850963',NULL);
/*!40000 ALTER TABLE `medicine_order_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `medicine_product`
--

DROP TABLE IF EXISTS `medicine_product`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `medicine_product` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(64) NOT NULL,
  `alias_name` varchar(64) DEFAULT NULL,
  `detect_name` varchar(64) DEFAULT NULL,
  `category` varchar(64) DEFAULT NULL,
  `spec` varchar(64) DEFAULT NULL,
  `price` decimal(10,2) DEFAULT '0.00',
  `stock` int DEFAULT '0',
  `location_code` varchar(64) DEFAULT NULL,
  `taboo` varchar(255) DEFAULT NULL,
  `symptom_tags` varchar(255) DEFAULT NULL,
  `cover` varchar(255) DEFAULT NULL,
  `description` text,
  `featured` tinyint DEFAULT '0',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `medicine_product`
--

LOCK TABLES `medicine_product` WRITE;
/*!40000 ALTER TABLE `medicine_product` DISABLE KEYS */;
INSERT INTO `medicine_product` VALUES (1,'甘草','国老','甘草','补益类','100g/袋',28.80,120,'A-01','湿盛胀满者慎用，长期大量服用需遵医嘱','咽喉不适,胃胀,脾胃虚弱','http://localhost:9999/files/product-covers/gancao.jpg','补脾益气，调和诸药，适合作为基础调理中药。',1,'2026-03-20 11:08:29'),(2,'当归','秦归','当归','补血类','150g/袋',46.50,90,'A-02','湿盛中满及大便溏泄者慎用，孕期需遵医嘱','气血不足,经期调理,手脚冰凉','http://localhost:9999/files/product-covers/danggui.jpg','常用于补血活血、调经止痛，适合气血两虚人群。',1,'2026-03-20 11:08:29'),(3,'党参','潞党参','党参','补气类','120g/袋',39.90,110,'A-03','实热证慎用','乏力,食欲差,气短','http://localhost:9999/files/product-covers/dangshen.jpg','补中益气，适合体虚乏力、食欲下降的调理需求。',1,'2026-03-20 11:08:29'),(4,'白术','冬白术','白术','健脾类','120g/袋',34.00,100,'A-04','阴虚燥渴者慎用','脾胃虚弱,腹胀,便溏','http://localhost:9999/files/product-covers/baizhu.jpg','健脾益气、燥湿利水，常与党参、茯苓配伍。',1,'2026-03-20 11:08:29'),(5,'白茯苓','茯苓块','白茯苓','利湿类','200g/袋',26.50,150,'A-05','阴虚火旺者慎用','失眠,水肿,脾虚','http://localhost:9999/files/product-covers/baifuling.jpg','利水渗湿，宁心安神，适合水肿和睡眠不稳人群。',1,'2026-03-20 11:08:29'),(6,'枸杞','宁夏枸杞','枸杞','滋补类','180g/罐',32.80,130,'A-06','外感实热、脾虚泄泻者慎用','眼疲劳,肝肾不足,熬夜调理','http://localhost:9999/files/product-covers/gouqi.jpg','滋补肝肾、益精明目，适合日常滋补。',1,'2026-03-20 11:08:29'),(7,'蒲公英','蒲公英叶','蒲公英','清热类','100g/袋',24.80,80,'B-01','脾胃虚寒者慎用','咽痛,上火,口腔不适','http://localhost:9999/files/product-covers/pugongying.jpg','清热解毒，适合咽喉肿痛、上火人群。',0,'2026-03-20 11:08:29'),(8,'金银花','忍冬花','金银花','清热类','80g/袋',36.00,75,'B-02','脾胃虚寒、气虚疮疡脓清者慎用','咽痛,风热感冒,上火','http://localhost:9999/files/product-covers/jinyinhua.jpg','清热解毒、疏散风热，可用于风热咽痛调理。',1,'2026-03-20 11:08:29'),(9,'川贝母','松贝','川贝母','润肺类','60g/盒',58.00,60,'B-03','寒痰、湿痰及脾胃虚寒者慎用','咳嗽,咽喉不适,润肺','http://localhost:9999/files/product-covers/chuanbeimu.jpg','清热润肺、化痰止咳，适合干咳少痰人群。',1,'2026-03-20 11:08:29'),(10,'人参','生晒参','人参','大补类','50g/盒',128.00,45,'C-01','实热证、感冒发热者不宜单独进补','气虚,心悸,术后调理','http://localhost:9999/files/product-covers/renshen.jpg','大补元气，适合体虚明显和术后恢复阶段。',1,'2026-03-20 11:08:29'),(11,'黄精','鸡头黄精','黄精','滋补类','120g/盒',42.00,70,'C-02','痰湿盛者慎用','乏力,肺燥,肾虚','http://localhost:9999/files/product-covers/huangjing.jpg','补气养阴，润肺益肾，适合气阴两虚调理。',0,'2026-03-20 11:08:29'),(12,'乌梅','酸梅肉','乌梅','收涩类','90g/袋',22.90,88,'C-03','有表邪者慎服','久咳,腹泻,津亏口渴','http://localhost:9999/files/product-covers/wumei.jpg','敛肺止咳、生津安蛔，适合津伤口渴和久咳。',0,'2026-03-20 11:08:29');
/*!40000 ALTER TABLE `medicine_product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shopping_cart`
--

DROP TABLE IF EXISTS `shopping_cart`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shopping_cart` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(64) NOT NULL,
  `product_id` int NOT NULL,
  `quantity` int DEFAULT '1',
  `selected` tinyint DEFAULT '1',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shopping_cart`
--

LOCK TABLES `shopping_cart` WRITE;
/*!40000 ALTER TABLE `shopping_cart` DISABLE KEYS */;
INSERT INTO `shopping_cart` VALUES (1,'mini_user',1,1,1,'2026-03-20 11:13:49','2026-03-20 11:13:49'),(3,'test',1,1,0,'2026-03-22 09:50:18','2026-03-22 09:50:18'),(4,'test',5,1,0,'2026-03-23 11:09:54','2026-03-23 11:09:54');
/*!40000 ALTER TABLE `shopping_cart` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `sex` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `tel` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'admin','admin','1','男','111111@qq.com','353252','admin','https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif','2025-03-05 16:00:27'),(2,'1111','111','111','111','11','11','common','https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif','2025-03-11 20:27:04'),(3,'222','222','张三','男','123@qq.com','1234567889','common','https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif','2025-04-24 09:45:28'),(4,'123','123','张三','男','123@qq.com','1234567889','common','https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif','2025-04-24 09:45:36'),(5,'333','333','张三','男','123@qq.com','1234567889','common','https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif','2025-04-24 09:45:40'),(6,'test','test','张三','男','123@qq.com','1234567889','common','https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif','2026-03-20 12:09:22'),(7,'111','111','张三','男','123@qq.com','1234567889','common','https://wpimg.wallstcn.com/f778738c-e4f8-4870-b634-56703b4acafe.gif','2026-06-23 12:25:41');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `videorecords`
--

DROP TABLE IF EXISTS `videorecords`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `videorecords` (
  `id` int NOT NULL AUTO_INCREMENT,
  `input_video` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `out_video` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `start_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `conf` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `weight` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `kind` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `videorecords`
--

LOCK TABLES `videorecords` WRITE;
/*!40000 ALTER TABLE `videorecords` DISABLE KEYS */;
/*!40000 ALTER TABLE `videorecords` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'yoloai'
--

--
-- Dumping routines for database 'yoloai'
--
/*!50003 DROP PROCEDURE IF EXISTS `update_camerarecords_id` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `update_camerarecords_id`()
BEGIN
CREATE TEMPORARY TABLE temp_camerarecords AS
SELECT weight, conf, username, start_time, out_video
FROM camerarecords;
DROP TABLE camerarecords;
CREATE TABLE camerarecords(
id int(11) NOT NULL AUTO_INCREMENT,
weight varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
conf varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
username varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
start_time varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
out_video varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
PRIMARY KEY (id) USING BTREE
);
INSERT INTO camerarecords (weight, conf, username, start_time, out_video)
SELECT weight, conf, username, start_time, out_video
FROM temp_camerarecords;
DROP TEMPORARY TABLE temp_camerarecords;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_imgrecords_id` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `update_imgrecords_id`()
BEGIN
-- 临时保存表结构和数据
 CREATE TEMPORARY TABLE temp_imgrecords AS
SELECT input_img, out_img, confidence, all_time, conf, weight, username, start_time, label
FROM imgrecords;
-- 删除原表
DROP TABLE imgrecords;
-- 重新创建表
CREATE TABLE imgrecords (
id int(11) NOT NULL AUTO_INCREMENT,
input_img varchar(255) DEFAULT NULL,
out_img varchar(255) DEFAULT NULL,
confidence varchar(255) DEFAULT NULL,
all_time varchar(255) DEFAULT NULL,
conf DECIMAL(5,2) DEFAULT NULL,
weight varchar(255) DEFAULT NULL,
username varchar(255) DEFAULT NULL,
start_time varchar(255) DEFAULT NULL,
label varchar(255) DEFAULT NULL,
PRIMARY KEY (id)
);
-- 将临时表的数据插入新表
INSERT INTO imgrecords (input_img, out_img, confidence, all_time, conf, weight, username, start_time, label)
SELECT input_img, out_img, confidence, all_time, conf, weight, username, start_time, label
FROM temp_imgrecords;
-- 删除临时表
DROP TEMPORARY TABLE temp_imgrecords;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_videorecords_id` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `update_videorecords_id`()
BEGIN
CREATE TEMPORARY TABLE temp_videorecords AS
SELECT input_video, out_video, username, start_time, conf, weight
FROM videorecords;
DROP TABLE videorecords;
CREATE TABLE videorecords(
id int(11) NOT NULL AUTO_INCREMENT,
input_video varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
out_video varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
username varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
start_time varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
conf varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
weight varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
PRIMARY KEY (id) USING BTREE
);
INSERT INTO videorecords (input_video, out_video, username, start_time, conf, weight)
SELECT input_video, out_video, username, start_time, conf, weight
FROM temp_videorecords;
DROP TEMPORARY TABLE temp_videorecords;
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-24  8:25:22
