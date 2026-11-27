package com.example.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.example.contract.shipping.ShippingCommand;
import com.example.grpc.account.AccountServiceGrpc;

import io.micrometer.core.instrument.binder.MeterBinder;

@SpringBootApplication
@EnableScheduling
@EnableJpaAuditing
@ImportGrpcClients(target = "account", types = AccountServiceGrpc.AccountServiceBlockingStub.class)
public class InventoryApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryApplication.class, args);
	}

	@Bean
	MeterBinder shippingCreateMax(OutboxEventRepository outboxEventRepository) {
		return registry -> registry.gauge("saga.shipping.create.max", outboxEventRepository,
				repository -> repository.findMaxCountByOrderStatusAndType(OrderStatus.SHIPPING_REQUESTED, ShippingCommand.Create.TYPE));
	}

}
