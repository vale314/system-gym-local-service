package com.bmastersystemgym.system_gym_web_service.modelo;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "benefit")
public class Benefit implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "benefit_id")
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "membership_id",
            nullable = false, // <- importante si no quieres valores nulos en la base
            unique = true,
            foreignKey = @ForeignKey(name = "fk_membership_benefit")
    )
    private Membership membership;

    @Column(name = "access_to_discounted_products", nullable = false)
    private Boolean accessToDiscountedProducts = false;

    @Column(name = "free_classes", nullable = false)
    private Integer freeClasses = 0;

    @Column(name = "access_to_premium_area", nullable = false)
    private Boolean accessToPremiumArea = false;

    @Column(name = "notes", length = 255)
    private String notes;

    public Benefit() {}

    public Benefit(Membership membership, Boolean accessToDiscountedProducts, Integer freeClasses, Boolean accessToPremiumArea, String notes) {
        this.membership = membership;
        this.accessToDiscountedProducts = accessToDiscountedProducts;
        this.freeClasses = freeClasses;
        this.accessToPremiumArea = accessToPremiumArea;
        this.notes = notes;
    }

    // 🛠️ Getters y Setters

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
    }

    public Boolean getAccessToDiscountedProducts() {
        return accessToDiscountedProducts;
    }

    public void setAccessToDiscountedProducts(Boolean accessToDiscountedProducts) {
        this.accessToDiscountedProducts = accessToDiscountedProducts;
    }

    public Integer getFreeClasses() {
        return freeClasses;
    }

    public void setFreeClasses(Integer freeClasses) {
        this.freeClasses = freeClasses;
    }

    public Boolean getAccessToPremiumArea() {
        return accessToPremiumArea;
    }

    public void setAccessToPremiumArea(Boolean accessToPremiumArea) {
        this.accessToPremiumArea = accessToPremiumArea;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "Benefit{" +
                "id=" + id +
                ", membership=" + membership +
                ", accessToDiscountedProducts=" + accessToDiscountedProducts +
                ", freeClasses=" + freeClasses +
                ", accessToPremiumArea=" + accessToPremiumArea +
                ", notes='" + notes + '\'' +
                '}';
    }
}
