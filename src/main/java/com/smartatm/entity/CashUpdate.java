
package com.smartatm.entity;

import com.smartatm.enums.CashTransactionType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Immutable snapshot of an ATM's estimated cash availability.
 * Each deposit or withdrawal creates a new snapshot.
 */
@Entity
@Table(
    name = "cash_updates",
    indexes = {
        @Index(
            name = "idx_cash_updates_atm_time",
            columnList = "atm_id, update_time"
        )
    }
)
public class CashUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cash_update_id")
    private Long cashUpdateId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atm_id", nullable = false)
    private Atm atm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private CashTransactionType transactionType;

    @Column(
        name = "total_estimated_cash",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal totalEstimatedCash;

    @Column(name = "remarks", length = 255)
    private String remarks;

    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    @OneToMany(
        mappedBy = "cashUpdate",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<CashUpdateDetail> details = new ArrayList<>();

    public CashUpdate() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.updateTime == null) {
            this.updateTime = LocalDateTime.now();
        }
    }

    public Long getCashUpdateId() {
        return cashUpdateId;
    }

    public void setCashUpdateId(Long cashUpdateId) {
        this.cashUpdateId = cashUpdateId;
    }

    public Atm getAtm() {
        return atm;
    }

    public void setAtm(Atm atm) {
        this.atm = atm;
    }

    public User getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(User updatedBy) {
        this.updatedBy = updatedBy;
    }

    public CashTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(CashTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getTotalEstimatedCash() {
        return totalEstimatedCash;
    }

    public void setTotalEstimatedCash(BigDecimal totalEstimatedCash) {
        this.totalEstimatedCash = totalEstimatedCash;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public List<CashUpdateDetail> getDetails() {
        return details;
    }

    public void setDetails(List<CashUpdateDetail> details) {
        this.details = details;
    }
}