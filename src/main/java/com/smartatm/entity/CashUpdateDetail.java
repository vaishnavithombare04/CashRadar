package com.smartatm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Denomination-level breakdown belonging to a single CashUpdate record.
 * Maps to the 'cash_update_details' table.
 */
@Entity
@Table(name = "cash_update_details")
public class CashUpdateDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "detail_id")
    private Long detailId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cash_update_id", nullable = false)
    private CashUpdate cashUpdate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "denomination_id", nullable = false)
    private CashDenomination denomination;

    @Column(name = "note_count", nullable = false)
    private Integer noteCount;

    @Column(name = "estimated_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedAmount;

    public CashUpdateDetail() {
    }

    public Long getDetailId() {
        return detailId;
    }

    public void setDetailId(Long detailId) {
        this.detailId = detailId;
    }

    public CashUpdate getCashUpdate() {
        return cashUpdate;
    }

    public void setCashUpdate(CashUpdate cashUpdate) {
        this.cashUpdate = cashUpdate;
    }

    public CashDenomination getDenomination() {
        return denomination;
    }

    public void setDenomination(CashDenomination denomination) {
        this.denomination = denomination;
    }

    public Integer getNoteCount() {
        return noteCount;
    }

    public void setNoteCount(Integer noteCount) {
        this.noteCount = noteCount;
    }

    public BigDecimal getEstimatedAmount() {
        return estimatedAmount;
    }

    public void setEstimatedAmount(BigDecimal estimatedAmount) {
        this.estimatedAmount = estimatedAmount;
    }
}
