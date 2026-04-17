package com.example.chinesecostumeevolution.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // 队列名称
    public static final String AI_QUEUE = "ai.queue";
    public static final String AI_EXCHANGE = "ai.exchange";
    public static final String AI_ROUTING_KEY = "ai.routing.key";

    // 创建队列
    @Bean
    public Queue aiQueue() {
        return new Queue(AI_QUEUE, true);
    }

    // 创建交换机
    @Bean
    public DirectExchange aiExchange() {
        return new DirectExchange(AI_EXCHANGE);
    }

    // 绑定队列和交换机
    @Bean
    public Binding aiBinding(Queue aiQueue, DirectExchange aiExchange) {
        return BindingBuilder.bind(aiQueue).to(aiExchange).with(AI_ROUTING_KEY);
    }
}
