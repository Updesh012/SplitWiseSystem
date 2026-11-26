package org.example;

import java.util.*;

public class SplitwiseService {

    private static volatile SplitwiseService splitwiseService;

    private Map<String, User> users;
    private List<Expense> expenses;

    // KEY: balances[userId1][userId2] = amount
    // Positive = userId2 OWES userId1
    // Negative = userId1 OWES userId2
    // This hashmap is the perspective of each person.
    private Map<String, Map<String, Double>> balances;

    private SplitwiseService() {
        this.users = new HashMap<>();
        this.expenses = new ArrayList<>();
        this.balances = new HashMap<>();
    }

    public static SplitwiseService getInstance() {
        if (splitwiseService == null) {
            synchronized (SplitwiseService.class) {
                if (splitwiseService == null) splitwiseService = new SplitwiseService();
            }
        }
        return splitwiseService;
    }

    public void addUser(User user) {
        users.put(user.getId(), user);
        balances.put(user.getId(), new HashMap<>());
    }


    // ========== Add Expense
    public Expense addExpense(String description, double totalAmount,
                              User paidBy, List<Split> splits, SplitStrategy strategy) {

        // Step 1: Calculate split amounts using Strategy
        List<Split> splitedBill = strategy.calculate(totalAmount, splits);

        // Step 2: Create and store expense
        Expense expense = new Expense(description, totalAmount, paidBy, splitedBill);

        expenses.add(expense);

        // Update the balance.
        updateBalance(expense);

        System.out.println("Expense added: '" + description
                + "' Rs." + totalAmount + " paid by " + paidBy.getName());
        return expense;
    }

    private void updateBalance(Expense expense) {
        User user = expense.getPaidBy();
        String paidBy = user.getId();

//        System.out.println(expense);
//        System.out.println("before " + balances);

        for (Split split : expense.getSplits()) {
            User owes = split.getUser();
            // If the user is same no need to proceed.
            if (owes.getId().equals(paidBy)) continue;

            double amount = split.getAmount();
            String oweId = owes.getId();

            // paidBy perspective
            balances.get(paidBy).merge(oweId, amount, Double::sum);

            // Owe perspective
            balances.get(oweId).merge(paidBy, -amount, Double::sum);
        }
//        System.out.println("after " + balances);

    }

    // ============ Show balance
    public void showBalance(String userId) {

        Map<String, Double> balance = balances.get(userId);
        boolean isSettled = true;
        System.out.println("\nBalances for " + users.get(userId).getName() + ":");

        for (Map.Entry<String, Double> entry : balance.entrySet()) {

            if (Math.abs(entry.getValue()) < 0.01) continue; // value is small ignore it.
            isSettled = false;

            User innerUser = users.get(entry.getKey());

            if (entry.getValue() < 0) {
                System.out.println("  You owe a " + innerUser.getName() + " amount Rs." + Math.abs(entry.getValue()));
            } else {
                System.out.println("  " + innerUser.getName() + " owes you Rs." + entry.getValue());
            }
        }

        if (isSettled) System.out.println("All balance is settled up");
    }

    // ======== SettleUp 
    public void settleUp(String from, String to, double amount) {

        User fromUser = users.get(from);
        User toUser = users.get(to);

        balances.get(to).merge(from, -amount, Double::sum);
        balances.get(from).merge(to, amount, Double::sum);

        System.out.println(fromUser.getName() + " paid Rs."
                + amount + " to " + toUser.getName());
    }

    // ========= SimplifyDebts
    public void simplifyDebts() {
        // STEP 1: calculate net balance for each other.
        Map<String, Double> netBalance = new HashMap<>();
        for (String userId : users.keySet()) {
            // Sum all values in this user's balance map
            // +300 means others owe you 300 total
            // -200 means you owe others 200 total
            double sum = balances.get(userId).values()
                    .stream()
                    .mapToDouble(Double::doubleValue)
                    .sum();

            netBalance.put(userId, sum);
        }

        List<Map.Entry<String, Double>> creditors = new ArrayList<>();
        List<Map.Entry<String, Double>> debtors = new ArrayList<>();

        for(Map.Entry<String, Double> entry : netBalance.entrySet()) {
            if (entry.getValue() > 0.01) creditors.add(entry);
            else if (entry.getValue() < 0.01) debtors.add(entry);
        }

        // Step 3: Greedy matching
        int i = 0;
        int j = 0;
        while (i < debtors.size() && j < creditors.size()) {

            String debtorId = debtors.get(i).getKey();
            String creditorId = creditors.get(j).getKey();

            double debt = Math.abs(debtors.get(i).getValue());
            double credit = creditors.get(j).getValue();

            // Pay as much as possible
            double maxPayment = Math.min(debt, credit);

            System.out.println(users.get(debtorId).getName()
                    + " pays Rs." + maxPayment
                    + " to " + users.get(creditorId).getName());

            debtors.get(i).setValue(debtors.get(i).getValue() + maxPayment);
            creditors.get(j).setValue(creditors.get(j).getValue() - maxPayment);

            if (Math.abs(debtors.get(i).getValue()) < 0.01) i++;
            if (Math.abs(creditors.get(j).getValue()) < 0.01) j++;
        }

    }



}
