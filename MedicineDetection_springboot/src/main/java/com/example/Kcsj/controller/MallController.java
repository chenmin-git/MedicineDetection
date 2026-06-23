package com.example.Kcsj.controller;

import com.example.Kcsj.common.Result;
import com.example.Kcsj.dto.MallRequest;
import com.example.Kcsj.service.MallService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@RestController
@RequestMapping("/mall")
public class MallController {
    @Resource
    private MallService mallService;

    @GetMapping("/symptoms")
    public Result<?> listSymptoms() {
        return Result.success(mallService.listSymptoms());
    }

    @GetMapping("/products")
    public Result<?> listProducts(@RequestParam(defaultValue = "") String keyword,
                                  @RequestParam(defaultValue = "") String symptom,
                                  @RequestParam(defaultValue = "0") Integer featured) {
        return Result.success(mallService.listProducts(keyword, symptom, featured == 1));
    }

    @GetMapping("/recommend")
    public Result<?> recommend(@RequestParam(defaultValue = "") String keyword,
                               @RequestParam(defaultValue = "") String symptom) {
        return Result.success(mallService.recommend(keyword, symptom));
    }

    @PostMapping("/recommend/photo")
    public Result<?> recommendByPhoto(@RequestBody MallRequest.PhotoRecommendRequest request) {
        try {
            return Result.success(mallService.recommendByPhoto(request));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @GetMapping("/cart")
    public Result<?> getCart(@RequestParam(defaultValue = "mini_user") String username) {
        return Result.success(mallService.getCart(username));
    }

    @PostMapping("/cart/add")
    public Result<?> addCart(@RequestBody MallRequest.AddCartRequest request) {
        try {
            mallService.addCart(request);
            return Result.success();
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @PostMapping("/cart/update")
    public Result<?> updateCart(@RequestBody MallRequest.UpdateCartRequest request) {
        try {
            mallService.updateCart(request);
            return Result.success();
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @DeleteMapping("/cart/{id}")
    public Result<?> deleteCart(@PathVariable Integer id) {
        try {
            mallService.deleteCart(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @PostMapping("/orders/create")
    public Result<?> createOrder(@RequestBody MallRequest.CreateOrderRequest request) {
        try {
            return Result.success(mallService.createOrder(request));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @GetMapping("/orders")
    public Result<?> listOrders(@RequestParam(required = false) String username,
                                @RequestParam(required = false) String status) {
        return Result.success(mallService.listOrders(username, status));
    }

    @GetMapping("/orders/{id}")
    public Result<?> orderDetail(@PathVariable Integer id) {
        try {
            return Result.success(mallService.getOrderDetail(id));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @PostMapping("/orders/pay")
    public Result<?> payOrder(@RequestBody MallRequest.PayOrderRequest request) {
        try {
            return Result.success(mallService.payOrder(request));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @PostMapping("/orders/unlock")
    public Result<?> unlockOrder(@RequestBody MallRequest.UnlockRequest request) {
        try {
            return Result.success(mallService.unlockOrderItem(request));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @PostMapping(value = "/orders/unlock/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<?> unlockOrderByUpload(@RequestParam("file") MultipartFile file,
                                         @RequestParam(required = false) String username) {
        try {
            return Result.success(mallService.unlockOrderItemByImage(username, file));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @GetMapping("/admin/reviews")
    public Result<?> reviewOrders() {
        return Result.success(mallService.listReviewOrders());
    }

    @PostMapping("/admin/reviews")
    public Result<?> reviewOrder(@RequestBody MallRequest.ReviewOrderRequest request) {
        try {
            return Result.success(mallService.reviewOrder(request));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @GetMapping("/admin/picking")
    public Result<?> pickingOrders() {
        return Result.success(mallService.listPickingOrders());
    }

    @GetMapping("/admin/dispense")
    public Result<?> dispenseOrders() {
        return Result.success(mallService.listDispenseOrders());
    }

    @GetMapping("/admin/categories")
    public Result<?> adminCategories() {
        return Result.success(mallService.listAdminCategories());
    }

    @GetMapping("/admin/products")
    public Result<?> adminProducts(@RequestParam(defaultValue = "1") Integer pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                   @RequestParam(defaultValue = "") String keyword,
                                   @RequestParam(defaultValue = "") String category,
                                   @RequestParam(required = false) Integer featured) {
        return Result.success(mallService.listAdminProducts(pageNum, pageSize, keyword, category, featured));
    }

    @PostMapping("/admin/products")
    public Result<?> createAdminProduct(@RequestBody MallRequest.ProductSaveRequest request) {
        try {
            return Result.success(mallService.createAdminProduct(request));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @PutMapping("/admin/products/{id}")
    public Result<?> updateAdminProduct(@PathVariable Integer id, @RequestBody MallRequest.ProductSaveRequest request) {
        try {
            return Result.success(mallService.updateAdminProduct(id, request));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @DeleteMapping("/admin/products/{id}")
    public Result<?> deleteAdminProduct(@PathVariable Integer id) {
        try {
            mallService.deleteAdminProduct(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @PostMapping("/admin/dispense")
    public Result<?> verifyDispense(@RequestBody MallRequest.VerifyDispenseRequest request) {
        try {
            return Result.success(mallService.verifyDispense(request));
        } catch (Exception e) {
            return Result.error("-1", e.getMessage());
        }
    }

    @GetMapping(value = "/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] qrcode(@RequestParam String text, @RequestParam(defaultValue = "260") Integer size) throws Exception {
        return mallService.generateQrCode(text, size);
    }
}
