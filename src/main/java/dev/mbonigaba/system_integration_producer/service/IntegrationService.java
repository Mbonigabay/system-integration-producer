package dev.mbonigaba.system_integration_producer.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.retry.annotation.Retryable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import dev.mbonigaba.system_integration_producer.config.RabbitMQConfig;
import dev.mbonigaba.system_integration_producer.model.Customer;
import dev.mbonigaba.system_integration_producer.model.Product;

import java.util.Arrays;

@Service
@Slf4j
public class IntegrationService {

    private final RestTemplate restTemplate;
    private final RabbitTemplate rabbitTemplate;

    @Value("${mock.api.base-url}")
    private String baseUrl;

    public IntegrationService(RabbitTemplate rabbitTemplate) {
        this.restTemplate = new RestTemplate();
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Requirement: Fetch customer data and publish to customer_data queue.
     * Requirement: Retry failed API calls.
     */
    @Retryable(retryFor = { Exception.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void processCustomers() {
        log.info("Fetching customers from CRM...");
        Customer[] customers = restTemplate.getForObject(baseUrl + "/customers", Customer[].class);

        if (customers != null) {
            Arrays.stream(customers).forEach(customer -> {
                rabbitTemplate.convertAndSend(RabbitMQConfig.CUSTOMER_QUEUE, customer);
                log.info("Published Customer to Queue: {}", customer.id());
            });
        }
    }

    /**
     * Requirement: Fetch inventory data and publish to inventory_data queue.
     */
    @Retryable(retryFor = { Exception.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void processInventory() {
        log.info("Fetching inventory from Inventory System...");
        Product[] products = restTemplate.getForObject(baseUrl + "/products", Product[].class);

        if (products != null) {
            Arrays.stream(products).forEach(product -> {
                rabbitTemplate.convertAndSend(RabbitMQConfig.INVENTORY_QUEUE, product);
                log.info("Published Product to Queue: {}", product.sku());
            });
        }
    }

    /**
     * Requirement: Process at least 10,000 records/hour.
     * This scheduled task triggers the sync every minute.
     */
    @Scheduled(fixedRate = 60000)
    public void scheduleSync() {
        try {
            processCustomers();
            processInventory();
        } catch (Exception e) {
            log.error("Sync failed after retries: {}", e.getMessage());
        }
    }
}