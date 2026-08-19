package com.javashopping.address.controller;

import com.javashopping.address.dto.CreateAddressRequest;
import com.javashopping.address.dto.UpdateAddressRequest;
import com.javashopping.address.service.AddressService;
import com.javashopping.address.vo.AddressVo;
import com.javashopping.common.api.ApiResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public ApiResponse<AddressVo> create(@Valid @RequestBody CreateAddressRequest request) {
        return ApiResponse.success(addressService.create(request));
    }

    @GetMapping
    public ApiResponse<List<AddressVo>> list() {
        return ApiResponse.success(addressService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<AddressVo> getById(@PathVariable Long id) {
        return ApiResponse.success(addressService.getById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<AddressVo> update(@PathVariable Long id, @Valid @RequestBody UpdateAddressRequest request) {
        return ApiResponse.success(addressService.update(id, request));
    }

    @PutMapping("/{id}/default")
    public ApiResponse<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(id);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        addressService.delete(id);
        return ApiResponse.success();
    }
}
