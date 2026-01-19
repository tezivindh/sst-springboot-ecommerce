package com.example.ecommerce.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AddToCartRequest {
    private String userId;
    private String productId;
    private Integer quantity;
}
