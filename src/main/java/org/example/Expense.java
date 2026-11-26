package org.example;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class Expense {

    private String expenseId;
    private String description;
    private double totalAmount;
    private User paidBy;
    private List<Split> splits;
    private LocalDateTime createdAt;

    public Expense(String description, double totalAmount, User paidBy, List<Split> splits) {
        this.expenseId = UUID.randomUUID().toString().substring(0, 8);
        this.description = description;
        this.totalAmount = totalAmount;
        this.paidBy = paidBy;
        this.splits = splits;
        this.createdAt = LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public User getPaidBy() {
        return paidBy;
    }

    public List<Split> getSplits() {
        return splits;
    }

    @Override
    public String toString() {
        return "Expense{" +
                "expenseId='" + expenseId + '\'' +
                ", description='" + description + '\'' +
                ", totalAmount=" + totalAmount +
                ", paidBy=" + paidBy +
                ", splits=" + splits +
                ", createdAt=" + createdAt +
                '}';
    }
}
