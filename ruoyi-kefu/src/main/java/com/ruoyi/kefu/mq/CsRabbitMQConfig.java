package com.ruoyi.kefu.mq;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置
 * 
 * 定义客服模块使用的交换机和队列：
 * 1. cs.message.save - 异步保存聊天消息到数据库
 */
@Configuration
public class CsRabbitMQConfig {

    public static final String EXCHANGE_CS = "cs.exchange";
    public static final String QUEUE_MESSAGE_SAVE = "cs.message.save";
    public static final String ROUTING_KEY_MESSAGE = "cs.message";

    @Bean
    public DirectExchange csExchange() {
        return new DirectExchange(EXCHANGE_CS, true, false);
    }

    @Bean
    public Queue csMessageSaveQueue() {
        return QueueBuilder.durable(QUEUE_MESSAGE_SAVE).build();
    }

    @Bean
    public Binding csMessageBinding(Queue csMessageSaveQueue, DirectExchange csExchange) {
        return BindingBuilder.bind(csMessageSaveQueue).to(csExchange).with(ROUTING_KEY_MESSAGE);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
