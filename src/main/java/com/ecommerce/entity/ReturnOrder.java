package com.ecommerce.entity;

import com.ecommerce.enums.ReturnStatus;

import jakarta.persistence.*;

import lombok.*;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "returns")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnOrder {

    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "order_id",
            nullable = false
    )
    private Order order;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private User user;


    @Column(
            nullable = false,
            length = 1000
    )
    private String reason;


    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(
            nullable = false,
            length = 30
    )
    private ReturnStatus status =
            ReturnStatus.REQUESTED;


    @Column(
            precision = 12,
            scale = 2
    )
    private BigDecimal refundAmount;


    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;


    @UpdateTimestamp
    private LocalDateTime updatedAt;


    @ToString.Exclude
    @Builder.Default
    @OneToMany(
            mappedBy = "returnOrder",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<ReturnItem> items =
            new ArrayList<>();
}