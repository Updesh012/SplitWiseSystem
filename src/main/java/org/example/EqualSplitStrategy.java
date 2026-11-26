package org.example;

import java.util.List;

// Equal split — divide equally among all
public class EqualSplitStrategy implements SplitStrategy{

    @Override
    public List<Split> calculate(double totalAmount, List<Split> splits) {
        if (totalAmount == 0) return splits;
        double share = totalAmount / splits.size();
        // Round to 2 decimal places to avoid floating point issues
        share = Math.round(share * 100.0) / 100.0;
        for (Split s : splits) {
            s.setAmount(share);
        }
        return splits;
    }

}
