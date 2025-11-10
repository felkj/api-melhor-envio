package com.api_frete.gft;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.api_frete.gft.domain.services.client")
public class GftApplication {

	public static void main(String[] args) {
		SpringApplication.run(GftApplication.class, args);
	}

}
