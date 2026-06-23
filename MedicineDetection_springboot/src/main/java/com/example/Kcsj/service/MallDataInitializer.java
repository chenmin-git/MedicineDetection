package com.example.Kcsj.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class MallDataInitializer implements CommandLineRunner {
    @Resource
    private JdbcTemplate jdbcTemplate;

    @Value("${server.port}")
    private String port;

    @Value("${file.ip}")
    private String ip;

    @Override
    public void run(String... args) {
        createTables();
        seedProducts();
        backfillProductCovers();
    }

    private void createTables() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS medicine_product (" +
                "id INT NOT NULL AUTO_INCREMENT," +
                "name VARCHAR(64) NOT NULL," +
                "alias_name VARCHAR(64) DEFAULT NULL," +
                "detect_name VARCHAR(64) DEFAULT NULL," +
                "category VARCHAR(64) DEFAULT NULL," +
                "spec VARCHAR(64) DEFAULT NULL," +
                "price DECIMAL(10,2) DEFAULT 0.00," +
                "stock INT DEFAULT 0," +
                "location_code VARCHAR(64) DEFAULT NULL," +
                "taboo VARCHAR(255) DEFAULT NULL," +
                "symptom_tags VARCHAR(255) DEFAULT NULL," +
                "cover VARCHAR(255) DEFAULT NULL," +
                "description TEXT," +
                "featured TINYINT DEFAULT 0," +
                "create_time DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "PRIMARY KEY (id)" +
                ")");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS shopping_cart (" +
                "id INT NOT NULL AUTO_INCREMENT," +
                "username VARCHAR(64) NOT NULL," +
                "product_id INT NOT NULL," +
                "quantity INT DEFAULT 1," +
                "selected TINYINT DEFAULT 1," +
                "create_time DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "PRIMARY KEY (id)" +
                ")");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS medicine_order (" +
                "id INT NOT NULL AUTO_INCREMENT," +
                "order_no VARCHAR(64) NOT NULL," +
                "username VARCHAR(64) NOT NULL," +
                "receiver_name VARCHAR(64) DEFAULT NULL," +
                "phone VARCHAR(32) DEFAULT NULL," +
                "address VARCHAR(255) DEFAULT NULL," +
                "status VARCHAR(32) DEFAULT NULL," +
                "total_amount DECIMAL(10,2) DEFAULT 0.00," +
                "pay_code_text VARCHAR(128) DEFAULT NULL," +
                "pay_qr_url VARCHAR(255) DEFAULT NULL," +
                "risk_level VARCHAR(32) DEFAULT NULL," +
                "risk_summary TEXT," +
                "reject_reason VARCHAR(255) DEFAULT NULL," +
                "shipping_no VARCHAR(64) DEFAULT NULL," +
                "review_time DATETIME DEFAULT NULL," +
                "ship_time DATETIME DEFAULT NULL," +
                "create_time DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                "PRIMARY KEY (id)," +
                "UNIQUE KEY uk_order_no (order_no)" +
                ")");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS medicine_order_item (" +
                "id INT NOT NULL AUTO_INCREMENT," +
                "order_id INT NOT NULL," +
                "product_id INT NOT NULL," +
                "product_name VARCHAR(64) DEFAULT NULL," +
                "spec VARCHAR(64) DEFAULT NULL," +
                "price DECIMAL(10,2) DEFAULT 0.00," +
                "quantity INT DEFAULT 1," +
                "taboo VARCHAR(255) DEFAULT NULL," +
                "location_code VARCHAR(64) DEFAULT NULL," +
                "unlock_status VARCHAR(32) DEFAULT '未解锁'," +
                "unlock_token VARCHAR(128) DEFAULT NULL," +
                "qr_code_text VARCHAR(255) DEFAULT NULL," +
                "qr_code_url VARCHAR(255) DEFAULT NULL," +
                "unlock_time DATETIME DEFAULT NULL," +
                "PRIMARY KEY (id)" +
                ")");
    }

    private void seedProducts() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM medicine_product", Integer.class);
        if (count != null && count > 0) {
            return;
        }
        insertProduct("甘草", "国老", "甘草", "补益类", "100g/袋", "28.80", 120, "A-01", "湿盛胀满者慎用，长期大量服用需遵医嘱", "咽喉不适,胃胀,脾胃虚弱", "补脾益气，调和诸药，适合作为基础调理中药。", 1);
        insertProduct("当归", "秦归", "当归", "补血类", "150g/袋", "46.50", 90, "A-02", "湿盛中满及大便溏泄者慎用，孕期需遵医嘱", "气血不足,经期调理,手脚冰凉", "常用于补血活血、调经止痛，适合气血两虚人群。", 1);
        insertProduct("党参", "潞党参", "党参", "补气类", "120g/袋", "39.90", 110, "A-03", "实热证慎用", "乏力,食欲差,气短", "补中益气，适合体虚乏力、食欲下降的调理需求。", 1);
        insertProduct("白术", "冬白术", "白术", "健脾类", "120g/袋", "34.00", 100, "A-04", "阴虚燥渴者慎用", "脾胃虚弱,腹胀,便溏", "健脾益气、燥湿利水，常与党参、茯苓配伍。", 1);
        insertProduct("白茯苓", "茯苓块", "白茯苓", "利湿类", "200g/袋", "26.50", 150, "A-05", "阴虚火旺者慎用", "失眠,水肿,脾虚", "利水渗湿，宁心安神，适合水肿和睡眠不稳人群。", 1);
        insertProduct("枸杞", "宁夏枸杞", "枸杞", "滋补类", "180g/罐", "32.80", 130, "A-06", "外感实热、脾虚泄泻者慎用", "眼疲劳,肝肾不足,熬夜调理", "滋补肝肾、益精明目，适合日常滋补。", 1);
        insertProduct("蒲公英", "蒲公英叶", "蒲公英", "清热类", "100g/袋", "24.80", 80, "B-01", "脾胃虚寒者慎用", "咽痛,上火,口腔不适", "清热解毒，适合咽喉肿痛、上火人群。", 0);
        insertProduct("金银花", "忍冬花", "金银花", "清热类", "80g/袋", "36.00", 75, "B-02", "脾胃虚寒、气虚疮疡脓清者慎用", "咽痛,风热感冒,上火", "清热解毒、疏散风热，可用于风热咽痛调理。", 1);
        insertProduct("川贝母", "松贝", "川贝母", "润肺类", "60g/盒", "58.00", 60, "B-03", "寒痰、湿痰及脾胃虚寒者慎用", "咳嗽,咽喉不适,润肺", "清热润肺、化痰止咳，适合干咳少痰人群。", 1);
        insertProduct("人参", "生晒参", "人参", "大补类", "50g/盒", "128.00", 45, "C-01", "实热证、感冒发热者不宜单独进补", "气虚,心悸,术后调理", "大补元气，适合体虚明显和术后恢复阶段。", 1);
        insertProduct("黄精", "鸡头黄精", "黄精", "滋补类", "120g/盒", "42.00", 70, "C-02", "痰湿盛者慎用", "乏力,肺燥,肾虚", "补气养阴，润肺益肾，适合气阴两虚调理。", 0);
        insertProduct("乌梅", "酸梅肉", "乌梅", "收涩类", "90g/袋", "22.90", 88, "C-03", "有表邪者慎服", "久咳,腹泻,津亏口渴", "敛肺止咳、生津安蛔，适合津伤口渴和久咳。", 0);
    }

    private void insertProduct(String name, String aliasName, String detectName, String category, String spec,
                               String price, int stock, String locationCode, String taboo, String symptomTags,
                               String description, int featured) {
        jdbcTemplate.update(
                "INSERT INTO medicine_product(name, alias_name, detect_name, category, spec, price, stock, location_code, taboo, symptom_tags, description, featured) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                name, aliasName, detectName, category, spec, price, stock, locationCode, taboo, symptomTags, description, featured
        );
    }

    private void backfillProductCovers() {
        Map<String, String> coverMap = new LinkedHashMap<>();
        coverMap.put("甘草", buildCoverUrl("gancao.jpg"));
        coverMap.put("当归", buildCoverUrl("danggui.jpg"));
        coverMap.put("党参", buildCoverUrl("dangshen.jpg"));
        coverMap.put("白术", buildCoverUrl("baizhu.jpg"));
        coverMap.put("白茯苓", buildCoverUrl("baifuling.jpg"));
        coverMap.put("枸杞", buildCoverUrl("gouqi.jpg"));
        coverMap.put("蒲公英", buildCoverUrl("pugongying.jpg"));
        coverMap.put("金银花", buildCoverUrl("jinyinhua.jpg"));
        coverMap.put("川贝母", buildCoverUrl("chuanbeimu.jpg"));
        coverMap.put("人参", buildCoverUrl("renshen.jpg"));
        coverMap.put("黄精", buildCoverUrl("huangjing.jpg"));
        coverMap.put("乌梅", buildCoverUrl("wumei.jpg"));

        for (Map.Entry<String, String> entry : coverMap.entrySet()) {
            jdbcTemplate.update(
                    "UPDATE medicine_product SET cover = ? WHERE name = ? AND (cover IS NULL OR cover = '')",
                    entry.getValue(), entry.getKey()
            );
        }
    }

    private String buildCoverUrl(String fileName) {
        return "http://" + ip + ":" + port + "/files/product-covers/" + fileName;
    }
}
