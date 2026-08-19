package com.javashopping.address.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.javashopping.address.dto.CreateAddressRequest;
import com.javashopping.address.dto.UpdateAddressRequest;
import com.javashopping.address.entity.UmsUserAddress;
import com.javashopping.address.mapper.UmsUserAddressMapper;
import com.javashopping.address.vo.AddressVo;
import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressService {

    private final UmsUserAddressMapper addressMapper;

    public AddressService(UmsUserAddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }

    public AddressVo create(CreateAddressRequest request) {
        Long userId = currentUserId();
        boolean firstAddress = addressMapper.selectCount(new LambdaQueryWrapper<UmsUserAddress>()
                .eq(UmsUserAddress::getUserId, userId)) == 0;
        UmsUserAddress address = new UmsUserAddress();
        address.setUserId(userId);
        address.setReceiverName(request.receiverName().trim());
        address.setReceiverPhone(request.receiverPhone().trim());
        address.setProvince(request.province().trim());
        address.setCity(request.city().trim());
        address.setDistrict(request.district().trim());
        address.setDetailAddress(request.detailAddress().trim());
        address.setIsDefault(firstAddress ? 1 : 0);
        addressMapper.insert(address);
        return getById(address.getId());
    }

    public List<AddressVo> list() {
        return addressMapper.selectList(new LambdaQueryWrapper<UmsUserAddress>()
                        .eq(UmsUserAddress::getUserId, currentUserId())
                        .orderByDesc(UmsUserAddress::getIsDefault)
                        .orderByDesc(UmsUserAddress::getId))
                .stream()
                .map(this::toVo)
                .toList();
    }

    public AddressVo getById(Long id) {
        return toVo(getOwnedAddress(id));
    }

    public AddressVo update(Long id, UpdateAddressRequest request) {
        UmsUserAddress address = getOwnedAddress(id);
        address.setReceiverName(request.receiverName().trim());
        address.setReceiverPhone(request.receiverPhone().trim());
        address.setProvince(request.province().trim());
        address.setCity(request.city().trim());
        address.setDistrict(request.district().trim());
        address.setDetailAddress(request.detailAddress().trim());
        addressMapper.updateById(address);
        return getById(id);
    }

    @Transactional
    public void setDefault(Long id) {
        UmsUserAddress address = getOwnedAddress(id);
        clearDefault(address.getUserId());
        address.setIsDefault(1);
        addressMapper.updateById(address);
    }

    public void delete(Long id) {
        UmsUserAddress address = getOwnedAddress(id);
        addressMapper.deleteById(address.getId());
    }

    private UmsUserAddress getOwnedAddress(Long id) {
        UmsUserAddress address = addressMapper.selectOne(new LambdaQueryWrapper<UmsUserAddress>()
                .eq(UmsUserAddress::getId, id)
                .eq(UmsUserAddress::getUserId, currentUserId()));
        if (address == null) {
            throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND, "Address not found");
        }
        return address;
    }

    private void clearDefault(Long userId) {
        UmsUserAddress candidate = new UmsUserAddress();
        candidate.setIsDefault(0);
        addressMapper.update(candidate, new LambdaUpdateWrapper<UmsUserAddress>()
                .eq(UmsUserAddress::getUserId, userId)
                .eq(UmsUserAddress::getIsDefault, 1));
    }

    private AddressVo toVo(UmsUserAddress address) {
        return new AddressVo(
                address.getId(),
                address.getReceiverName(),
                address.getReceiverPhone(),
                address.getProvince(),
                address.getCity(),
                address.getDistrict(),
                address.getDetailAddress(),
                address.getIsDefault() != null && address.getIsDefault() == 1,
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }

    private Long currentUserId() {
        return SecurityUtils.currentUserId()
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "Authentication is required"));
    }
}
