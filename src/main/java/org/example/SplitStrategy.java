package org.example;

import java.util.List;

// Strategy interface
public interface SplitStrategy {
    // splits carry user references; strategy fills in the amounts
    List<Split> calculate(double totalAmount, List<Split> splits);
}
