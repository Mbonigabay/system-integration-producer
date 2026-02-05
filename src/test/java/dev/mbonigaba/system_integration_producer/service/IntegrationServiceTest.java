package dev.mbonigaba.system_integration_producer.service;

import dev.mbonigaba.system_integration_producer.config.RabbitMQConfig;
import dev.mbonigaba.system_integration_producer.model.Customer;
import dev.mbonigaba.system_integration_producer.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IntegrationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private IntegrationService integrationService;

    private static final String BASE_URL = "http://localhost:8080";

    @BeforeEach
    void setUp() {
        // Since IntegrationService creates RestTemplate in constructor,
        // we use ReflectionTestUtils to inject the mock.
        ReflectionTestUtils.setField(integrationService, "restTemplate", restTemplate);
        ReflectionTestUtils.setField(integrationService, "baseUrl", BASE_URL);
    }

    @Test
    void processCustomers_ShouldFetchAndPublish() {
        // Arrange
        Customer[] customers = {
                new Customer("1", "John Doe", "john@example.com", "123 Main St", "ACTIVE")
        };
        when(restTemplate.getForObject(eq(BASE_URL + "/customers"), eq(Customer[].class)))
                .thenReturn(customers);

        // Act
        integrationService.processCustomers();

        // Assert
        verify(rabbitTemplate, times(1)).convertAndSend(eq(RabbitMQConfig.CUSTOMER_QUEUE), eq(customers[0]));
    }

    @Test
    void processInventory_ShouldFetchAndPublish() {
        // Arrange
        Product[] products = {
                new Product("SKU001", "Widget", 29.99, 100, "Gadgets")
        };
        when(restTemplate.getForObject(eq(BASE_URL + "/products"), eq(Product[].class)))
                .thenReturn(products);

        // Act
        integrationService.processInventory();

        // Assert
        verify(rabbitTemplate, times(1)).convertAndSend(eq(RabbitMQConfig.INVENTORY_QUEUE), eq(products[0]));
    }
}
