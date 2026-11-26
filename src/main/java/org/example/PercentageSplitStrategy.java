package org.example;

import java.util.List;

// Percentage split — convert percentages to amounts
public class PercentageSplitStrategy implements SplitStrategy {

    private List<Double> percentages;

    public PercentageSplitStrategy (List<Double> percentages) {
        this.percentages = percentages;
    }

    @Override
    public List<Split> calculate(double totalAmount, List<Split> splits) {
        // Validate percentages sum to 100
        double sum = percentages.stream().mapToDouble(Double::doubleValue).sum();

        if (Math.abs(100 - sum) > 0.01) {
            throw new IllegalArgumentException(
                    "Percentages must sum to 100! Got: " + sum);
        }

        for (int i = 0; i < splits.size(); i++) {
            double amount = (percentages.get(i) / 100.0) * totalAmount;
            amount = Math.round(amount * 100.0) / 100.0;
            splits.get(i).setAmount(amount);
        }

        return splits;
    }
}
