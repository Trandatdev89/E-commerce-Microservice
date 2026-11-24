package com.project01.orderservice;

import com.project01.contract.cart.client.CartClient;
import com.project01.contract.identity.client.AccountClient;
import com.project01.contract.payment.client.PaymentClient;
import com.project01.contract.product.client.ProductClient;
import com.project01.contract.profile.client.ProfileClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
// Interface Feign nằm trong các contract module (ngoài package của service) nên phải chỉ định rõ
@EnableFeignClients(clients = {AccountClient.class, ProfileClient.class, ProductClient.class, PaymentClient.class, CartClient.class})
public class OrderServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderServiceApplication.class, args);
	}

}
