package com.ruoyi.kefu.mq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 消息生产者 - 发送聊天消息到 RabbitMQ 异步持久化
 */
@Service
public class CsMessageProducer {

    private static final Logger log = LoggerFactory.getLogger(CsMessageProducer.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 异步发送消息到 MQ 队列
     */
    public void sendMessage(Long sessionId, Long senderId, String senderName,
                            String senderType, String contentType, String content) {
        CsMessageDTO dto = new CsMessageDTO(sessionId, senderId, senderName, senderType, contentType, content);
        try {
            rabbitTemplate.convertAndSend(CsRabbitMQConfig.EXCHANGE_CS, CsRabbitMQConfig.ROUTING_KEY_MESSAGE, dto);
        } catch (Exception e) {
            log.error("[MQ] 发送消息失败，降级为同步保存: sessionId={}", sessionId, e);
            // 降级处理：直接返回，让调用方处理
            throw e;
        }
    }
}
