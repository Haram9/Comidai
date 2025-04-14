package Comida;

import java.io.*;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

// ==================== API SERVICES ====================



public class locationAPI {

    private static final String ACCESS_KEY = "b3eb5d53594cd2430607089fb6cbb6d5";  

    
    public static String getLiveLocation() {
        try {
           
            String apiUrl = "http://api.ipstack.com/check?access_key=" + ACCESS_KEY;

      
            URL url = new URL(apiUrl);

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

         
            int responseCode = connection.getResponseCode();

            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

               
                JSONObject jsonResponse = new JSONObject(response.toString());

               
                double latitude = jsonResponse.getDouble("latitude");
                double longitude = jsonResponse.getDouble("longitude");

               
                return String.format("Lat: %.4f, Lon: %.4f", latitude, longitude);
            } else {
                System.out.println("Error: Unable to get location. Response Code: " + responseCode);
                return null;
            }
        } catch (Exception e) {
            System.out.println("Exception occurred: " + e.getMessage());
            return null;
        }
    }


    public static void main(String[] args) {
        String location = getLiveLocation();
        if (location != null) {
            System.out.println("Live Location: " + location);
        } else {
            System.out.println("Could not retrieve live location.");
        }
    }
}


class VoiceRecognitionAPI {
    @SuppressWarnings("resource")
    public static String processVoiceCommand() {
        System.out.print("Speak your command: ");
        return new Scanner(System.in).nextLine().toLowerCase();
    }
}

// ==================== CORE CLASSES ====================
class Restaurant {
    private String name;
    private String location;
    private String ownerUsername;
    private String ownerPassword;
    private Map<String, Double> menu = new HashMap<>();
    private String theme;

    public Restaurant(String name, String location, String ownerUsername,
                      String ownerPassword, String theme) {
        this.name = name;
        this.location = location;
        this.ownerUsername = ownerUsername;
        this.ownerPassword = ownerPassword;
        this.theme = theme;
        loadMenuFromFile();
    }

    private void loadMenuFromFile() {
        String filePath;
        switch(name) {
            case "Karachi Darbar":
                filePath = "C:\\Users\\DELL\\eclipse-workspace\\Day1\\src\\Coursework1\\menu_KarachiDarbar.txt";
                break;
            case "Lal Qila":
                filePath = "C:\\Users\\DELL\\eclipse-workspace\\Day1\\src\\Coursework1\\menu_LalQila.txt";
                break;
            case "Chop Chop":
                filePath = "C:\\Users\\DELL\\eclipse-workspace\\Day1\\src\\Coursework1\\menu_ChopChop.txt";
                break;
            default:
                filePath = null;
        }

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
        String filePath;
        switch(name) {
            case "Karachi Darbar":
                filePath = "C:\\Users\\DELL\\eclipse-workspace\\Day1\\src\\Coursework1\\menu_KarachiDarbar.txt";
                break;
            case "Lal Qila":
                filePath = "C:\\Users\\DELL\\eclipse-workspace\\Day1\\src\\Coursework1\\menu_LalQila.txt";
                break;
            case "Chop Chop":
                filePath = "C:\\Users\\DELL\\eclipse-workspace\\Day1\\src\\Coursework1\\menu_ChopChop.txt";
                break;
            default:
                filePath = null;
        }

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

    public void addToCart(String item) {
        cart.add(item);
    }

    public void removeFromCart(String item) {
        cart.remove(item);
    }

    public List<String> getCart() {
        return cart;
    }

    public void clearCart() {
        cart.clear();
    }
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

    public Order(List<String> items, double totalAmount) {
        this.orderId = "ORD-" + orderCounter++;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = "Processing";
        this.freeDelivery = totalAmount >= 2500;
        startLiveTracking();
    }

    private void startLiveTracking() {
        trackingService = Executors.newSingleThreadScheduledExecutor();
        trackingService.scheduleAtFixedRate(() -> {
            liveLocation = locationAPI.getLiveLocation();
            System.out.println("\n[Location Update] " + liveLocation);
        }, 0, 30, TimeUnit.SECONDS);
    }

    public void stopTracking() {
        if(trackingService != null) trackingService.shutdown();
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
}


public class Comida {
    private static List<Restaurant> restaurants = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static Customer currentCustomer;

    public static void main(String[] args) {
        initializeRestaurants();
        showWelcomeScreen();
    }

    private static void initializeRestaurants() {
        restaurants.add(new Restaurant("Karachi Darbar", "F-7", 
            "karachi_admin", "pass123", "BBQ"));
        restaurants.add(new Restaurant("Lal Qila", "Blue Area", 
            "lalqila_admin", "qila456", "MUGHLAI"));
        restaurants.add(new Restaurant("Chop Chop", "G-9", 
            "chop_admin", "chop789", "FAST_FOOD"));
    }

    private static void showWelcomeScreen() {
        System.out.println("Welcome to Comida!");
        System.out.println("Are you a:");
        System.out.println("1. Customer");
        System.out.println("2. Restaurant Owner");
        System.out.print("Select option: ");
        
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        switch(choice) {
            case 1:
                handleCustomer();
                break;
            case 2:
                handleRestaurantOwner();
                break;
            default:
                System.out.println("Invalid choice!");
                showWelcomeScreen();
                break;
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
        for(int i = 0; i < restaurants.size(); i++) {
            System.out.printf("%d. %s - %s%n", i + 1, 
                restaurants.get(i).getName(), 
                restaurants.get(i).getLocation());
        }
        
        System.out.print("Select restaurant: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        
        if(choice > 0 && choice <= restaurants.size()) {
            showRestaurantMenu(restaurants.get(choice - 1));
        }
    }

    private static void showRestaurantMenu(Restaurant restaurant) {
        Map<String, Double> menu = restaurant.getMenu();
        System.out.println("\nMenu for " + restaurant.getName());
        System.out.println("Theme: " + restaurant.getTheme());

        List<String> menuItems = new ArrayList<>(menu.keySet());
        while(true) {
            System.out.println("\nAvailable Items:");
            for(int i = 0; i < menuItems.size(); i++) {
                System.out.printf("%d. %-20s PKR %.2f%n", 
                    i+1, menuItems.get(i), menu.get(menuItems.get(i)));
            }
            
            System.out.println("\n1. Add item to cart");
            System.out.println("2. Remove item from cart");
            System.out.println("3. Checkout");
            System.out.println("4. Use voice commands");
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
                handleCheckout();
                break;
            case 4:
                handleVoiceCommands();
                break;
            default:
                System.out.println("Invalid option, try again.");
                break;
        }

        }
    }
    
    private static void handleAddItem(List<String> menuItems) {
        System.out.print("Enter the number of the item you want to add: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= menuItems.size()) {
            String item = menuItems.get(choice - 1);
            currentCustomer.addToCart(item);
            System.out.println(item + " added to cart.");
        } else {
            System.out.println("Invalid item number.");
        }
    }

    private static void handleRemoveItem() {
        System.out.println("\nItems in your cart:");
        List<String> cart = currentCustomer.getCart();
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }
        
        for (int i = 0; i < cart.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, cart.get(i));
        }
        
        System.out.print("\nEnter the number of the item you want to remove: ");
        int choice = scanner.nextInt();
        scanner.nextLine();
        if (choice > 0 && choice <= cart.size()) {
            String item = cart.get(choice - 1);
            currentCustomer.removeFromCart(item);
            System.out.println(item + " removed from cart.");
        } else {
            System.out.println("Invalid item number.");
        }
    }
    
    private static void handleCheckout() {
        List<String> cart = currentCustomer.getCart();
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty, cannot checkout.");
            return;
        }

        double totalAmount = 0;
        for (String item : cart) {
            totalAmount += restaurants.get(0).getMenu().get(item); 
        }

        Order order = new Order(cart, totalAmount);
        order.displayOrder();
        currentCustomer.clearCart();
    }

    private static void handleVoiceCommands() {
        System.out.println("Voice command options are available here.");
     
    }

    private static void handleRestaurantOwner() {
        System.out.print("Enter restaurant username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        
        Restaurant restaurant = null;
        for (Restaurant r : restaurants) {
            if (r.validateCredentials(username, password)) {
                restaurant = r;
                break;
            }
        }
        
        if (restaurant != null) {
            manageRestaurant(restaurant);
        } else {
            System.out.println("Invalid credentials, returning to the main menu.");
            showWelcomeScreen();
        }
    }

    private static void manageRestaurant(Restaurant restaurant) {
        System.out.println("\nManaging " + restaurant.getName());
        while (true) {
            System.out.println("\n1. Add menu item");
            System.out.println("2. Remove menu item");
            System.out.println("3. View menu");
            System.out.println("4. Exit");
            System.out.print("Select option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
            case 1:
                handleAddMenuItem(restaurant);
                break;
            case 2:
                handleRemoveMenuItem(restaurant);
                break;
            case 3:
                handleViewMenu(restaurant);
                break;
            case 4:
                System.out.println("Exiting restaurant management.");
                return;
            default:
                System.out.println("Invalid option, try again.");
                break;
        }

        }
    }

    private static void handleAddMenuItem(Restaurant restaurant) {
        System.out.print("Enter menu item name: ");
        String itemName = scanner.nextLine();
        System.out.print("Enter item price: ");
        double itemPrice = scanner.nextDouble();
        scanner.nextLine();
        
        restaurant.addMenuItem(itemName, itemPrice);
        System.out.println(itemName + " added to the menu.");
    }

    private static void handleRemoveMenuItem(Restaurant restaurant) {
        System.out.print("Enter menu item name to remove: ");
        String itemName = scanner.nextLine();
        
        restaurant.removeMenuItem(itemName);
        System.out.println(itemName + " removed from the menu.");
    }

    private static void handleViewMenu(Restaurant restaurant) {
        Map<String, Double> menu = restaurant.getMenu();
        System.out.println("\nMenu for " + restaurant.getName());
        for (Map.Entry<String, Double> entry : menu.entrySet()) {
            System.out.printf("%-20s PKR %.2f%n", entry.getKey(), entry.getValue());
        }
    }
}


