# MedicineDetection

中药识别与智能中药商城一体化毕业设计项目，包含四个模块：

- `MedicineDetection_flask`：YOLO 推理与视频处理服务
- `MedicineDetection_springboot`：Java 后端、商城与订单业务
- `MedicineDetection_vue`：管理端前台
- `mpweixin`：微信小程序端

## 项目能力

- 图片、批量图片、视频、摄像头识别
- 识别结果同步推荐商城商品
- 处方审核、配货、出库、扫码解锁
- 小程序支持搜索、购物车、下单、订单追踪
- 智能问答与审方支持 OpenAI 兼容接口

## 已包含资源

- Flask 模型权重：`MedicineDetection_flask/weights/best.pt`、`MedicineDetection_flask/weights/best.onnx`
- 兼容模型：`MedicineDetection_flask/yolo11n.pt`
- 数据库导出：`yoloai.sql`
- 后端示例资源：`MedicineDetection_springboot/files/`
- 演示截图与视频：`docs/`

## 环境要求

- JDK 8
- MySQL 8+
- Python 3.10+
- Node 16+
- FFmpeg
- 微信开发者工具

## 快速启动

1. 导入数据库

```bash
mysql -uroot -proot yoloai < yoloai.sql
```

2. 启动 Flask

```bash
cd MedicineDetection_flask
python main.py
```

3. 启动 Spring Boot

```bash
cd MedicineDetection_springboot
./mvnw spring-boot:run
```

4. 启动 Vue 管理端

```bash
cd MedicineDetection_vue
npm install
npm run dev
```

5. 打开微信开发者工具，导入 `mpweixin`

## 配置说明

### Spring Boot

`MedicineDetection_springboot/src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/yoloai?serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=root
server.port=9999
file.ip=localhost
flask.base-url=http://localhost:5051
```

### Flask

通过环境变量配置：

- `SPRINGBOOT_BASE_URL`：默认 `http://localhost:9999`
- `SPRINGBOOT_UPLOAD_URL`：可选，默认从 Spring Boot 基址推导
- `DEEPSEEK_API_KEY`：可选
- `QWEN_API_KEY`：可选

### Vue

`MedicineDetection_vue/.env.development`

```env
VITE_API_DOMAIN=/
VITE_SOCKET_URL=http://localhost:5051
VITE_SPRINGBOOT_BASE_URL=http://localhost:9999
VITE_FLASK_BASE_URL=http://localhost:5051
```

### 小程序

`mpweixin/miniprogram/app.js`

```js
apiBase: "http://127.0.0.1:9999"
```

## 默认账号

- 管理员：`admin / admin`
- 小程序演示用户：`mini_user`

## 数据说明

- `yoloai.sql` 已包含演示数据，可直接导入使用。
- 商品封面、识别结果图、订单二维码等静态资源已保留在仓库中。
- 公开部署时，请把真实 API Key 改成环境变量。

## 预览资源

- `docs/medicine-promo.mp4`
- `docs/promo-frame-0.png`
- `docs/promo-frame-108.png`
- `docs/promo-frame-180.png`

## 备注

- Vue 前端的后端地址和 Flask 地址已集中到 `src/utils/runtime.ts`。
- 小程序 AI 设置页可自行切换服务地址、模型与密钥。
