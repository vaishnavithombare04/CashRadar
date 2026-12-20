package com.smartatm.dto;

import com.smartatm.enums.CashTransactionType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Form DTO for recording ATM cash deposits and withdrawals.
 */
public class CashUpdateFormDto {

    private Long atmId;

    @NotNull(message = "Please select a transaction type.")
    private CashTransactionType transactionType;

    @Valid
    private List<DenominationEntryDto> entries = new ArrayList<>();

    @Size(
        max = 255,
        message = "Remarks must not exceed 255 characters."
    )
    private String remarks;

    public Long getAtmId() {
        return atmId;
    }

    public void setAtmId(Long atmId) {
        this.atmId = atmId;
    }

    public CashTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(CashTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public List<DenominationEntryDto> getEntries() {
        return entries;
    }

    public void setEntries(List<DenominationEntryDto> entries) {
        this.entries = entries != null
            ? entries
            : new ArrayList<>();
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    /**
     * Single denomination row in the cash update form.
     *
     * noteCount means:
     * CASH_DEPOSIT    -> notes being added
     * CASH_WITHDRAWAL -> notes being removed
     */
    public static class DenominationEntryDto {

        @NotNull(message = "Denomination ID is required.")
        private Long denominationId;

        private Integer denominationValue;

        @NotNull(message = "Note count is required.")
        @Min(
            value = 0,
            message = "Note count cannot be negative."
        )
        private Integer noteCount = 0;

        public DenominationEntryDto() {
        }

        public DenominationEntryDto(
            Long denominationId,
            Integer denominationValue,
            Integer noteCount
        ) {
            this.denominationId = denominationId;
            this.denominationValue = denominationValue;
            this.noteCount = noteCount;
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

        public Integer getNoteCount() {
            return noteCount;
        }

        public void setNoteCount(Integer noteCount) {
            this.noteCount = noteCount;
        }
    }
}