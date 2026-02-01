package dev.mbonigaba.system_integration_producer.model;

import java.io.Serializable;

public record Customer(
        String id,
        String name,
        String email,
        String address,
        String status) implements Serializable {
}
