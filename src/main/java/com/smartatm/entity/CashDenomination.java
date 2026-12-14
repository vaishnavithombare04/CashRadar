package com.smartatm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Configurable currency denomination master record (e.g., ₹100, ₹200, ₹500).
 * Maps to the 'cash_denominations' table.
 */
@Entity
@Table(name = "cash_denominations")
public class CashDenomination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "denomination_id")
    private Long denominationId;

    @Column(name = "denomination_value", nullable = false, unique = true)
    private Integer denominationValue;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public CashDenomination() {
    }

    public CashDenomination(Integer denominationValue, boolean active) {
        this.denominationValue = denominationValue;
        this.active = active;
    }

    public Long getDenominationId() {
        return denominationId;
    }

    public void setDenominationId(Long denominationId) {
        this.denominationId = denominationId;
    }

    public Integer getDenominationValue() {
        return denominationValue;
    }

    public void setDenominationValue(Integer denominationValue) {
        this.denominationValue = denominationValue;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
