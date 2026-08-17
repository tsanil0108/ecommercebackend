package com.ecommerce.entity;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "return_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnItem {

    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "return_id",
            nullable = false
    )
    private ReturnOrder returnOrder;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "order_item_id",
            nullable = false
    )
    private OrderItem orderItem;


    @Column(nullable = false)
    private Integer quantity;


    @Column(length = 500)
    private String reason;
}