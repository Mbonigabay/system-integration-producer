package dev.mbonigaba.system_integration_producer.model;

import java.io.Serializable;

public record Product(
    String sku,
    String name,
    Double price,
    Integer quantity,
    String category
) implements Serializable {}