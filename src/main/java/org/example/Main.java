package org.example;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        SplitwiseService service = SplitwiseService.getInstance();

        // Add Users
        User updesh = new User("U1", "Updesh", "updesh@gmail.com");
        User aditya = new User("U2", "aditya", "aditya@gmail.com");
        User ajay = new User("U3", "ajay", "ajay@gmail.com");

        service.addUser(updesh);
        service.addUser(aditya);
        service.addUser(ajay);

        // Expense 1: Dinner Rs.900 paid by Updesh — split EQUALLY
        List<Split> split1 = List.of(new Split(updesh, 0), new Split(aditya, 0), new Split(ajay, 0));
        service.addExpense("Dinner", 900, updesh, split1, new EqualSplitStrategy());

        // Expense 2: Movie Rs.600 paid by aditya — EXACT split
        List<Split> split2 = List.of(new Split(updesh, 200), new Split(aditya, 200), new Split(ajay, 200));
        service.addExpense("Movie tickets", 600, aditya, split2,
                new ExactSplitStrategy());

        // Expense 3: Cab Rs.500 paid by ajay — PERCENTAGE split
        List<Split> splits3 = List.of(
                new Split(updesh, 0), new Split(aditya, 0), new Split(ajay, 0)
        );
        service.addExpense("Cab", 500, ajay, splits3,
                new PercentageSplitStrategy(List.of(50.0, 30.0, 20.0)));

        // Show balances
        service.showBalance("U1"); // Updesh
        service.showBalance("U2"); // Aditya
        service.showBalance("U3"); // Ajay

        // Simplify debts
        service.simplifyDebts();

        // Settle up
        service.settleUp("U2", "U1", 300);
    }
}
