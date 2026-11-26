package org.example;
import java.util.List;

// Exact split — each person's amount is already specified
public class ExactSplitStrategy implements SplitStrategy{

    @Override
    public List<Split> calculate(double totalAmount, List<Split> splits) {
        // Validate that split amounts sum to total
        double sum = splits.stream().mapToDouble(Split::getAmount).sum();
        if (Math.abs(totalAmount - sum) > 0.01) {
            throw new IllegalArgumentException(
                    "Exact splits must sum to total! Expected: "
                            + totalAmount + ", Got: " + sum);
        }
        return splits; // Amounts already set by caller
    }
}
