package com.example.fakestore.entity;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class Rating {
    private BigDecimal rate;
    private Integer count;

    public Rating() {}

    public Rating(BigDecimal rate, Integer count) {
        this.rate = rate;
        this.count = count;
    }

    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }
    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
}
