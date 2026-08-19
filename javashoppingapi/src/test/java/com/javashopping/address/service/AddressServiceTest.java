package com.javashopping.address.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javashopping.auth.security.SecurityUtils;
import com.javashopping.address.dto.CreateAddressRequest;
import com.javashopping.address.entity.UmsUserAddress;
import com.javashopping.address.mapper.UmsUserAddressMapper;
import com.javashopping.common.enums.ErrorCode;
import com.javashopping.common.exception.BusinessException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

    @Mock
    private UmsUserAddressMapper addressMapper;

    @InjectMocks
    private AddressService addressService;

    @Test
    void shouldMarkFirstAddressAsDefault() {
        when(addressMapper.selectCount(any())).thenReturn(0L);
        when(addressMapper.selectOne(any())).thenReturn(buildAddress(1L, 100L, 1));

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            AddressCaptor captor = new AddressCaptor();
            org.mockito.Mockito.doAnswer(invocation -> {
                UmsUserAddress address = invocation.getArgument(0);
                address.setId(1L);
                captor.value = address;
                return 1;
            }).when(addressMapper).insert(any(UmsUserAddress.class));

            var result = addressService.create(new CreateAddressRequest("张三", "13800000000", "浙江", "杭州", "西湖区", "文三路 1 号"));

            assertTrue(captor.value.getIsDefault() == 1);
            assertTrue(result.isDefault());
        }
    }

    @Test
    void shouldClearOtherDefaultsWhenSettingDefault() {
        UmsUserAddress address = buildAddress(8L, 100L, 0);
        when(addressMapper.selectOne(any())).thenReturn(address);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            addressService.setDefault(8L);

            verify(addressMapper).update(any(UmsUserAddress.class), any());
            verify(addressMapper).updateById(address);
            assertEquals(1, address.getIsDefault());
        }
    }

    @Test
    void shouldRejectAccessingAddressOfAnotherUser() {
        when(addressMapper.selectOne(any())).thenReturn(null);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(200L));

            BusinessException exception = assertThrows(BusinessException.class, () -> addressService.getById(9L));

            assertEquals(ErrorCode.ADDRESS_NOT_FOUND, exception.getErrorCode());
        }
    }

    @Test
    void shouldDeleteOwnedAddress() {
        UmsUserAddress address = buildAddress(6L, 100L, 0);
        when(addressMapper.selectOne(any())).thenReturn(address);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            addressService.delete(6L);

            verify(addressMapper).deleteById(6L);
        }
    }

    @Test
    void shouldNotDeleteOtherUsersAddress() {
        when(addressMapper.selectOne(any())).thenReturn(null);

        try (MockedStatic<SecurityUtils> securityUtils = org.mockito.Mockito.mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::currentUserId).thenReturn(Optional.of(100L));

            BusinessException exception = assertThrows(BusinessException.class, () -> addressService.delete(6L));

            assertEquals(ErrorCode.ADDRESS_NOT_FOUND, exception.getErrorCode());
            verify(addressMapper, never()).deleteById(anyLong());
        }
    }

    private UmsUserAddress buildAddress(Long id, Long userId, Integer isDefault) {
        UmsUserAddress address = new UmsUserAddress();
        address.setId(id);
        address.setUserId(userId);
        address.setReceiverName("张三");
        address.setReceiverPhone("13800000000");
        address.setProvince("浙江");
        address.setCity("杭州");
        address.setDistrict("西湖区");
        address.setDetailAddress("文三路 1 号");
        address.setIsDefault(isDefault);
        return address;
    }

    private static class AddressCaptor {
        private UmsUserAddress value;
    }
}
