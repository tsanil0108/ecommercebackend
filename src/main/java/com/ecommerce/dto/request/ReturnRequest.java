package com.ecommerce.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;


    @NotBlank(message = "Return reason is required")
    private String reason;


    @Valid
    @NotEmpty(
            message =
                    "At least one return item is required"
    )
    private List<ReturnItemRequest> items;


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReturnItemRequest {

        @NotNull(
                message =
                        "Order item ID is required"
        )
        private Long orderItemId;


        @NotNull(
                message =
                        "Return quantity is required"
        )
        @Min(
                value = 1,
                message =
                        "Return quantity must be at least 1"
        )
        private Integer quantity;


        private String reason;
    }
}