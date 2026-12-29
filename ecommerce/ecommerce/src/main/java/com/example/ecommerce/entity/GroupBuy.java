package com.example.ecommerce.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "group_buy")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupBuy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "creator_id")
    private User creator;

    private BigDecimal discountPrice;
    private BigDecimal originalPrice;
    private Integer targetMembers;
    private Integer currentMembers = 1;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private String status; // ACTIVE, COMPLETED, EXPIRED, CANCELLED

    @Column(unique = true)
    private String inviteCode;

    private String groupLink;

    @Transient
    private String fullJoinLink;

    @OneToMany(mappedBy = "groupBuy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GroupBuyMember> members = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (expiresAt == null) {
            expiresAt = createdAt.plusHours(24);
        }
        if (inviteCode == null || inviteCode.isBlank()) {
            inviteCode = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        if (status == null) {
            status = "ACTIVE";
        }
        if (currentMembers == null) {
            currentMembers = 1;
        }
    }

    public boolean isActive() {
        return "ACTIVE".equals(status)
                && expiresAt != null
                && expiresAt.isAfter(LocalDateTime.now());
    }

    public boolean isFull() {
        return targetMembers != null
                && currentMembers != null
                && currentMembers >= targetMembers;
    }

    public int getRemainingSlots() {
        if (targetMembers == null || currentMembers == null) {
            return 0;
        }
        return Math.max(0, targetMembers - currentMembers);
    }

    public double getProgressPercentage() {
        if (targetMembers == null || targetMembers == 0 || currentMembers == null) {
            return 0;
        }
        return (double) currentMembers / targetMembers * 100;
    }

    public String getFullJoinLink() {
        if (fullJoinLink != null && !fullJoinLink.isBlank()) {
            return fullJoinLink;
        }
        if (groupLink != null && !groupLink.isBlank()) {
            return groupLink;
        }
        if (inviteCode == null || product == null || product.getId() == null) {
            return "/group-buy";
        }
        return "/group-buy/join/" + inviteCode + "?productId=" + product.getId();
    }
}
