
package Comida;

import java.io.*;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;
import java.time.LocalDateTime;



class Restaurant {
    private String name;
    private String location;
    private String ownerUsername;
    private String ownerPassword;
    private Map<String, Double> menu = new HashMap<>();
    private String theme;

    public Restaurant(String name, String location, String ownerUsername, String ownerPassword, String theme) {
        this.name = name;
        this.location = location;
        this.ownerUsername = ownerUsername;
        this.ownerPassword = ownerPassword;
        this.theme = theme;
        loadMenuFromFile();
    }

    private void loadMenuFromFile() {
        String filePath = getMenuFilePath();
        if (filePath == null) return;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("=");
                if (parts.length == 2) {
                    menu.put(parts[0], Double.parseDouble(parts[1]));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading menu for " + name + ": " + e.getMessage());
        }
    }

    private void saveMenuToFile() {
        String filePath = getMenuFilePath();
        if (filePath == null) return;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Map.Entry<String, Double> entry : menu.entrySet()) {
                bw.write(entry.getKey() + "=" + entry.getValue());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving menu for " + name + ": " + e.getMessage());
        }
    }

    private String getMenuFilePath() {
        switch (name) {
            case "Karachi Darbar":
                return "C:\\Users\\DELL\\git\\Comida\\Comida\\src\\main\\java\\Comida\\menu_KarachiDarbar.txt";
            case "Lal Qila":
                return "C:\\Users\\DELL\\git\\Comida\\Comida\\src\\main\\java\\Comida\\menu_LalQila.txt";
            case "Chop Chop":
                return "C:\\Users\\DELL\\git\\Comida\\Comida\\src\\main\\java\\Comida\\menu_ChopChop.txt";
            default:
                return null;
        }
    }

    public Map<String, Double> getMenu() { return menu; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getTheme() { return theme; }

    public boolean validateCredentials(String username, String password) {
        return ownerUsername.equals(username) && ownerPassword.equals(password);
    }

    public void addMenuItem(String item, double price) {
        menu.put(item, price);
        saveMenuToFile();
    }

    public void removeMenuItem(String item) {
        menu.remove(item);
        saveMenuToFile();
    }
}

class Customer {
    private String name;
    private String contact;
    private List<String> cart = new ArrayList<>();

    public Customer(String name, String contact) {
        this.name = name;
        this.contact = contact;
    }

    public void addToCart(String item) { cart.add(item); }
    public void removeFromCart(String item) { cart.remove(item); }
    public List<String> getCart() { return cart; }
    public void clearCart() { cart.clear(); }
}

class Order {
    private static int orderCounter = 1;
    private String orderId;
    private List<String> items;
    private double totalAmount;
    private String status;
    private boolean freeDelivery;
    private String liveLocation;
    private ScheduledExecutorService trackingService;
    private String restaurantName;
    private LocalDateTime timestamp;

    public Order(List<String> items, double totalAmount, Restaurant restaurant, String deliveryArea) {
        this.orderId = "ORD-" + orderCounter++;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = "Processing";
        this.freeDelivery = totalAmount >= 2500;
        this.restaurantName = restaurant.getName();
        this.timestamp = LocalDateTime.now();
        logOrderToFile();
    }

   

    public void updateStatus(String status) { this.status = status; }

    public void displayOrder() {
        System.out.println("\n=== Order Summary ===");
        System.out.println("Order ID: " + orderId);
        System.out.println("Items: " + String.join(", ", items));
        System.out.printf("Total Amount: PKR %.2f%n", totalAmount);
        System.out.println("Delivery Status: " + (freeDelivery ? "FREE" : "PKR 200"));
        System.out.println("Order Status: " + status);
    }

    private void logOrderToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("C:\\Users\\DELL\\git\\Comida\\Comida\\src\\main\\java\\Comida\\sales_log.txt", true))) {
            bw.write("Order ID: " + orderId + "\n");
            bw.write("Restaurant: " + restaurantName + "\n");
            bw.write("Items: " + String.join(", ", items) + "\n");
            bw.write(String.format("Total: %.2f\n", totalAmount));
            bw.write("Customer Location: " + (liveLocation != null ? liveLocation : "N/A") + "\n");
            bw.write("Timestamp: " + timestamp.toString() + "\n");
            bw.write("Status: " + status + "\n");
            bw.write("---------\n");
        } catch (IOException e) {
            System.out.println("Error writing order log: " + e.getMessage());
        }
    }
}

// ==================== MAIN SYSTEM ====================

public class Comida {
    private static List<Restaurant> restaurants = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static Customer currentCustomer;

   
    private static final Map<String, double[]> DELIVERY_LOCATIONS = Map.of(
        "F-6/1", new double[]{33.7202, 73.0435},
        "F-7", new double[]{33.7189, 73.0428},
        "G-8", new double[]{33.7123, 73.0512},
        "Blue Area", new double[]{33.7215, 73.0387},
        "G-9", new double[]{33.7098, 73.0401},
        "F-10", new double[]{33.7055, 73.0423},
        "F-11", new double[]{33.6987, 73.0498},
        "H-8", new double[]{33.7072, 73.0563},
        "I-8", new double[]{33.7014, 73.0627},
        "H-9", new double[]{33.7039, 73.0472}
    );

   
    private static final double[] RESTAURANT_HUB = new double[]{33.7200, 73.0400};

    public static void main(String[] args) {
        initializeRestaurants();
        showWelcomeScreen();
    }



    private static void initializeRestaurants() {
        restaurants.add(new Restaurant("Karachi Darbar", "F-7", "karachi_admin", "pass123", "BBQ"));
        restaurants.add(new Restaurant("Lal Qila", "Blue Area", "lalqila_admin", "qila456", "MUGHLAI"));
        restaurants.add(new Restaurant("Chop Chop", "G-9", "chop_admin", "chop789", "FAST_FOOD"));
    }

    private static void showWelcomeScreen() {
        System.out.println("Welcome to Comida!");
        System.out.println("1. Customer\n2. Restaurant Owner");
        System.out.print("Select option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) handleCustomer();
        else if (choice == 2) handleRestaurantOwner();
        else {
            System.out.println("Invalid choice.");
            showWelcomeScreen();
        }
    }

    private static void handleCustomer() {
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        System.out.print("Enter contact number: ");
        String contact = scanner.nextLine();
        currentCustomer = new Customer(name, contact);
        showRestaurantMenu();
    }

    private static void showRestaurantMenu() {
        System.out.println("\nAvailable Restaurants in Islamabad:");
        for (int i = 0; i < restaurants.size(); i++) {
            System.out.printf("%d. %s - %s%n", i + 1, restaurants.get(i).getName(), restaurants.get(i).getLocation());
        }
        System.out.print("Select restaurant: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= restaurants.size()) {
            showRestaurantMenu(restaurants.get(choice - 1));
        }
    }

    private static void showRestaurantMenu(Restaurant restaurant) {
        Map<String, Double> menu = restaurant.getMenu();
        List<String> menuItems = new ArrayList<>(menu.keySet());
        while (true) {
            System.out.println("\nMenu for " + restaurant.getName());
            for (int i = 0; i < menuItems.size(); i++) {
                String item = menuItems.get(i);
                System.out.printf("%d. %-20s PKR %.2f%n", i + 1, item, menu.get(item));
            }

            System.out.println("\n1. Add to cart\n2. Remove from cart\n3. Checkout");
            System.out.print("Select option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
            case 1:  
                handleAddItem(menuItems);
                break;
            case 2: 
                handleRemoveItem();
                break;
            case 3: 
                handleCheckout(restaurant);
                break;
            default: 
                System.out.println("Invalid option.");
                break;
        }
        }
    }

    private static void handleAddItem(List<String> menuItems) {
        System.out.print("Item number to add: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= menuItems.size()) {
            String item = menuItems.get(choice - 1);
            currentCustomer.addToCart(item);
            System.out.println(item + " added.");
        }
    }

    private static void handleRemoveItem() {
        List<String> cart = currentCustomer.getCart();
        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }
        for (int i = 0; i < cart.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, cart.get(i));
        }
        System.out.print("Item number to remove: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= cart.size()) {
            String item = cart.get(choice - 1);
            currentCustomer.removeFromCart(item);
            System.out.println(item + " removed.");
        }
    }

    private static void handleCheckout(Restaurant restaurant) {
        List<String> cart = currentCustomer.getCart();
        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        double total = cart.stream()
            .mapToDouble(item -> restaurant.getMenu().getOrDefault(item, 0.0))
            .sum();

        System.out.println("\nAvailable delivery areas:");
        DELIVERY_LOCATIONS.keySet().forEach(System.out::println);
        System.out.print("Enter your area: ");
        String area = scanner.nextLine();

        double[] deliveryCoords = DELIVERY_LOCATIONS.getOrDefault(area, RESTAURANT_HUB);
        double distance = calculateDistance(RESTAURANT_HUB, deliveryCoords);
        int deliveryTime = 15 + (int)(distance * 500);

        System.out.println("\n=== Order Summary ===");
        System.out.println("Restaurant: " + restaurant.getName());
        System.out.println("Items: " + String.join(", ", cart));
        System.out.printf("Total: PKR %.2f%n", total);
        System.out.println("Delivery to: " + area);
        System.out.printf("Coordinates: %.4f, %.4f%n", deliveryCoords[0], deliveryCoords[1]);
        System.out.println("Estimated delivery time: " + deliveryTime + " minutes");

        // Create and log order
        Order order = new Order(cart, total, restaurant, area);
        currentCustomer.clearCart();
        System.out.println("\nOrder placed successfully!");
    }

    private static double calculateDistance(double[] loc1, double[] loc2) {
        double latDiff = loc1[0] - loc2[0];
        double lonDiff = loc1[1] - loc2[1];
        return Math.sqrt(latDiff * latDiff + lonDiff * lonDiff);
    }

    
    private static void handleRestaurantOwner() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        for (Restaurant r : restaurants) {
            if (r.validateCredentials(username, password)) {
                manageRestaurant(r);
                return;
            }
        }

        System.out.println("Invalid credentials.");
        showWelcomeScreen();
    }

    private static void manageRestaurant(Restaurant r) {
        System.out.println("Managing " + r.getName());
        while (true) {
            System.out.println("1. Add item\n2. Remove item\n3. View menu\n4. Exit\n5. View analytics report");
            System.out.print("Select option: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 : {
                    System.out.print("Item name: ");
                    String item = scanner.nextLine();
                    System.out.print("Price: ");
                    double price = scanner.nextDouble();
                    scanner.nextLine();
                    r.addMenuItem(item, price);
                    System.out.println(item + " added.");
                    break;
                }
                case 2 : {
                    System.out.print("Item name to remove: ");
                    String item = scanner.nextLine();
                    r.removeMenuItem(item);
                    System.out.println(item + " removed.");
                    break;
                }
                case 3 : {
                    System.out.println("Menu:");
                    r.getMenu().forEach((k, v) -> System.out.printf("%-20s PKR %.2f%n", k, v));
                    break;
                }
                case 4 : {
                    System.out.println("Exiting management.");
                    break;
                }
                case 5 : generateAnalyticsReport(r);
                break;
                default : System.out.println("Invalid option.");
                break;
            }
        }
    }

    private static void generateAnalyticsReport(Restaurant restaurant) {
        String targetRestaurant = restaurant.getName();
        int totalOrders = 0;
        double totalSales = 0;
        Map<String, Integer> itemPopularity = new HashMap<>();
        Map<Integer, Integer> hourlyOrders = new HashMap<>();
        Map<String, Integer> customerLocations = new HashMap<>();
        List<Integer> itemsPerOrder = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader("C:\\Users\\DELL\\git\\Comida\\Comida\\src\\main\\java\\Comida\\sales_log.txt"))) {
            String line;
            String currentRestaurant = null;
            List<String> currentItems = new ArrayList<>();
            double currentTotal = 0;
            LocalDateTime currentTimestamp = null;
            String currentLocation = null;
            int currentItemCount = 0;

            while ((line = br.readLine()) != null) {
                if (line.startsWith("Restaurant: ")) {
                    currentRestaurant = line.substring("Restaurant: ".length());
                } else if (line.startsWith("Items: ")) {
                	currentItems = new ArrayList<>(Arrays.asList(line.substring("Items: ".length()).split(", ")));
                    currentItemCount = currentItems.size();
                } else if (line.startsWith("Total: ")) {
                    currentTotal = Double.parseDouble(line.substring("Total: ".length()));
                } else if (line.startsWith("Timestamp: ")) {
                    currentTimestamp = LocalDateTime.parse(line.substring("Timestamp: ".length()));
                } else if (line.startsWith("Customer Location: ")) {
                    currentLocation = line.substring("Customer Location: ".length());
                } else if (line.equals("---------")) {
                    if (currentRestaurant != null && currentRestaurant.equals(targetRestaurant)) {
                        totalOrders++;
                        totalSales += currentTotal;

                        for (String item : currentItems) {
                            itemPopularity.put(item, itemPopularity.getOrDefault(item, 0) + 1);
                        }

                        if (currentTimestamp != null) {
                            int hour = currentTimestamp.getHour();
                            hourlyOrders.put(hour, hourlyOrders.getOrDefault(hour, 0) + 1);
                        }

                        customerLocations.put(currentLocation, customerLocations.getOrDefault(currentLocation, 0) + 1);
                        itemsPerOrder.add(currentItemCount);
                    }

                    currentRestaurant = null;
                    currentItems.clear();
                    currentTotal = 0;
                    currentTimestamp = null;
                    currentLocation = null;
                    currentItemCount = 0;
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading analytics: " + e.getMessage());
            return;
        }

        System.out.println("\n=== Analytics Report for " + targetRestaurant + " ===");
        System.out.println("Total Orders: " + totalOrders);
        System.out.printf("Total Sales: PKR %.2f%n", totalSales);
        
        if (totalOrders > 0) {
            System.out.printf("Average Order Value: PKR %.2f%n", totalSales / totalOrders);
            System.out.printf("Average Items per Order: %.1f%n", 
                itemsPerOrder.stream().mapToInt(Integer::intValue).average().orElse(0));
        }

        System.out.println("\nMost Popular Items:");
        itemPopularity.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> System.out.printf("- %s: %d orders%n", entry.getKey(), entry.getValue()));

        System.out.println("\nPeak Ordering Hours:");
        if (!hourlyOrders.isEmpty()) {
            hourlyOrders.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .limit(3)
                .forEach(entry -> 
                    System.out.printf("- %02d:00-%02d:00: %d orders%n", 
                        entry.getKey(), entry.getKey()+1, entry.getValue()));
        } else {
            System.out.println("No timing data available");
        }

        System.out.println("\nCustomer Locations:");
        customerLocations.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .forEach(entry -> System.out.printf("- %s: %d orders%n", entry.getKey(), entry.getValue()));
       
    }  
}

