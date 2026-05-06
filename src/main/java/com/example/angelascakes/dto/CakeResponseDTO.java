package com.example.angelascakes.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Set;

@Data
public class CakeResponseDTO {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private String flavorName;
    private Set<String> decorationNames;
}