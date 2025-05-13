package com.bmastersystemgym.system_gym_web_service.modelo;

import jakarta.persistence.*;
        import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "user_membership")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_membership_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membership_id", nullable = false)
    private Membership membership;

    @Column(name = "start_date")
    private LocalDate startDate = null;

    @Column(name = "end_date")
    private LocalDate endDate = null;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @Column(name = "is_payment_confirmed", nullable = false)
    private boolean isPaymentConfirmed = false;

    // Constructors

    public Subscription() {}
    public Subscription(User user, Membership membership, LocalDate startDate, LocalDate endDate) {
        this.user = user;
        this.membership = membership;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean isPaymentConfirmed() {
        return isPaymentConfirmed;
    }

    public void setPaymentConfirmed(boolean paymentConfirmed) {
        isPaymentConfirmed = paymentConfirmed;
    }

    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public Boolean getDeleted() {
        return isDeleted;
    }

    public void setDeleted(Boolean deleted) {
        isDeleted = deleted;
    }

    @Override
    public String toString() {
        return "UserMembership{" +
                "id=" + id +
                ", user=" + (user != null ? user.getId() : null) +
                ", membership=" + (membership != null ? membership.getId() : null) +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", is_active=" + isActive +
                ", is_deleted=" + isDeleted +
                ", is_payment_confirmed=" + isPaymentConfirmed +
                '}';
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Subscription that = (Subscription) o;
        return Objects.equals(id, that.id) && Objects.equals(user, that.user) && Objects.equals(membership, that.membership) && Objects.equals(startDate, that.startDate) && Objects.equals(endDate, that.endDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, user, membership, startDate, endDate);
    }
}
