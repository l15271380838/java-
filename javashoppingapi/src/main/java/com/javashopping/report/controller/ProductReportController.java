package com.javashopping.report.controller;

import com.javashopping.common.api.ApiResponse;
import com.javashopping.report.service.ProductReportService;
import com.javashopping.report.vo.ProductReportVo;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ProductReportController {

    private final ProductReportService productReportService;

    public ProductReportController(ProductReportService productReportService) {
        this.productReportService = productReportService;
    }

    @GetMapping("/products")
    public ApiResponse<ProductReportVo> productReport() {
        return ApiResponse.success(productReportService.productReport());
    }
}
