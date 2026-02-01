package dev.mbonigaba.system_integration_producer.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String CUSTOMER_QUEUE = "customer_data";
    public static final String INVENTORY_QUEUE = "inventory_data";

    /**
     * Define the Customer Queue
     */
    @Bean
    public Queue customerQueue() {
        return new Queue(CUSTOMER_QUEUE, true); // true = durable
    }

    /**
     * Define the Inventory Queue
     */
    @Bean
    public Queue inventoryQueue() {
        return new Queue(INVENTORY_QUEUE, true);
    }

    /**
     * Requirement: Handle JSON data.
     * This bean tells RabbitTemplate to convert Java Records/Objects 
     * into JSON strings automatically before sending.
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}