import Exception.*;
import Food.*;
import Table.Table;
import Payment.CardPayment;
import Payment.CashPayment;
import Payment.Payment;
import Order.Billable;
import Order.Order;
import Order.OrderLine;
import Enums.TableStatus;
import Money.Money;

import java.util.List;
import java.util.function.Predicate;

public class Demo {

    private static final Restaurant restaurant = new Restaurant(5); //array
    
    public static void main(String[] args) {
        setUpMenu();

        story1_viewTables(restaurant);
        story2_seatParty(restaurant);
        story3_addToOrder(restaurant);
        story4_filterMenu(restaurant);
        story5_billWithTip(restaurant);
        story6_takePayment(restaurant);
        story7_dailyTotals(restaurant);
        callByValue(restaurant);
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

    private static void story1_viewTables(Restaurant r) {
        //features: Encapsulation & defensive copying & enum & array
        System.out.println("Story 1: View all Tables");
        Table[] tables = restaurant.getTables(); //array
        System.out.println("Tables:");
        for (Table t : tables) {
            System.out.println(t.getNumber() + ". " + label(t));
        }
        System.out.println();
    }

    private static void story2_seatParty(Restaurant r) {
        //features: this()/this.  
        // & Method Overloading 
        // & exceptions (checked/unchecked)
        System.out.println("Story 2: Seat a party");
        try {
            r.seat(1, 2);
            r.seat(1, 9); //already occupied table, should failed
        } catch (TableOccupiedException e) { //checked exception
            System.out.println(e.getMessage());
        }

        try {
            r.seat(2, 4);
            r.seat(3, 9);
        } catch (TooManyGuestsException e) { //unchecked exception
            System.out.println(e.getMessage());
        } catch (TableOccupiedException e) {
            System.out.println(e.getMessage());
        }
        Table[] tables = restaurant.getTables();
        System.out.println("Tables:");
        for (Table t : tables) {
            System.out.println(t.getNumber() + ". " + label(t) + 
            " ppl: "+t.getGuests());  
        }
        System.out.println();
    }

    private static void story3_addToOrder(Restaurant r) {
        //features: method overloading & varargs & records & StringBuilder
        // & interface with default/private/static methods & LVTI
        System.out.println("Story 3: Add items to an order");
        r.getTable(1).getOrder().add(r.getMenu().findById(2));
        r.getTable(1).getOrder().add(r.getMenu().findById(5),2);
        var chips = r.getMenu().findById(4); // LVTI
        r.getTable(1).getOrder().addAll(r.getMenu().findById(4), 
        chips);
      
        r.getTable(2).getOrder().add(r.getMenu().findById(7),1);
        System.out.println(r.getTable(1).getOrder().receipt(1));
        System.out.println();
    }

    private static void story4_filterMenu(Restaurant r) {
        //features: lambda (Predicate) & method references & effectively final
        //pattern matching
        System.out.println("Story 7: Filter the menu");

        Predicate<MenuItem> isFood = item -> item instanceof Foods;
        Predicate<MenuItem> glutenFree= item -> item instanceof Foods f && f.isGlutenFree();
        //pattern matching

        Money limit = Money.of(9.0); //effectively final 
        //limit = Money.of(5);

        Predicate<MenuItem> cheap = item -> item.getPrice().compareTo(limit) <0;
        System.out.println("Gluten-free food:");
        r.getMenu().filter(glutenFree).forEach(System.out::println);
        //method referencing 

        System.out.println("Food under "+ limit + ":");
        r.getMenu().filter(isFood.and(cheap)).forEach(System.out::println);

        System.out.println("Not food:");
        for (MenuItem item : r.getMenu().filter(isFood.negate())) {
            System.out.println(item + " " + Menu.details(item));
        }
        System.out.println();
    }

    private static void story5_billWithTip(Restaurant r){
        //features: interface default /private static methods 
        // & custom immutable type && LVTI
        System.out.println("Story 5: Bill with tips and total");
        var order1 = r.getTable(1).getOrder();  //LVTI
        var order2 = r.getTable(2).getOrder();

        System.out.println("Table 1 total: " + order1.total());
        System.out.println("Table 1 with 10% tip: "+ order1.totalWithTip(0.1));
        System.out.println("Unpaid acrosstable 1 and 2: " + 
            Billable.sum(List.of(order1, order2)));

        Money bill = order1.total();
        bill.plus(Money.of(5));
        System.out.println("after bill.plus(5) " + bill + " (unchanged - Money is immutable");
        // bill = bill.plus(Money.of(5));
        // System.out.println(bill);
        System.out.println();
    }

    private static void story6_takePayment(Restaurant r) {
        //features: sealed interface
        System.out.println("Story 6: Take payment");
        Money totalCard = r.getTable(1).getOrder().total();
        System.out.println(r.pay(1, new CardPayment(totalCard)));
        System.out.println(r.pay(2, new CashPayment(r.getTable(2).getOrder().total(), 
        Money.of(10))));
        
        try {
            new CashPayment(Money.of(10), Money.of(5));
        } catch (IllegalArgumentException e) {
            System.out.println("Underpaid: " + e.getMessage());
        }
        for (Table t : r.getTables()) {
                System.out.println(t.getNumber() + ". " + label(t));
        }
        System.out.println();
    }

    private static void story7_dailyTotals(Restaurant r) {
        System.out.println("Story 7: Daily Totals");
        System.out.println("today's sales: " + r.getTotalRevenue());
        System.out.println();
    }

    private static void callByValue(Restaurant r) {
        //feature: call-by-Value
        System.out.println("call-by-value");

        int guests = 3;
        changeGuests(guests);
        System.out.println("guests after changeGuests(): " + guests);   // still 3
        // , the 10 was only changed in the argument

        Order order = new Order();
        addFreeCola(order, r);
        System.out.println("After addFreeCola(): " + order.getLines());  // object changed

        replaceOrder(order);
        System.out.println("After replaceOrder(): " + order.getLines()); // still has the Cola

    }

    private static void changeGuests(int g) {
        g =10;
    }

    private static void addFreeCola(Order order, Restaurant r) {
        order.add(r.getMenu().findById(5));   // the copy points at the SAME object
    }

    private static void replaceOrder(Order order) {
        order = new Order();       // only the local copy now points somewhere else
    }

    private static String label(Table t) {
        return switch (t.getStatus()) {
            case FREE -> "empty";
            case OCCUPIED -> "occupied (" + t.getOrder().total() + ")";
        };
    }

}
