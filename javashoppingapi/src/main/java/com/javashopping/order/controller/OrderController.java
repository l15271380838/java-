package com.javashopping.order.controller;

import com.javashopping.common.api.ApiResponse;
import com.javashopping.order.dto.CreateOrderRequest;
import com.javashopping.order.service.OrderService;
import com.javashopping.order.vo.OrderPreviewVo;
import com.javashopping.order.vo.OrderVo;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/preview")
    public ApiResponse<OrderPreviewVo> preview() {
        return ApiResponse.success(orderService.preview());
    }

    @PostMapping
    public ApiResponse<OrderVo> create(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.success(orderService.create(request));
    }

    @GetMapping
    public ApiResponse<List<OrderVo>> list() {
        return ApiResponse.success(orderService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderVo> getById(@PathVariable Long id) {
        return ApiResponse.success(orderService.getById(id));
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return ApiResponse.success();
    }
}
