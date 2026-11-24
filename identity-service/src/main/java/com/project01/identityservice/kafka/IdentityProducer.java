package com.project01.identityservice.kafka;

import com.project01.contract.identity.IdentityTopics;
import com.project01.contract.identity.event.AccountVerifiedEvent;
import com.project01.contract.identity.event.NewDeviceLoginEvent;
import com.project01.contract.identity.event.OtpRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class IdentityProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendOtpRequested(OtpRequestedEvent event) {
        kafkaTemplate.send(IdentityTopics.OTP_REQUESTED, event.getUserId(), event);
    }

    public void sendAccountVerified(AccountVerifiedEvent event) {
        kafkaTemplate.send(IdentityTopics.ACCOUNT_VERIFIED, event.getUserId(), event);
    }

    public void sendNewDeviceLogin(NewDeviceLoginEvent event) {
        kafkaTemplate.send(IdentityTopics.NEW_DEVICE_LOGIN, event.getUserId(), event);
    }
}
