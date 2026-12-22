package com.aks.cashback_rewards;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CashbackRewardsApplication {

	public static void main(String[] args) {
		SpringApplication.run(CashbackRewardsApplication.class, args);
	}

}
