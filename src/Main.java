import Exception.*;
import Food.*;
import Table.Table;
import Payment.CardPayment;
import Payment.CashPayment;
import Order.Order;
import Order.OrderLine;
import Enums.TableStatus;
import Money.Money;

import java.util.Scanner;
import java.util.List;
import java.util.function.Predicate;

public class Main {

    private static final Scanner in = new Scanner(System.in);
    private static final Restaurant restaurant = new Restaurant(5);
    public static void main(String[] args) {
        setUpMenu();
        boolean running = true;
        while (running) {
            Table[] tables = restaurant.getTables();
            int reportOption = tables.length + 1;
            int exitOption = tables.length + 2;

            System.out.println("\n===== Tables =====");
            for (Table t : tables) {
                System.out.println(t.getNumber() + ". " + label(t));
            }
            System.out.println(reportOption + ". View today's report");
            System.out.println(exitOption + ". Exit");

            int choice = readInt("Choose: ");

            if (choice >= 1 && choice <= tables.length) {
                openTable(restaurant.getTable(choice));
            } else if (choice == reportOption) {
                showReport();
            } else if (choice == exitOption) {
                running = false;
            } else {
                System.out.println("Invalid option");
            }
        }
        System.out.println("Goodbye!");
    }

    private static String label(Table t) {
        return switch (t.getStatus()) {
            case FREE -> "empty";
            case OCCUPIED -> "occupied (" + t.getOrder().total() + ")";
        };
    }

    private static void openTable(Table t) {
        switch (t.getStatus()) {
            case FREE -> seatNewTable(t);
            case OCCUPIED -> showReceipt(t);
        }
    }

    private static void seatNewTable(Table t) {
        int guests = readInt("Table" + t.getNumber() + " number of people (Max: " + t.getCapacity() + "): ");
        try {
            t.seat(guests);
        }   catch (TableOccupiedException | TooManyGuestsException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return ;
        }
    }

    private static void showReceipt(Table t) {
        System.out.println();
        System.out.println(t.getOrder().receipt(t.getNumber()));
        System.out.println();
        System.out.println("1. Edit Order");
        System.out.println();
        System.out.println("Paid by:");
        System.out.println("2. Card");
        System.out.println("3. Cash");
        System.out.println("4. Back");

        switch (readInt("Choose: ")) {
            case 1 -> editOrder(t);
            case 2 -> payCard(t);
            case 3 -> payCash(t);
            case 4 -> { }
            default -> System.out.println("Invalid option");
        }
    }

    private static void editOrder(Table t) {
        Order draft = new Order(t.getOrder());
        if (orderScreen(t.getNumber(), draft)) {
            t.setOrder(draft);
            System.out.println("Order updated.");
        }   else {
            System.out.println("Changes discarded");
        }
    }

    private static void payCard(Table t){
        Money total = t.getOrder().total();
        System.out.println(restaurant.pay(t.getNumber(), new CardPayment(total)));
    }

    private static void payCash(Table t) {
        Money total = t.getOrder().total();
        Money paidSoFar = Money.ZERO;
        System.out.println("To pay: " + total);
        while (paidSoFar.compareTo(total) < 0) {
            Money cash = readMoney("Cash received: ");
                if (cash.compareTo(Money.ZERO) <= 0) {
                    System.out.println("Enter an amount above 0");
                    continue;
                }
            paidSoFar = paidSoFar.plus(cash);
            if (paidSoFar.compareTo(total) < 0) {
                System.out.println("Received so far: " + paidSoFar
                        + ". Still owed: " + total.minus(paidSoFar));
            }
        }
        CashPayment payment = new CashPayment(total, paidSoFar);
        System.out.println(restaurant.pay(table.getNumber(), payment));
    }

    private static boolean orderScreen(int t, Order draft) {
        while (true) {
            System.out.println("\n--- Table " + t + " menu ---");
            System.out.println("1. Foods");
            System.out.println("2. Desserts");
            System.out.println("3. Drinks");
            System.out.println("4. View current order");
            System.out.println("5. Confirm order");
            System.out.println("6. Cancel");

            switch (readInt("Choose: ")) {
                case 1 -> pickItem(draft, item -> item instanceof Foods);
                case 2 -> pickItem(draft, item -> item instanceof Desserts);
                case 3 -> pickItem(draft, item -> item instanceof Drinks);
                case 4 -> showDraft(draft);
                case 5 -> {
                    if (draft.isEmpty()) {
                        System.out.println("The order is empty. Add");
                    }   else {
                        return true;
                    }
                }
                case 6 -> { return false;}
                default -> System.out.println("Invalid option");
            }
        }
    }

    private static void pickItem(Order d, Predicate<MenuItem> section) {
        List<MenuItem> items = restaurant.getMenu().filter(section);

        System.out.println();
        for (int i = 0; i< items.size(); i++) {
            MenuItem item = items.get(i);
            System.out.println((i + 1) + ". " + item);
        }

        System.out.println("0. Back");

        int choice = readInt("Choose item: ");
        if (choice == 0) {
            return;
        }
        if (choice < 1 || choice > items.size()) {
            System.out.println("Invalid item");
            return;
        }

        MenuItem chosen = items.get(choice - 1);
        System.out.println(chosen.getName() + " | " + Menu.details(chosen));
        int quantity = readInt("Quantity: ");
        try {
            d.add(chosen, quantity);
            System.out.println("Added " + quantity + " x " + chosen.getName());
        }   catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static  void showDraft(Order draft) {
        if (draft.isEmpty()) {
            System.out.println("Nothing ordered yet.");
            return ;
        }
        System.out.println();
        for (OrderLine line : draft.getLines()) {
            System.out.println(line);
        }
        System.out.println("Total - "+ draft.total());
    }

    private static void showReport() {
        System.out.println("\n----- Today's report -----");
        System.out.println("Total sales: " + restaurant.getTotalRevenue());
    }

    private static void setUpMenu() {
        restaurant.getMenu().add(
            new Foods(1, "Salad", Money.of(8.0),false,true),
            new Foods(2, "Burger", Money.of(9.0),false,false),
            new Foods(3, "Jalapeno Popper", Money.of(10.0),true,false),
            new Foods(4, "Chips", Money.of(4.0),false,true),
            new Drinks(5, "Cola", Money.of(3),false),
            new Drinks(6, "Milkshake", Money.of(5),false),
            new Drinks(7, "Coffee", Money.of(4.5),true),
            new Desserts(8, "Ice Cream", Money.of(4.5)),
            new Desserts(9, "Pancakes", Money.of(6.5))
        );
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static Money readMoney(String prompt) {
        while (true) {
            System.out.println(prompt);
            String line = in.nextLine().trim();
            try {
                return Money.of(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter an amount, e.g. 50 or 50.00");
            }
        }
    }
}
