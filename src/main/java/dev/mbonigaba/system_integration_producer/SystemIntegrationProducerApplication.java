package dev.mbonigaba.system_integration_producer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableRetry
public class SystemIntegrationProducerApplication {

	public static void main(String[] args) {
		SpringApplication.run(SystemIntegrationProducerApplication.class, args);
	}

}
