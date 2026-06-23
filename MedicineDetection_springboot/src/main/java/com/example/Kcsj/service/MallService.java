package com.example.Kcsj.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.Kcsj.dto.MallRequest;
import com.example.Kcsj.entity.ImgRecords;
import com.example.Kcsj.entity.MedicineOrder;
import com.example.Kcsj.entity.MedicineOrderItem;
import com.example.Kcsj.entity.MedicineProduct;
import com.example.Kcsj.entity.ShoppingCart;
import com.example.Kcsj.mapper.ImgRecordsMapper;
import com.example.Kcsj.mapper.MedicineOrderItemMapper;
import com.example.Kcsj.mapper.MedicineOrderMapper;
import com.example.Kcsj.mapper.MedicineProductMapper;
import com.example.Kcsj.mapper.ShoppingCartMapper;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.DecodeHintType;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.NotFoundException;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MallService {
    private static final String DEFAULT_USERNAME = "mini_user";
    private static final String STATUS_PENDING_PAYMENT = "待支付";
    private static final String STATUS_PENDING_REVIEW = "待审核";
    private static final String STATUS_PENDING_SHIP = "待发货";
    private static final String STATUS_SHIPPED = "已发货";
    private static final String STATUS_FINISHED = "已完成";
    private static final String STATUS_REJECTED = "已拒绝";

    @Resource
    private MedicineProductMapper medicineProductMapper;
    @Resource
    private ShoppingCartMapper shoppingCartMapper;
    @Resource
    private MedicineOrderMapper medicineOrderMapper;
    @Resource
    private MedicineOrderItemMapper medicineOrderItemMapper;
    @Resource
    private ImgRecordsMapper imgRecordsMapper;

    @Value("${server.port}")
    private String port;

    @Value("${file.ip}")
    private String ip;

    @Value("${flask.base-url:http://localhost:5051}")
    private String flaskBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<String> listSymptoms() {
        List<MedicineProduct> products = medicineProductMapper.selectList(Wrappers.<MedicineProduct>lambdaQuery().orderByAsc(MedicineProduct::getId));
        Set<String> symptoms = new LinkedHashSet<>();
        for (MedicineProduct product : products) {
            if (StrUtil.isBlank(product.getSymptomTags())) {
                continue;
            }
            Arrays.stream(product.getSymptomTags().split(","))
                    .map(String::trim)
                    .filter(StrUtil::isNotBlank)
                    .forEach(symptoms::add);
        }
        return new ArrayList<>(symptoms);
    }

    public List<Map<String, Object>> listProducts(String keyword, String symptom, boolean featuredOnly) {
        List<MedicineProduct> products = medicineProductMapper.selectList(Wrappers.<MedicineProduct>lambdaQuery().orderByDesc(MedicineProduct::getFeatured).orderByAsc(MedicineProduct::getId));
        return filterProducts(products, keyword, symptom, featuredOnly).stream().map(this::toProductCard).collect(Collectors.toList());
    }

    public Map<String, Object> recommend(String keyword, String symptom) {
        List<MedicineProduct> products = medicineProductMapper.selectList(Wrappers.<MedicineProduct>lambdaQuery().orderByDesc(MedicineProduct::getFeatured).orderByAsc(MedicineProduct::getId));
        List<MedicineProduct> filtered = filterProducts(products, keyword, symptom, false);
        if (filtered.isEmpty()) {
            filtered = filterProducts(products, "", "", true);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("keyword", keyword);
        result.put("symptom", symptom);
        result.put("source", StrUtil.isNotBlank(symptom) ? "symptom" : "keyword");
        result.put("summary", buildRecommendSummary(keyword, symptom, filtered.size()));
        result.put("products", filtered.stream().map(this::toProductCard).collect(Collectors.toList()));
        return result;
    }

    public Map<String, Object> recommendByPhoto(MallRequest.PhotoRecommendRequest request) {
        if (request == null || StrUtil.isBlank(request.getInputImg())) {
            throw new RuntimeException("请先上传中药图片");
        }
        JSONObject flaskResponse = callPredictApi(request);
        List<String> labels = JSONArray.parseArray(String.valueOf(flaskResponse.get("label")), String.class);
        List<MedicineProduct> matchedProducts = findProductsByLabels(labels);
        if (matchedProducts.isEmpty()) {
            matchedProducts = filterProducts(medicineProductMapper.selectList(null), "", "", true);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("source", "photo");
        result.put("summary", "YOLO 已识别到 " + labels.size() + " 味中药，已为你匹配商城可购药材。");
        result.put("detectedLabels", labels);
        result.put("products", matchedProducts.stream().map(this::toProductCard).collect(Collectors.toList()));
        result.put("prediction", buildPredictionInfo(flaskResponse));
        return result;
    }

    @Transactional
    public void addCart(MallRequest.AddCartRequest request) {
        String username = normalizeUsername(request == null ? null : request.getUsername());
        if (request == null || request.getProductId() == null) {
            throw new RuntimeException("缺少药品信息");
        }
        MedicineProduct product = requireProduct(request.getProductId());
        int quantity = request.getQuantity() == null || request.getQuantity() < 1 ? 1 : request.getQuantity();
        ShoppingCart existing = shoppingCartMapper.selectOne(Wrappers.<ShoppingCart>lambdaQuery()
                .eq(ShoppingCart::getUsername, username)
                .eq(ShoppingCart::getProductId, product.getId()));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            existing.setSelected(1);
            shoppingCartMapper.updateById(existing);
            return;
        }
        ShoppingCart cart = new ShoppingCart();
        cart.setUsername(username);
        cart.setProductId(product.getId());
        cart.setQuantity(quantity);
        cart.setSelected(1);
        shoppingCartMapper.insert(cart);
    }

    public List<Map<String, Object>> getCart(String username) {
        String normalizedUsername = normalizeUsername(username);
        List<ShoppingCart> carts = shoppingCartMapper.selectList(Wrappers.<ShoppingCart>lambdaQuery()
                .eq(ShoppingCart::getUsername, normalizedUsername)
                .orderByDesc(ShoppingCart::getId));
        if (carts.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Integer, MedicineProduct> productMap = medicineProductMapper.selectBatchIds(carts.stream().map(ShoppingCart::getProductId).distinct().collect(Collectors.toList()))
                .stream()
                .collect(Collectors.toMap(MedicineProduct::getId, item -> item));
        List<Map<String, Object>> result = new ArrayList<>();
        for (ShoppingCart cart : carts) {
            MedicineProduct product = productMap.get(cart.getProductId());
            if (product == null) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", cart.getId());
            row.put("productId", product.getId());
            row.put("quantity", cart.getQuantity());
            row.put("selected", cart.getSelected());
            row.put("lineTotal", product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())).setScale(2, RoundingMode.HALF_UP));
            row.put("product", toProductCard(product));
            result.add(row);
        }
        return result;
    }

    @Transactional
    public void updateCart(MallRequest.UpdateCartRequest request) {
        if (request == null || request.getId() == null) {
            throw new RuntimeException("购物车项不存在");
        }
        ShoppingCart cart = shoppingCartMapper.selectById(request.getId());
        if (cart == null) {
            throw new RuntimeException("购物车项不存在");
        }
        if (request.getQuantity() != null) {
            cart.setQuantity(Math.max(request.getQuantity(), 1));
        }
        if (request.getSelected() != null) {
            cart.setSelected(request.getSelected() == 0 ? 0 : 1);
        }
        shoppingCartMapper.updateById(cart);
    }

    @Transactional
    public void deleteCart(Integer id) {
        if (id == null) {
            throw new RuntimeException("购物车项不存在");
        }
        shoppingCartMapper.deleteById(id);
    }

    @Transactional
    public Map<String, Object> createOrder(MallRequest.CreateOrderRequest request) {
        if (request == null) {
            throw new RuntimeException("订单参数不能为空");
        }
        if (StrUtil.isBlank(request.getReceiverName()) || StrUtil.isBlank(request.getPhone()) || StrUtil.isBlank(request.getAddress())) {
            throw new RuntimeException("请完整填写收货信息");
        }

        List<OrderLine> orderLines = resolveOrderLines(request);
        if (orderLines.isEmpty()) {
            throw new RuntimeException("没有可下单的药品");
        }

        String username = normalizeUsername(request.getUsername());
        String orderNo = "ZY" + DateUtil.format(new Date(), "yyyyMMddHHmmss") + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase(Locale.ROOT);
        BigDecimal totalAmount = orderLines.stream()
                .map(line -> line.product.getPrice().multiply(BigDecimal.valueOf(line.quantity)))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        RiskResult riskResult = buildRiskResult(orderLines, request.getSymptom(), request.getRemark());
        String payCodeText = "WECHAT-PAY-" + orderNo;

        MedicineOrder order = new MedicineOrder();
        order.setOrderNo(orderNo);
        order.setUsername(username);
        order.setReceiverName(request.getReceiverName());
        order.setPhone(request.getPhone());
        order.setAddress(request.getAddress());
        order.setStatus(STATUS_PENDING_PAYMENT);
        order.setTotalAmount(totalAmount);
        order.setPayCodeText(payCodeText);
        order.setPayQrUrl(buildQrCodeUrl(payCodeText));
        order.setRiskLevel(riskResult.level);
        order.setRiskSummary(riskResult.summary);
        order.setRejectReason("");
        medicineOrderMapper.insert(order);

        for (OrderLine line : orderLines) {
            String unlockToken = IdUtil.fastSimpleUUID();
            String qrCodeText = "unlock:" + orderNo + ":" + unlockToken;
            MedicineOrderItem item = new MedicineOrderItem();
            item.setOrderId(order.getId());
            item.setProductId(line.product.getId());
            item.setProductName(line.product.getName());
            item.setSpec(line.product.getSpec());
            item.setPrice(line.product.getPrice());
            item.setQuantity(line.quantity);
            item.setTaboo(line.product.getTaboo());
            item.setLocationCode(line.product.getLocationCode());
            item.setUnlockStatus("未解锁");
            item.setUnlockToken(unlockToken);
            item.setQrCodeText(qrCodeText);
            item.setQrCodeUrl(buildQrCodeUrl(qrCodeText));
            medicineOrderItemMapper.insert(item);
        }

        if (request.getCartIds() != null) {
            request.getCartIds().forEach(shoppingCartMapper::deleteById);
        }
        return getOrderDetail(order.getId());
    }

    @Transactional
    public Map<String, Object> payOrder(MallRequest.PayOrderRequest request) {
        if (request == null || request.getOrderId() == null) {
            throw new RuntimeException("订单不存在");
        }
        MedicineOrder order = medicineOrderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        String username = normalizeUsername(request.getUsername());
        if (StrUtil.isNotBlank(request.getUsername()) && !Objects.equals(order.getUsername(), username)) {
            throw new RuntimeException("该订单不属于当前用户");
        }
        if (!STATUS_PENDING_PAYMENT.equals(order.getStatus())) {
            return buildOrderView(order, true);
        }
        order.setStatus(STATUS_PENDING_REVIEW);
        medicineOrderMapper.updateById(order);
        return buildOrderView(medicineOrderMapper.selectById(order.getId()), true);
    }

    public List<Map<String, Object>> listOrders(String username, String status) {
        LambdaQueryWrapper<MedicineOrder> wrapper = Wrappers.<MedicineOrder>lambdaQuery()
                .orderByDesc(MedicineOrder::getId);
        if (StrUtil.isNotBlank(username)) {
            wrapper.eq(MedicineOrder::getUsername, normalizeUsername(username));
        }
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(MedicineOrder::getStatus, status);
        }
        List<MedicineOrder> orders = medicineOrderMapper.selectList(wrapper);
        return orders.stream().map(order -> buildOrderView(order, true)).collect(Collectors.toList());
    }

    public Map<String, Object> getOrderDetail(Integer orderId) {
        MedicineOrder order = medicineOrderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        return buildOrderView(order, true);
    }

    @Transactional
    public Map<String, Object> unlockOrderItem(MallRequest.UnlockRequest request) {
        if (request == null || StrUtil.isBlank(request.getScanContent())) {
            throw new RuntimeException("请先扫码药盒二维码");
        }
        String token = parseToken(request.getScanContent());
        MedicineOrderItem item = medicineOrderItemMapper.selectOne(Wrappers.<MedicineOrderItem>lambdaQuery()
                .eq(MedicineOrderItem::getUnlockToken, token));
        if (item == null) {
            throw new RuntimeException("二维码无效或已失效");
        }
        MedicineOrder order = medicineOrderMapper.selectById(item.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        String username = normalizeUsername(request.getUsername());
        if (StrUtil.isNotBlank(request.getUsername()) && !Objects.equals(order.getUsername(), username)) {
            throw new RuntimeException("该药盒不属于当前订单用户");
        }
        if ("已解锁".equals(item.getUnlockStatus())) {
            return buildOrderView(order, true);
        }
        item.setUnlockStatus("已解锁");
        item.setUnlockTime(new Date());
        medicineOrderItemMapper.updateById(item);

        List<MedicineOrderItem> items = listOrderItems(order.getId());
        boolean allUnlocked = items.stream().allMatch(orderItem -> "已解锁".equals(orderItem.getUnlockStatus()));
        if (allUnlocked && STATUS_SHIPPED.equals(order.getStatus())) {
            order.setStatus(STATUS_FINISHED);
            medicineOrderMapper.updateById(order);
        }
        return buildOrderView(medicineOrderMapper.selectById(order.getId()), true);
    }

    @Transactional
    public Map<String, Object> unlockOrderItemByImage(String username, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请先上传二维码图片");
        }
        MallRequest.UnlockRequest request = new MallRequest.UnlockRequest();
        request.setUsername(username);
        request.setScanContent(decodeQrContent(file));
        return unlockOrderItem(request);
    }

    public List<Map<String, Object>> listReviewOrders() {
        List<String> statuses = Arrays.asList(STATUS_PENDING_REVIEW, STATUS_REJECTED);
        return medicineOrderMapper.selectList(Wrappers.<MedicineOrder>lambdaQuery()
                        .in(MedicineOrder::getStatus, statuses)
                        .orderByDesc(MedicineOrder::getId))
                .stream()
                .map(order -> buildOrderView(order, true))
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> reviewOrder(MallRequest.ReviewOrderRequest request) {
        if (request == null || request.getOrderId() == null || request.getApproved() == null) {
            throw new RuntimeException("审核参数不完整");
        }
        MedicineOrder order = medicineOrderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        order.setReviewTime(new Date());
        if (Boolean.TRUE.equals(request.getApproved())) {
            order.setStatus(STATUS_PENDING_SHIP);
            order.setRejectReason("");
        } else {
            if (StrUtil.isBlank(request.getRejectReason())) {
                throw new RuntimeException("请填写驳回原因");
            }
            order.setStatus(STATUS_REJECTED);
            order.setRejectReason(request.getRejectReason());
        }
        medicineOrderMapper.updateById(order);
        return buildOrderView(order, true);
    }

    public List<Map<String, Object>> listPickingOrders() {
        List<String> statuses = Arrays.asList(STATUS_PENDING_SHIP, STATUS_SHIPPED, STATUS_FINISHED);
        return medicineOrderMapper.selectList(Wrappers.<MedicineOrder>lambdaQuery()
                        .in(MedicineOrder::getStatus, statuses)
                        .orderByDesc(MedicineOrder::getId))
                .stream()
                .map(order -> buildOrderView(order, true))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> listDispenseOrders() {
        return medicineOrderMapper.selectList(Wrappers.<MedicineOrder>lambdaQuery()
                        .eq(MedicineOrder::getStatus, STATUS_PENDING_SHIP)
                        .orderByDesc(MedicineOrder::getId))
                .stream()
                .map(order -> buildOrderView(order, true))
                .collect(Collectors.toList());
    }

    public List<String> listAdminCategories() {
        return medicineProductMapper.selectList(Wrappers.<MedicineProduct>lambdaQuery()
                        .select(MedicineProduct::getCategory)
                        .orderByAsc(MedicineProduct::getCategory))
                .stream()
                .map(MedicineProduct::getCategory)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }

    public Map<String, Object> listAdminProducts(Integer pageNum, Integer pageSize, String keyword, String category, Integer featured) {
        LambdaQueryWrapper<MedicineProduct> wrapper = Wrappers.<MedicineProduct>lambdaQuery()
                .orderByDesc(MedicineProduct::getFeatured)
                .orderByDesc(MedicineProduct::getId);
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(item -> item.like(MedicineProduct::getName, keyword)
                    .or().like(MedicineProduct::getAliasName, keyword)
                    .or().like(MedicineProduct::getDetectName, keyword)
                    .or().like(MedicineProduct::getCategory, keyword)
                    .or().like(MedicineProduct::getLocationCode, keyword)
                    .or().like(MedicineProduct::getSymptomTags, keyword)
                    .or().like(MedicineProduct::getDescription, keyword));
        }
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(MedicineProduct::getCategory, category);
        }
        if (featured != null && (featured == 0 || featured == 1)) {
            wrapper.eq(MedicineProduct::getFeatured, featured);
        }
        Page<MedicineProduct> productPage = medicineProductMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", productPage.getRecords().stream().map(this::toAdminProductView).collect(Collectors.toList()));
        result.put("total", productPage.getTotal());
        result.put("pageNum", productPage.getCurrent());
        result.put("pageSize", productPage.getSize());
        result.put("pages", productPage.getPages());
        return result;
    }

    @Transactional
    public Map<String, Object> createAdminProduct(MallRequest.ProductSaveRequest request) {
        MedicineProduct product = new MedicineProduct();
        fillProduct(product, request);
        product.setCreateTime(new Date());
        medicineProductMapper.insert(product);
        return toAdminProductView(medicineProductMapper.selectById(product.getId()));
    }

    @Transactional
    public Map<String, Object> updateAdminProduct(Integer id, MallRequest.ProductSaveRequest request) {
        MedicineProduct product = requireProduct(id);
        fillProduct(product, request);
        medicineProductMapper.updateById(product);
        return toAdminProductView(medicineProductMapper.selectById(id));
    }

    @Transactional
    public void deleteAdminProduct(Integer id) {
        MedicineProduct product = requireProduct(id);
        shoppingCartMapper.delete(Wrappers.<ShoppingCart>lambdaQuery().eq(ShoppingCart::getProductId, product.getId()));
        medicineProductMapper.deleteById(product.getId());
    }

    @Transactional
    public Map<String, Object> verifyDispense(MallRequest.VerifyDispenseRequest request) {
        if (request == null || request.getOrderId() == null || request.getMatched() == null) {
            throw new RuntimeException("复核参数不完整");
        }
        MedicineOrder order = medicineOrderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!Boolean.TRUE.equals(request.getMatched())) {
            throw new RuntimeException("配货单与实物不一致，请重新核对后再发货");
        }
        if (StrUtil.isBlank(request.getShippingNo())) {
            throw new RuntimeException("请填写物流单号");
        }
        order.setShippingNo(request.getShippingNo());
        order.setShipTime(new Date());
        order.setStatus(STATUS_SHIPPED);
        medicineOrderMapper.updateById(order);
        return buildOrderView(order, true);
    }

    public byte[] generateQrCode(String text, int size) throws WriterException, IOException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        BitMatrix matrix = new MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    private JSONObject callPredictApi(MallRequest.PhotoRecommendRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JSONObject body = new JSONObject();
        body.put("username", normalizeUsername(request.getUsername()));
        body.put("weight", StrUtil.isBlank(request.getWeight()) ? "best.pt" : request.getWeight());
        body.put("conf", StrUtil.isBlank(request.getConf()) ? "0.4" : request.getConf());
        body.put("startTime", DateUtil.formatDateTime(new Date()));
        body.put("inputImg", request.getInputImg());
        body.put("ai", "");
        HttpEntity<JSONObject> requestEntity = new HttpEntity<>(body, headers);
        String response = restTemplate.postForObject(flaskBaseUrl + "/predictImg", requestEntity, String.class);
        JSONObject result = JSONObject.parseObject(response);
        if (!Objects.equals(result.getInteger("status"), 200)) {
            throw new RuntimeException(result.getString("message"));
        }
        saveRecognitionRecord(body, result);
        return result;
    }

    private void saveRecognitionRecord(JSONObject body, JSONObject result) {
        ImgRecords imgRecords = new ImgRecords();
        imgRecords.setWeight(body.getString("weight"));
        imgRecords.setConf(body.getString("conf"));
        imgRecords.setInputImg(body.getString("inputImg"));
        imgRecords.setUsername(body.getString("username"));
        imgRecords.setStartTime(body.getString("startTime"));
        imgRecords.setAi("商城识别");
        imgRecords.setLable(String.valueOf(result.get("label")));
        imgRecords.setConfidence(String.valueOf(result.get("confidence")));
        imgRecords.setAllTime(String.valueOf(result.get("allTime")));
        imgRecords.setOutImg(String.valueOf(result.get("outImg")));
        imgRecords.setSuggestion("商城拍照识别已完成，已同步推荐可购买的中药药材。");
        imgRecordsMapper.insert(imgRecords);
    }

    private List<MedicineProduct> findProductsByLabels(List<String> labels) {
        if (labels == null || labels.isEmpty()) {
            return Collections.emptyList();
        }
        List<MedicineProduct> products = medicineProductMapper.selectList(Wrappers.<MedicineProduct>lambdaQuery().orderByDesc(MedicineProduct::getFeatured).orderByAsc(MedicineProduct::getId));
        Set<String> lowerLabels = labels.stream().filter(StrUtil::isNotBlank).map(String::trim).collect(Collectors.toSet());
        List<MedicineProduct> matched = products.stream()
                .filter(product -> lowerLabels.contains(product.getDetectName()) || lowerLabels.contains(product.getName()) || lowerLabels.contains(product.getAliasName()))
                .collect(Collectors.toList());
        if (!matched.isEmpty()) {
            return matched;
        }
        return products.stream()
                .filter(product -> labels.stream().anyMatch(label ->
                        StrUtil.containsIgnoreCase(product.getName(), label)
                                || StrUtil.containsIgnoreCase(product.getDetectName(), label)
                                || StrUtil.containsIgnoreCase(product.getAliasName(), label)))
                .collect(Collectors.toList());
    }

    private List<MedicineProduct> filterProducts(List<MedicineProduct> products, String keyword, String symptom, boolean featuredOnly) {
        return products.stream()
                .filter(product -> !featuredOnly || Objects.equals(product.getFeatured(), 1))
                .filter(product -> matchKeyword(product, keyword))
                .filter(product -> matchSymptom(product, symptom))
                .collect(Collectors.toList());
    }

    private boolean matchKeyword(MedicineProduct product, String keyword) {
        if (StrUtil.isBlank(keyword)) {
            return true;
        }
        return StrUtil.containsIgnoreCase(product.getName(), keyword)
                || StrUtil.containsIgnoreCase(product.getAliasName(), keyword)
                || StrUtil.containsIgnoreCase(product.getDetectName(), keyword)
                || StrUtil.containsIgnoreCase(product.getCategory(), keyword)
                || StrUtil.containsIgnoreCase(product.getDescription(), keyword);
    }

    private boolean matchSymptom(MedicineProduct product, String symptom) {
        if (StrUtil.isBlank(symptom)) {
            return true;
        }
        return StrUtil.containsIgnoreCase(product.getSymptomTags(), symptom)
                || StrUtil.containsIgnoreCase(product.getDescription(), symptom)
                || StrUtil.containsIgnoreCase(product.getName(), symptom);
    }

    private String buildRecommendSummary(String keyword, String symptom, int total) {
        if (StrUtil.isNotBlank(symptom)) {
            return "已根据症状“" + symptom + "”为你筛选出 " + total + " 款中药推荐。";
        }
        return "已根据关键词“" + keyword + "”为你找到 " + total + " 款可购买中药。";
    }

    private Map<String, Object> buildPredictionInfo(JSONObject flaskResponse) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("allTime", flaskResponse.getString("allTime"));
        info.put("outImg", flaskResponse.getString("outImg"));
        info.put("confidence", JSONArray.parseArray(String.valueOf(flaskResponse.get("confidence"))));
        return info;
    }

    private MedicineProduct requireProduct(Integer productId) {
        MedicineProduct product = medicineProductMapper.selectById(productId);
        if (product == null) {
            throw new RuntimeException("药品不存在");
        }
        return product;
    }

    private String normalizeUsername(String username) {
        return StrUtil.isBlank(username) ? DEFAULT_USERNAME : username.trim();
    }

    private void fillProduct(MedicineProduct product, MallRequest.ProductSaveRequest request) {
        if (request == null) {
            throw new RuntimeException("药品参数不能为空");
        }
        if (StrUtil.isBlank(request.getName())) {
            throw new RuntimeException("药品名称不能为空");
        }
        if (StrUtil.isBlank(request.getDetectName())) {
            throw new RuntimeException("检测名称不能为空");
        }
        if (StrUtil.isBlank(request.getCategory())) {
            throw new RuntimeException("药品分类不能为空");
        }
        if (StrUtil.isBlank(request.getSpec())) {
            throw new RuntimeException("药品规格不能为空");
        }
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("药品价格不合法");
        }
        if (request.getStock() == null || request.getStock() < 0) {
            throw new RuntimeException("库存数量不合法");
        }
        product.setName(request.getName().trim());
        product.setAliasName(normalizeText(request.getAliasName()));
        product.setDetectName(request.getDetectName().trim());
        product.setCategory(request.getCategory().trim());
        product.setSpec(request.getSpec().trim());
        product.setPrice(request.getPrice().setScale(2, RoundingMode.HALF_UP));
        product.setStock(request.getStock());
        product.setLocationCode(normalizeText(request.getLocationCode()));
        product.setTaboo(normalizeText(request.getTaboo()));
        product.setSymptomTags(normalizeCsvText(request.getSymptomTags()));
        product.setCover(normalizeText(request.getCover()));
        product.setDescription(normalizeText(request.getDescription()));
        product.setFeatured(Objects.equals(request.getFeatured(), 1) ? 1 : 0);
    }

    private String normalizeText(String text) {
        return StrUtil.isBlank(text) ? "" : text.trim();
    }

    private String normalizeCsvText(String text) {
        if (StrUtil.isBlank(text)) {
            return "";
        }
        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .collect(Collectors.joining(","));
    }

    private Map<String, Object> toProductCard(MedicineProduct product) {
        Map<String, Object> card = new LinkedHashMap<>();
        card.put("id", product.getId());
        card.put("name", product.getName());
        card.put("aliasName", product.getAliasName());
        card.put("detectName", product.getDetectName());
        card.put("category", product.getCategory());
        card.put("spec", product.getSpec());
        card.put("price", product.getPrice());
        card.put("stock", product.getStock());
        card.put("locationCode", product.getLocationCode());
        card.put("taboo", product.getTaboo());
        card.put("symptomTags", StrUtil.isBlank(product.getSymptomTags()) ? Collections.emptyList() : Arrays.asList(product.getSymptomTags().split(",")));
        card.put("description", product.getDescription());
        card.put("cover", StrUtil.blankToDefault(product.getCover(), ""));
        card.put("featured", Objects.equals(product.getFeatured(), 1));
        return card;
    }

    private Map<String, Object> toAdminProductView(MedicineProduct product) {
        Map<String, Object> view = new LinkedHashMap<>(toProductCard(product));
        view.put("symptomTagsText", StrUtil.blankToDefault(product.getSymptomTags(), ""));
        view.put("featuredValue", Objects.equals(product.getFeatured(), 1) ? 1 : 0);
        view.put("createTime", product.getCreateTime());
        return view;
    }

    private List<OrderLine> resolveOrderLines(MallRequest.CreateOrderRequest request) {
        List<OrderLine> lines = new ArrayList<>();
        if (request.getCartIds() != null && !request.getCartIds().isEmpty()) {
            List<ShoppingCart> carts = shoppingCartMapper.selectBatchIds(request.getCartIds());
            for (ShoppingCart cart : carts) {
                if (cart == null) {
                    continue;
                }
                lines.add(new OrderLine(requireProduct(cart.getProductId()), Math.max(cart.getQuantity(), 1)));
            }
        }
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (MallRequest.OrderLineRequest item : request.getItems()) {
                if (item == null || item.getProductId() == null) {
                    continue;
                }
                lines.add(new OrderLine(requireProduct(item.getProductId()), Math.max(item.getQuantity() == null ? 1 : item.getQuantity(), 1)));
            }
        }
        Map<Integer, OrderLine> merged = new LinkedHashMap<>();
        for (OrderLine line : lines) {
            merged.compute(line.product.getId(), (key, existing) -> {
                if (existing == null) {
                    return line;
                }
                existing.quantity += line.quantity;
                return existing;
            });
        }
        return new ArrayList<>(merged.values());
    }

    private RiskResult buildRiskResult(List<OrderLine> lines, String symptom, String remark) {
        List<String> warnings = new ArrayList<>();
        boolean highRisk = false;
        Set<String> names = lines.stream().map(line -> line.product.getName()).collect(Collectors.toSet());

        for (OrderLine line : lines) {
            if (StrUtil.isNotBlank(line.product.getTaboo())) {
                warnings.add(line.product.getName() + "：" + line.product.getTaboo());
                if (StrUtil.containsAny(line.product.getTaboo(), "孕", "不宜", "慎用")) {
                    highRisk = true;
                }
            }
        }

        if (StrUtil.containsIgnoreCase(symptom, "孕") || StrUtil.containsIgnoreCase(remark, "孕")) {
            warnings.add("用户描述包含孕期场景，需重点复核活血及温燥类中药。");
            highRisk = true;
        }
        if (names.contains("甘草") && names.contains("人参")) {
            warnings.add("甘草与补气类药材同购时建议控制总量，避免长期自行加量。");
        }
        if (warnings.isEmpty()) {
            warnings.add("暂未发现明显冲突，建议按医嘱或说明书使用。");
        }

        RiskResult result = new RiskResult();
        result.level = highRisk ? "高" : warnings.size() >= 3 ? "中" : "低";
        result.summary = "智能识别风险："
                + warnings.stream().distinct().collect(Collectors.joining("；"));
        return result;
    }

    private Map<String, Object> buildOrderView(MedicineOrder order, boolean withItems) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", order.getId());
        view.put("orderNo", order.getOrderNo());
        view.put("username", order.getUsername());
        view.put("receiverName", order.getReceiverName());
        view.put("phone", order.getPhone());
        view.put("address", order.getAddress());
        view.put("status", order.getStatus());
        view.put("totalAmount", order.getTotalAmount());
        view.put("payCodeText", order.getPayCodeText());
        view.put("payQrUrl", order.getPayQrUrl());
        view.put("riskLevel", order.getRiskLevel());
        view.put("riskSummary", order.getRiskSummary());
        view.put("rejectReason", order.getRejectReason());
        view.put("shippingNo", order.getShippingNo());
        view.put("reviewTime", order.getReviewTime());
        view.put("shipTime", order.getShipTime());
        view.put("createTime", order.getCreateTime());
        if (withItems) {
            List<Map<String, Object>> items = listOrderItems(order.getId()).stream().map(this::toOrderItemView).collect(Collectors.toList());
            view.put("items", items);
            long unlockedCount = items.stream().filter(item -> "已解锁".equals(item.get("unlockStatus"))).count();
            view.put("unlockProgress", unlockedCount + "/" + items.size());
        }
        return view;
    }

    private List<MedicineOrderItem> listOrderItems(Integer orderId) {
        return medicineOrderItemMapper.selectList(Wrappers.<MedicineOrderItem>lambdaQuery()
                .eq(MedicineOrderItem::getOrderId, orderId)
                .orderByAsc(MedicineOrderItem::getId));
    }

    private Map<String, Object> toOrderItemView(MedicineOrderItem item) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", item.getId());
        view.put("orderId", item.getOrderId());
        view.put("productId", item.getProductId());
        view.put("productName", item.getProductName());
        view.put("spec", item.getSpec());
        view.put("price", item.getPrice());
        view.put("quantity", item.getQuantity());
        view.put("taboo", item.getTaboo());
        view.put("locationCode", item.getLocationCode());
        view.put("unlockStatus", item.getUnlockStatus());
        view.put("unlockTime", item.getUnlockTime());
        view.put("qrCodeText", item.getQrCodeText());
        view.put("qrCodeUrl", item.getQrCodeUrl());
        return view;
    }

    private String parseToken(String scanContent) {
        if (StrUtil.startWith(scanContent, "unlock:")) {
            String[] parts = scanContent.split(":");
            return parts[parts.length - 1];
        }
        return scanContent.trim();
    }

    private String decodeQrContent(MultipartFile file) {
        try {
            BufferedImage image = ImageIO.read(file.getInputStream());
            if (image == null) {
                throw new RuntimeException("二维码图片无法读取");
            }
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image)));
            Map<DecodeHintType, Object> hints = new HashMap<>();
            hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            hints.put(DecodeHintType.POSSIBLE_FORMATS, Collections.singletonList(BarcodeFormat.QR_CODE));
            String content = new MultiFormatReader().decode(bitmap, hints).getText();
            if (StrUtil.isBlank(content)) {
                throw new RuntimeException("未识别到二维码内容");
            }
            return content.trim();
        } catch (NotFoundException e) {
            throw new RuntimeException("没有识别到有效二维码，请换一张更清晰的图片");
        } catch (IOException e) {
            throw new RuntimeException("读取二维码图片失败");
        }
    }

    private String buildQrCodeUrl(String text) {
        return "http://" + ip + ":" + port + "/mall/qrcode?text=" + encodeText(text);
    }

    private String encodeText(String text) {
        try {
            return URLEncoder.encode(text, "UTF-8");
        } catch (Exception e) {
            return text;
        }
    }

    private static class OrderLine {
        private final MedicineProduct product;
        private int quantity;

        private OrderLine(MedicineProduct product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }
    }

    private static class RiskResult {
        private String level;
        private String summary;
    }
}
