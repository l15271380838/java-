package com.javashopping.mq.service;

import com.javashopping.mq.entity.MqConsumeLog;
import com.javashopping.mq.mapper.MqConsumeLogMapper;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MqConsumeLogService {

    private static final Logger log = LoggerFactory.getLogger(MqConsumeLogService.class);

    private final MqConsumeLogMapper consumeLogMapper;

    public MqConsumeLogService(MqConsumeLogMapper consumeLogMapper) {
        this.consumeLogMapper = consumeLogMapper;
    }

    @Transactional
    public boolean consumeOnce(
            String messageId,
            String messageType,
            String businessKey,
            String consumer,
            Runnable action
    ) {
        MqConsumeLog consumeLog = new MqConsumeLog();
        consumeLog.setMessageId(messageId);
        consumeLog.setMessageType(messageType);
        consumeLog.setBusinessKey(businessKey);
        consumeLog.setConsumer(consumer);
        consumeLog.setConsumedAt(LocalDateTime.now());
        try {
            consumeLogMapper.insert(consumeLog);
        } catch (DuplicateKeyException exception) {
            log.info("Skip duplicated MQ message. messageId={}, messageType={}, consumer={}",
                    messageId, messageType, consumer);
            return false;
        }
        action.run();
        return true;
    }
}
