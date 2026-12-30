
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

class Expense {

    String paidBy;
    double amount;
    String description;

    public Expense(String paidBy, double amount, String description) {
        this.paidBy = paidBy;
        this.amount = amount;
        this.description = description;
    }
}

public class MessBillSplitter {

    public static int readInteger(Scanner sc, String message, int minimum) {

        while (true) {
            System.out.print(message);
            String input = sc.nextLine();

            try {
                int number = Integer.parseInt(input);

                if (number >= minimum) {
                    return number;
                }

                System.out.println("Please enter a number greater than or equal to " + minimum + ".");

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }
    }

    public static double readAmount(Scanner sc) {

        while (true) {
            System.out.print("Enter amount: ");
            String input = sc.nextLine();

            try {
                double amount = Double.parseDouble(input);

                if (Double.isFinite(amount) && amount > 0) {
                    return amount;
                }

                System.out.println("Amount must be greater than zero.");

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a numeric amount.");
            }
        }
    }

    public static void addMembers(
        Scanner sc,
        ArrayList<String> members,
        HashMap<String, Double> balances,
        int n
    ) {

        for (int i = 0; i < n; i++) {

            while (true) {
                System.out.print("Enter member name: ");
                String name = sc.nextLine().trim();

                if (name.isEmpty()) {
                    System.out.println("Name cannot be empty.");
                } else if (members.contains(name)) {
                    System.out.println("Member already exists. Enter another name.");
                } else {
                    members.add(name);
                    balances.put(name, 0.0);
                    break;
                }
            }
        }
    }

    public static void addExpenses(
        Scanner sc,
        ArrayList<String> members,
        ArrayList<Expense> expenses,
        HashMap<String, Double> balances,
        int totalExpenses
    ) {

        int n = members.size();

        for (int i = 0; i < totalExpenses; i++) {

            System.out.println("\nExpense " + (i + 1));

            String payer;

            while (true) {
                System.out.print("Who paid? ");
                payer = sc.nextLine().trim();

                if (balances.containsKey(payer)) {
                    break;
                }

                System.out.println("Invalid member name. Try again.");
            }

            double amount = readAmount(sc);

            System.out.print("Enter description: ");
            String description = sc.nextLine().trim();

            if (description.isEmpty()) {
                description = "General Expense";
            }

            expenses.add(new Expense(payer, amount, description));

            double share = amount / n;

            for (String member : members) {
                balances.put(member, balances.get(member) - share);
            }

            balances.put(payer, balances.get(payer) + amount);
        }
    }

    public static void displayExpenses(ArrayList<Expense> expenses) {

        System.out.println("\n===== EXPENSE DETAILS =====");

        for (Expense expense : expenses) {
            System.out.println(
                expense.paidBy + " paid Rs. " +
                String.format("%.2f", expense.amount) +
                " for " + expense.description
            );
        }
    }

    public static void displayBalances(
        ArrayList<String> members,
        HashMap<String, Double> balances
    ) {

        System.out.println("\n===== MEMBER BALANCES =====");

        for (String member : members) {
            System.out.printf(
                "%s : Rs. %.2f%n",
                member,
                balances.get(member)
            );
        }
    }

    public static void settleBalances(
        ArrayList<String> members,
        HashMap<String, Double> balances
    ) {

        System.out.println("\n===== SETTLEMENT =====");

        while (true) {

            String debtor = null;
            String creditor = null;

            for (String member : members) {
                if (balances.get(member) < -0.01) {
                    debtor = member;
                    break;
                }
            }

            for (String member : members) {
                if (balances.get(member) > 0.01) {
                    creditor = member;
                    break;
                }
            }

            if (debtor == null || creditor == null) {
                break;
            }

            double amount = Math.min(
                -balances.get(debtor),
                balances.get(creditor)
            );

            System.out.printf(
                "%s owes %s Rs. %.2f%n",
                debtor,
                creditor,
                amount
            );

            balances.put(debtor, balances.get(debtor) + amount);
            balances.put(creditor, balances.get(creditor) - amount);
        }

        System.out.println("\nAll expenses settled successfully!");
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ArrayList<String> members = new ArrayList<>();
        ArrayList<Expense> expenses = new ArrayList<>();
        HashMap<String, Double> balances = new HashMap<>();

        System.out.println("===== MESS BILL SPLITTER =====");

        int n = readInteger(sc, "Enter number of members: ", 1);

        addMembers(sc, members, balances, n);

        int totalExpenses = readInteger(
            sc,
            "\nEnter number of expenses: ",
            0
        );

        addExpenses(sc, members, expenses, balances, totalExpenses);

        displayExpenses(expenses);

        displayBalances(members, balances);

        settleBalances(members, balances);

        sc.close();
    }
}
