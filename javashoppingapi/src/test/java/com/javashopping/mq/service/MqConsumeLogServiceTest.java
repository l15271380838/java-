package com.javashopping.mq.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javashopping.mq.entity.MqConsumeLog;
import com.javashopping.mq.mapper.MqConsumeLogMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
class MqConsumeLogServiceTest {

    @Mock
    private MqConsumeLogMapper consumeLogMapper;

    @Mock
    private Runnable action;

    @Test
    void shouldRunActionWhenMessageIsConsumedFirstTime() {
        MqConsumeLogService consumeLogService = new MqConsumeLogService(consumeLogMapper);
        when(consumeLogMapper.insert(any(MqConsumeLog.class))).thenReturn(1);

        boolean consumed = consumeLogService.consumeOnce(
                "order-cancel-88",
                "ORDER_CANCEL",
                "88",
                "order-cancel-consumer",
                action
        );

        assertTrue(consumed);
        verify(action).run();
    }

    @Test
    void shouldSkipActionWhenMessageWasConsumed() {
        MqConsumeLogService consumeLogService = new MqConsumeLogService(consumeLogMapper);
        when(consumeLogMapper.insert(any(MqConsumeLog.class)))
                .thenThrow(new DuplicateKeyException("duplicated message"));

        boolean consumed = consumeLogService.consumeOnce(
                "order-cancel-88",
                "ORDER_CANCEL",
                "88",
                "order-cancel-consumer",
                action
        );

        assertFalse(consumed);
        verify(action, never()).run();
    }
}
