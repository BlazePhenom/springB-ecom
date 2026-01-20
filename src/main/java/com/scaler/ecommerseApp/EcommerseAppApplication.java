package com.scaler.ecommerseApp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class EcommerseAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcommerseAppApplication.class, args);
	}

}
