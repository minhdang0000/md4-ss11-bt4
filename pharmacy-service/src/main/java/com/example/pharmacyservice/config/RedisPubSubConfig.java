package com.example.pharmacyservice.config;

import com.example.pharmacyservice.service.PharmacyAlertSubscriber;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

@Configuration
public class RedisPubSubConfig {

    public static final String DEFAULT_CHANNEL = "pharmacy-alerts";

    @Bean
    public ChannelTopic pharmacyAlertsTopic() {
        return new ChannelTopic(DEFAULT_CHANNEL);
    }

    @Bean
    public MessageListenerAdapter alertListenerAdapter(PharmacyAlertSubscriber subscriber) {
        return new MessageListenerAdapter(subscriber, "onMessage");
    }

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            MessageListenerAdapter alertListenerAdapter,
            ChannelTopic pharmacyAlertsTopic
    ) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(alertListenerAdapter, pharmacyAlertsTopic);
        return container;
    }
}
