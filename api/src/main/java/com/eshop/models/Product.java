package com.eshop.models;

import java.math.BigDecimal;

public record Product(
    int id,
    String title,
    String description,
    BigDecimal price,
    String image,
    Integer categoryId,
    String categoryName
) {}