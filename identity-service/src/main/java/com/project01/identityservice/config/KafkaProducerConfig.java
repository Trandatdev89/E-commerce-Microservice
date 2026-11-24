package com.project01.identityservice.config;


import com.project01.contract.identity.IdentityTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class KafkaProducerConfig {
    @Bean
    public NewTopic identityTopic() {
        return new NewTopic(IdentityTopics.OTP_REQUESTED, 3, (short) 1);
    }

    @Bean
    public NewTopic accountVerifiedTopic() {
        return new NewTopic(IdentityTopics.ACCOUNT_VERIFIED, 3, (short) 1);
    }

    @Bean
    public NewTopic newDeviceLoginTopic() {
        return new NewTopic(IdentityTopics.NEW_DEVICE_LOGIN, 3, (short) 1);
    }
}
