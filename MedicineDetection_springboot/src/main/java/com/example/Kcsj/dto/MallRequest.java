package com.example.Kcsj.dto;

import java.util.List;
import java.math.BigDecimal;

public class MallRequest {
    public static class ProductSaveRequest {
        private String name;
        private String aliasName;
        private String detectName;
        private String category;
        private String spec;
        private BigDecimal price;
        private Integer stock;
        private String locationCode;
        private String taboo;
        private String symptomTags;
        private String cover;
        private String description;
        private Integer featured;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getAliasName() {
            return aliasName;
        }

        public void setAliasName(String aliasName) {
            this.aliasName = aliasName;
        }

        public String getDetectName() {
            return detectName;
        }

        public void setDetectName(String detectName) {
            this.detectName = detectName;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getSpec() {
            return spec;
        }

        public void setSpec(String spec) {
            this.spec = spec;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }

        public Integer getStock() {
            return stock;
        }

        public void setStock(Integer stock) {
            this.stock = stock;
        }

        public String getLocationCode() {
            return locationCode;
        }

        public void setLocationCode(String locationCode) {
            this.locationCode = locationCode;
        }

        public String getTaboo() {
            return taboo;
        }

        public void setTaboo(String taboo) {
            this.taboo = taboo;
        }

        public String getSymptomTags() {
            return symptomTags;
        }

        public void setSymptomTags(String symptomTags) {
            this.symptomTags = symptomTags;
        }

        public String getCover() {
            return cover;
        }

        public void setCover(String cover) {
            this.cover = cover;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getFeatured() {
            return featured;
        }

        public void setFeatured(Integer featured) {
            this.featured = featured;
        }
    }

    public static class PhotoRecommendRequest {
        private String username;
        private String inputImg;
        private String weight;
        private String conf;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getInputImg() {
            return inputImg;
        }

        public void setInputImg(String inputImg) {
            this.inputImg = inputImg;
        }

        public String getWeight() {
            return weight;
        }

        public void setWeight(String weight) {
            this.weight = weight;
        }

        public String getConf() {
            return conf;
        }

        public void setConf(String conf) {
            this.conf = conf;
        }
    }

    public static class AddCartRequest {
        private String username;
        private Integer productId;
        private Integer quantity;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public Integer getProductId() {
            return productId;
        }

        public void setProductId(Integer productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }

    public static class UpdateCartRequest {
        private Integer id;
        private Integer quantity;
        private Integer selected;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public Integer getSelected() {
            return selected;
        }

        public void setSelected(Integer selected) {
            this.selected = selected;
        }
    }

    public static class OrderLineRequest {
        private Integer productId;
        private Integer quantity;

        public Integer getProductId() {
            return productId;
        }

        public void setProductId(Integer productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }

    public static class CreateOrderRequest {
        private String username;
        private String receiverName;
        private String phone;
        private String address;
        private String symptom;
        private String remark;
        private List<Integer> cartIds;
        private List<OrderLineRequest> items;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getReceiverName() {
            return receiverName;
        }

        public void setReceiverName(String receiverName) {
            this.receiverName = receiverName;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getSymptom() {
            return symptom;
        }

        public void setSymptom(String symptom) {
            this.symptom = symptom;
        }

        public String getRemark() {
            return remark;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        public List<Integer> getCartIds() {
            return cartIds;
        }

        public void setCartIds(List<Integer> cartIds) {
            this.cartIds = cartIds;
        }

        public List<OrderLineRequest> getItems() {
            return items;
        }

        public void setItems(List<OrderLineRequest> items) {
            this.items = items;
        }
    }

    public static class ReviewOrderRequest {
        private Integer orderId;
        private Boolean approved;
        private String rejectReason;

        public Integer getOrderId() {
            return orderId;
        }

        public void setOrderId(Integer orderId) {
            this.orderId = orderId;
        }

        public Boolean getApproved() {
            return approved;
        }

        public void setApproved(Boolean approved) {
            this.approved = approved;
        }

        public String getRejectReason() {
            return rejectReason;
        }

        public void setRejectReason(String rejectReason) {
            this.rejectReason = rejectReason;
        }
    }

    public static class PayOrderRequest {
        private Integer orderId;
        private String username;

        public Integer getOrderId() {
            return orderId;
        }

        public void setOrderId(Integer orderId) {
            this.orderId = orderId;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }
    }

    public static class VerifyDispenseRequest {
        private Integer orderId;
        private Boolean matched;
        private String shippingNo;

        public Integer getOrderId() {
            return orderId;
        }

        public void setOrderId(Integer orderId) {
            this.orderId = orderId;
        }

        public Boolean getMatched() {
            return matched;
        }

        public void setMatched(Boolean matched) {
            this.matched = matched;
        }

        public String getShippingNo() {
            return shippingNo;
        }

        public void setShippingNo(String shippingNo) {
            this.shippingNo = shippingNo;
        }
    }

    public static class UnlockRequest {
        private String username;
        private String scanContent;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getScanContent() {
            return scanContent;
        }

        public void setScanContent(String scanContent) {
            this.scanContent = scanContent;
        }
    }
}
