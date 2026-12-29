package com.example.ecommerce.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "group_buy")
@Getter
public class GroupBuy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    private int requiredMembers = 3;
    private double discountPercentage = 15.0;

    @OneToMany(mappedBy = "groupBuy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GroupBuyParticipant> participants = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);
    private boolean isCompleted = false;

    @Enumerated(EnumType.STRING)
    private GroupStatus status = GroupStatus.OPEN;

    @Column(name = "group_link", nullable = true, unique = true)
    private String groupLink;

    @Column(name = "invite_code", nullable = true, unique = true)
    private String inviteCode;

    public enum GroupStatus {
        OPEN, ACTIVE, FULL, ORDERED, COMPLETED, CANCELLED
    }

    @Transient
    private String fullJoinLink;

    public GroupBuy() {
    }

    public GroupBuy(Product product, User creator) {
        this.product = product;
        this.creator = creator;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = this.createdAt.plusHours(24);
        this.participants.add(new GroupBuyParticipant(this, creator));
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (expiresAt == null) {
            expiresAt = createdAt.plusHours(24);
        }
        if (inviteCode == null || inviteCode.isBlank()) {
            inviteCode = (groupLink != null && !groupLink.isBlank())
                    ? groupLink
                    : UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        if (groupLink == null || groupLink.isBlank()) {
            groupLink = inviteCode;
        }
        if (status == null) {
            status = GroupStatus.OPEN;
        }
    }

    @Transient
    public String getFullJoinLink() {
        if (fullJoinLink != null && !fullJoinLink.isBlank()) {
            return fullJoinLink;
        }
        String linkCode = getGroupLink();
        if (linkCode == null || linkCode.isBlank()) {
            return "/group-buy";
        }
        if (product == null || product.getId() == null) {
            return "/group-buy/join/" + linkCode;
        }
        return "/group-buy/join/" + linkCode + "?productId=" + product.getId();
    }

    public void setFullJoinLink(String fullJoinLink) {
        this.fullJoinLink = fullJoinLink;
    }

    public String getInviteCode() {
        return (inviteCode != null && !inviteCode.isBlank()) ? inviteCode : groupLink;
    }

    public String getGroupLink() {
        return (groupLink != null && !groupLink.isBlank()) ? groupLink : inviteCode;
    }

    public boolean isFull() {
        return participants != null && participants.size() >= requiredMembers;
    }

    @Transient
    public boolean isActive() {
        return !isCompleted
                && (status == GroupStatus.OPEN || status == GroupStatus.ACTIVE)
                && (expiresAt == null || expiresAt.isAfter(LocalDateTime.now()));
    }

    @Transient
    public Long getCreatorId() {
        return creator != null ? creator.getId() : null;
    }

    @Transient
    public Long getProductId() {
        return product != null ? product.getId() : null;
    }

    @Transient
    public int getParticipantCount() {
        return participants != null ? participants.size() : 0;
    }

    @Transient
    public int getCurrentMembers() {
        return getParticipantCount();
    }

    @Transient
    public int getTargetMembers() {
        return requiredMembers;
    }

    @Transient
    public int getRemainingSlots() {
        return Math.max(0, requiredMembers - getParticipantCount());
    }

    @Transient
    public double getProgressPercentage() {
        if (requiredMembers == 0) {
            return 0;
        }
        return (double) getParticipantCount() / requiredMembers * 100;
    }

    @Transient
    public boolean getIsCompleted() {
        return isCompleted;
    }

    @Transient
    public boolean isCompleted() {
        return isCompleted;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public void setRequiredMembers(int requiredMembers) {
        this.requiredMembers = requiredMembers;
    }

    public void setDiscountPercentage(double discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public void setParticipants(List<GroupBuyParticipant> participants) {
        this.participants = participants;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public void setIsCompleted(boolean completed) {
        isCompleted = completed;
    }

    public void setStatus(GroupStatus status) {
        this.status = status;
    }

    public void setGroupLink(String groupLink) {
        this.groupLink = groupLink;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }
}
