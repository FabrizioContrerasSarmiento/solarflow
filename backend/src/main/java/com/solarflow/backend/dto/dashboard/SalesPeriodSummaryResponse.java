package com.solarflow.backend.dto.dashboard;

import java.math.BigDecimal;

public class SalesPeriodSummaryResponse {

    private String period;
    private BigDecimal total;
    private long count;

    public SalesPeriodSummaryResponse() {}

    public SalesPeriodSummaryResponse(String period, BigDecimal total, long count) {
        this.period = period;
        this.total = total != null ? total.setScale(2, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2);
        this.count = count;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}

