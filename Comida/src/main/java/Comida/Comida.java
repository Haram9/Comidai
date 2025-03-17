/**
 * 
 */
package Comida;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;



/**
 * 
 */
public class Comida {

	/**
	 * 
	 */

		// TODO Auto-generated constructor stub
	}

	
		class MenuItem {
		    String name;
		    double price;

		    public MenuItem(String name, double price) {
		        this.name = name;
		        this.price = price;
		    }

		    
		    public String toString() {
		        return name + " - £" + String.format("%.2f", price);
		    }
		

		// Main class for the food ordering system
	
		    public static void main(String[] args) {
		        Scanner scanner = new Scanner(System.in);
		        List<MenuItem> appetizers = new ArrayList<>();
		        List<MenuItem> mainDishes = new ArrayList<>();
		        List<MenuItem> desserts = new ArrayList<>();
		        List<MenuItem> drinks = new ArrayList<>();
		        List<MenuItem> order = new ArrayList<>();

		        // Adding items to categories
		        appetizers.add(new MenuItem("Garlic Bread", 3.99));
		        appetizers.add(new MenuItem("Spring Rolls", 4.99));
		        appetizers.add(new MenuItem("Bruschetta", 5.49));

		        mainDishes.add(new MenuItem("Burger", 5.99));
		        mainDishes.add(new MenuItem("Pizza", 9.99));
		        mainDishes.add(new MenuItem("Pasta", 6.55));
		        mainDishes.add(new MenuItem("Grilled Chicken", 7.99));
		        mainDishes.add(new MenuItem("Steak", 12.99));

		        desserts.add(new MenuItem("Ice Cream", 3.99));
		        desserts.add(new MenuItem("Cheesecake", 4.99));
		        desserts.add(new MenuItem("Brownie", 4.50));

		        drinks.add(new MenuItem("Cola", 1.99));
		        drinks.add(new MenuItem("Orange Juice", 2.49));
		        drinks.add(new MenuItem("Coffee", 2.99));
		        drinks.add(new MenuItem("Tea", 2.49));

		        double total = 0;
		        boolean ordering = true;

		        System.out.println("Comida - Food Ordering Service");

		        while (ordering) {
		            System.out.println("\nWhat would you like to do?");
		            System.out.println("1. Order Appetizers");
		            System.out.println("2. Order Main Dishes");
		            System.out.println("3. Order Desserts");
		            System.out.println("4. Checkout");

		            if (!scanner.hasNextInt()) {
		                System.out.println("Invalid input. Please enter a number.");
		                scanner.next(); // Clear invalid input
		                continue;
		            }

		            int choice = scanner.nextInt();
		            scanner.nextLine(); // Consume newline

		            List<MenuItem> selectedMenu = null;
		            String categoryName = "";

		            switch (choice) {
		                case 1:
		                    selectedMenu = appetizers;
		                    categoryName = "Appetizers";
		                    break;
		                case 2:
		                    selectedMenu = mainDishes;
		                    categoryName = "Main Dishes";
		                    break;
		                case 3:
		                    selectedMenu = desserts;
		                    categoryName = "Desserts";
		                    break;
		                case 4:
		                    ordering = false;
		                    break;
		                default:
		                    System.out.println("Invalid choice. Please try again.");
		                    continue;
		            }

		            if (selectedMenu != null) {
		                boolean selectingItems = true;
		                while (selectingItems) {
		                    System.out.println("\n" + categoryName + " Menu:");
		                    for (int i = 0; i < selectedMenu.size(); i++) {
		                        System.out.println((i + 1) + ". " + selectedMenu.get(i));
		                    }
		                    System.out.println("Enter the number of the item you want to add to your order (or 0 to go back):");

		                    if (scanner.hasNextInt()) {
		                        int itemChoice = scanner.nextInt();
		                        scanner.nextLine(); // Consume newline

		                        if (itemChoice == 0) {
		                            selectingItems = false; // Go back to the main menu
		                        } else if (itemChoice > 0 && itemChoice <= selectedMenu.size()) {
		                            order.add(selectedMenu.get(itemChoice - 1));
		                            total += selectedMenu.get(itemChoice - 1).price;
		                            System.out.println(selectedMenu.get(itemChoice - 1).name + " added to your order.");
		                        } else {
		                            System.out.println("Invalid choice.");
		                        }
		                    } else {
		                        System.out.println("Invalid input. Returning to main menu.");
		                        scanner.nextLine(); // Clear invalid input
		                    }
		                }
		            }
		        }

		        // Checkout Process
		        System.out.println("\nYour Order:");
		        for (MenuItem item : order) {
		            System.out.println("- " + item);
		        }

		        // Ask if the user wants to remove an item before finalizing
		        if (!order.isEmpty()) {
		            System.out.println("\nWould you like to remove any item from your order? (yes/no)");
		            String removeChoice = scanner.nextLine().trim().toLowerCase();

		            if (removeChoice.equals("yes") || removeChoice.equals("y")) {
		                boolean removingItems = true;
		                while (removingItems && !order.isEmpty()) {
		                    System.out.println("\nYour Order:");
		                    for (int i = 0; i < order.size(); i++) {
		                        System.out.println((i + 1) + ". " + order.get(i));
		                    }
		                    System.out.println("Enter the number of the item to remove (or 0 to finish removing):");

		                    if (scanner.hasNextInt()) {
		                        int removeItem = scanner.nextInt();
		                        scanner.nextLine(); // Consume newline

		                        if (removeItem > 0 && removeItem <= order.size()) {
		                            MenuItem removedItem = order.remove(removeItem - 1);
		                            total -= removedItem.price;
		                            System.out.println(removedItem.name + " removed from your order.");
		                        } else if (removeItem == 0) {
		                            removingItems = false; // Exit removing loop
		                        } else {
		                            System.out.println("Invalid choice. No item removed.");
		                        }
		                    } else {
		                        System.out.println("Invalid input. No item removed.");
		                        scanner.nextLine(); // Clear invalid input
		                    }
		                }
		            }
		        }

		        // Ask if the user wants a drink
		        System.out.println("\nWould you like to add a drink to your order? (yes/no)");
		        String drinkChoice = scanner.nextLine().trim().toLowerCase();

		        if (drinkChoice.equals("yes") || drinkChoice.equals("y")) {
		            System.out.println("\nDrinks Menu:");
		            for (int i = 0; i < drinks.size(); i++) {
		                System.out.println((i + 1) + ". " + drinks.get(i));
		            }
		            System.out.println("Enter the number of the drink you want to add:");

		            if (scanner.hasNextInt()) {
		                int drinkSelection = scanner.nextInt();
		                scanner.nextLine(); // Consume newline

		                if (drinkSelection > 0 && drinkSelection <= drinks.size()) {
		                    order.add(drinks.get(drinkSelection - 1));
		                    total += drinks.get(drinkSelection - 1).price;
		                    System.out.println(drinks.get(drinkSelection - 1).name + " added to your order.");
		                } else {
		                    System.out.println("Invalid choice. No drink added.");
		                }
		            } else {
		                System.out.println("Invalid input. No drink added.");
		                scanner.nextLine(); // Clear invalid input
		            }
		        }

		        // Complimentary gift if total exceeds threshold
		        double threshold = 25.0;
		        if (total >= threshold) {
		            MenuItem gift = new MenuItem("Complimentary Cookie", 0.00);
		            order.add(gift);
		            System.out.println("\nCongratulations! You've qualified for a complimentary item: " + gift.name);
		        }

		        // Display final order
		        System.out.println("\nFinal Order:");
		        for (MenuItem item : order) {
		            System.out.println("- " + item);
		        }

		        System.out.println("Total: £" + String.format("%.2f", total));
		        System.out.println("Order placed successfully! Enjoy your meal.");

		        scanner.close();
		    }
		}	
				
				
				


