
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

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ArrayList<String> members = new ArrayList<>();
        ArrayList<Expense> expenses = new ArrayList<>();
        HashMap<String, Double> balances = new HashMap<>();

        System.out.print("Enter number of members: ");
        int n = sc.nextInt();
        sc.nextLine();

        for (int i = 0; i < n; i++) {
            System.out.print("Enter member name: ");
            String name = sc.nextLine();

            members.add(name);
            balances.put(name, 0.0);
        }

        System.out.print("\nEnter number of expenses: ");
        int totalExpenses = sc.nextInt();
        sc.nextLine();

        for (int i = 0; i < totalExpenses; i++) {

            System.out.print("\nWho paid? ");
            String payer = sc.nextLine();

            if (!balances.containsKey(payer)) {
                System.out.println("Invalid member name. Try again.");
                i--;
                continue;
            }

            System.out.print("Enter amount: ");
            double amount = sc.nextDouble();
            sc.nextLine();

            if (amount <= 0) {
                System.out.println("Amount must be greater than zero.");
                i--;
                continue;
            }

            System.out.print("Enter description: ");
            String description = sc.nextLine();

            expenses.add(new Expense(payer, amount, description));

            double share = amount / n;

            for (String member : members) {
                balances.put(member, balances.get(member) - share);
            }

            balances.put(payer, balances.get(payer) + amount);
        }

        System.out.println("\n===== EXPENSE DETAILS =====");

        for (Expense expense : expenses) {
            System.out.println(
                expense.paidBy + " paid Rs. " +
                expense.amount + " for " + expense.description
            );
        }

        System.out.println("\n===== MEMBER BALANCES =====");

        for (String member : members) {
            System.out.printf("%s : Rs. %.2f%n",
                member, balances.get(member));
        }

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

            System.out.printf("%s owes %s Rs. %.2f%n",
                debtor, creditor, amount);

            balances.put(debtor, balances.get(debtor) + amount);
            balances.put(creditor, balances.get(creditor) - amount);
        }

        System.out.println("\nAll expenses settled successfully!");

        sc.close();
    }
}
