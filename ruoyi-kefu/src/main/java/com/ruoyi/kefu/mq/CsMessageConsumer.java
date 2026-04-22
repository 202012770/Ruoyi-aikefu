package com.ruoyi.kefu.mq;

import com.ruoyi.kefu.domain.CsMessage;
import com.ruoyi.kefu.service.ICsMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 消息消费者 - 从 RabbitMQ 消费聊天消息并持久化到数据库
 *
 * 这是高并发优化的关键环节：
 * WebSocket 接收消息后立即转发给对方，同时将消息投递到 MQ。
 * 此消费者异步从队列中读取消息写入 MySQL，实现了消息转发与持久化的解耦。
 */
@Component
public class CsMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(CsMessageConsumer.class);

    @Autowired
    private ICsMessageService csMessageService;

    @RabbitListener(queues = CsRabbitMQConfig.QUEUE_MESSAGE_SAVE, concurrency = "3-10")
    public void handleMessage(CsMessageDTO dto) {
        try {
            CsMessage msg = new CsMessage();
            msg.setSessionId(dto.getSessionId());
            msg.setSenderId(dto.getSenderId());
            msg.setSenderName(dto.getSenderName());
            msg.setSenderType(dto.getSenderType());
            msg.setContentType(dto.getContentType());
            msg.setContent(dto.getContent());
            msg.setIsRead("0");
            csMessageService.insertCsMessage(msg);
        } catch (Exception e) {
            log.error("[MQ] 消费消息失败: sessionId={}, content={}", dto.getSessionId(), dto.getContent(), e);
            // RabbitMQ 默认会自动重试，如果持续失败会进入死信队列
            throw e;
        }
    }
}
