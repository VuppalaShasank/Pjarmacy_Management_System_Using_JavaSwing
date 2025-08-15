package project;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

// Main Class
public class PharmacyManagementSystem {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OpeningFrame());
    }
}

// Opening Frame
class OpeningFrame extends JFrame {
    public OpeningFrame() {
        setTitle("Pharmacy Management System - Welcome");
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel welcomeLabel = new JLabel("Welcome to Amrita Pharmacy", SwingConstants.CENTER);
        JButton startButton = new JButton("Start");

        startButton.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        setLayout(new BorderLayout());
        add(welcomeLabel, BorderLayout.CENTER);
        add(startButton, BorderLayout.SOUTH);

        setVisible(true);
    }
}

// Login Frame
class LoginFrame extends JFrame {
    private final UserManagement userManagement;

    public LoginFrame() {
        setTitle("Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        userManagement = UserManagement.getInstance();

        JPanel panel = new JPanel(new GridLayout(4, 2));
        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField();
        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField();
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");

        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            if (userManagement.authenticate(username, password)) {
                User user = userManagement.getUser(username);
                new MainFrame(user);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        registerButton.addActionListener(e -> new RegisterFrame());

        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(loginButton);
        panel.add(registerButton);

        add(panel);
        setVisible(true);
    }
}

// Register Frame
class RegisterFrame extends JFrame {
    private final UserManagement userManagement;

    public RegisterFrame() {
        setTitle("Register");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        userManagement = UserManagement.getInstance();

        JPanel panel = new JPanel(new GridLayout(6, 2));
        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField();
        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField();
        JLabel roleLabel = new JLabel("Role:");
        JComboBox<String> roleComboBox = new JComboBox<>(new String[]{"Patient", "Pharmacist", "Administrator"});
        JButton registerButton = new JButton("Register");

        registerButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String role = (String) roleComboBox.getSelectedItem();
            if (userManagement.registerUser(username, password, role)) {
                JOptionPane.showMessageDialog(this, "Registration successful", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Username already exists", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(roleLabel);
        panel.add(roleComboBox);
        panel.add(new JLabel());
        panel.add(registerButton);

        add(panel);
        setVisible(true);
    }
}

// Main Frame
class MainFrame extends JFrame {
    private final Pharmacy pharmacy;
    private final User user;

    public MainFrame(User user) {
        this.user = user;
        setTitle("Pharmacy Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        pharmacy = new Pharmacy();
        pharmacy.addCommonMedicines();
        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Pharmacy Management System", SwingConstants.CENTER);
        add(titleLabel, BorderLayout.NORTH);

        JTextArea displayArea = new JTextArea();
        displayArea.setEditable(false);
        add(new JScrollPane(displayArea), BorderLayout.CENTER);

        JPanel panel = new JPanel();
        JButton addButton = new JButton("Add Medicine");
        JButton listButton = new JButton("List Medicines");
        JButton cartButton = new JButton("View Cart");
        JButton profileButton = new JButton("My Profile");
        JButton chooseMedicineButton = new JButton("Choose Medicine");

        if (!user.getRole().equals("Patient")) {
            addButton.addActionListener(e -> new AddMedicineFrame(pharmacy, displayArea));
        } else {
            addButton.setEnabled(false);
        }

        listButton.addActionListener(e -> displayArea.setText(pharmacy.listMedicines()));
        cartButton.addActionListener(e -> new CartFrame(pharmacy, user));
        profileButton.addActionListener(e -> new ProfileFrame(user));
        chooseMedicineButton.addActionListener(e -> new ChooseMedicineFrame(pharmacy, user, displayArea));

        panel.add(addButton);
        panel.add(listButton);
        panel.add(cartButton);
        panel.add(profileButton);
        panel.add(chooseMedicineButton);
        add(panel, BorderLayout.SOUTH);

        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });
        panel.add(backButton);

        setVisible(true);
    }
}

// User Class
class User {
    private final String username;
    private final String password;
    private final String role;
    private final ShoppingCart cart;

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.cart = new ShoppingCart();
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public ShoppingCart getCart() {
        return cart;
    }

    public boolean validatePassword(String password) {
        return this.password.equals(password);
    }
}

// User Management Class
class UserManagement {
    private static UserManagement instance;
    private final Map<String, User> users;

    private UserManagement() {
        users = new HashMap<>();
    }

    public static UserManagement getInstance() {
        if (instance == null) {
            instance = new UserManagement();
        }
        return instance;
    }

    public boolean registerUser(String username, String password, String role) {
        if (users.containsKey(username)) {
            return false;
        }
        users.put(username, new User(username, password, role));
        return true;
    }

    public boolean authenticate(String username, String password) {
        User user = users.get(username);
        return user != null && user.validatePassword(password);
    }

    public User getUser(String username) {
        return users.get(username);
    }
}

// Profile Frame
class ProfileFrame extends JFrame {
    private final User user;

    public ProfileFrame(User user) {
        this.user = user;
        setTitle("My Profile");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(4, 2));
        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField(user.getUsername());
        usernameField.setEditable(false);
        JLabel roleLabel = new JLabel("Role:");
        JTextField roleField = new JTextField(user.getRole());
        roleField.setEditable(false);
        JButton closeButton = new JButton("Close");

        closeButton.addActionListener(e -> dispose());

        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(roleLabel);
        panel.add(roleField);
        panel.add(new JLabel());
        panel.add(closeButton);

        add(panel);
        setVisible(true);
    }
}

// Encapsulation & Abstraction: Medicine Class
class Medicine {
    private final String name;
    private final double price;
    private int quantity;

    public Medicine(String name, double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "Name: " + name + ", Price: " + price + ", Quantity: " + quantity;
    }
}

// Polymorphism & Inheritance: Specific Medicine Types
class PrescriptionMedicine extends Medicine {
    public PrescriptionMedicine(String name, double price, int quantity) {
        super(name, price, quantity);
    }
}

class OverTheCounterMedicine extends Medicine {
    public OverTheCounterMedicine(String name, double price, int quantity) {
        super(name, price, quantity);
    }
}


// ShoppingCart Class
class ShoppingCart {
    private final List<Medicine> cartItems;

    public ShoppingCart() {
        this.cartItems = new ArrayList<>();
    }

    public void addToCart(Medicine medicine) {
        cartItems.add(medicine);
    }

    public void removeFromCart(Medicine medicine) {
        cartItems.remove(medicine);
    }

    public List<Medicine> getCartItems() {
        return new ArrayList<>(cartItems); // Return a copy to prevent external modification
    }

    public String viewCart() {
        StringBuilder cartDetails = new StringBuilder("Shopping Cart:\n");
        for (Medicine medicine : cartItems) {
            cartDetails.append(medicine).append("\n");
        }
        return cartDetails.toString();
    }

    public void clear() {
        cartItems.clear();
    }
}



// Cart Frame
class CartFrame extends JFrame {
    private final ShoppingCart cart;
    private final Pharmacy pharmacy;
    private final JTextArea displayArea;

    public CartFrame(Pharmacy pharmacy, User user) {
        this.pharmacy = pharmacy;
        this.cart = user.getCart();
        setTitle("My Cart");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        displayArea = new JTextArea(cart.viewCart());
        displayArea.setEditable(false);

        JButton purchaseButton = new JButton("Purchase");
        purchaseButton.addActionListener(e -> purchaseItems());

        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(purchaseButton);
        buttonPanel.add(closeButton);

        setLayout(new BorderLayout());
        add(new JScrollPane(displayArea), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void purchaseItems() {
        List<Medicine> items = cart.getCartItems();
        boolean success = true;
        for (Medicine item : items) {
            Medicine pharmacyMedicine = pharmacy.getMedicineByName(item.getName());
            if (pharmacyMedicine != null && pharmacyMedicine.getQuantity() >= item.getQuantity()) {
                pharmacyMedicine.setQuantity(pharmacyMedicine.getQuantity() - item.getQuantity());
            } else {
                success = false;
                break;
            }
        }

        if (success) {
            cart.clear();
            displayArea.setText(cart.viewCart());
            JOptionPane.showMessageDialog(this, "Purchase successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Purchase failed. Not enough stock.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// Choose Medicine Frame
class ChooseMedicineFrame extends JFrame {
    public ChooseMedicineFrame(Pharmacy pharmacy, User user, JTextArea displayArea) {
        setTitle("Choose Medicine");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout());
        JTextArea medicineListArea = new JTextArea(pharmacy.listMedicines());
        medicineListArea.setEditable(false);
        panel.add(new JScrollPane(medicineListArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(4, 2));
        JLabel medicineNameLabel = new JLabel("Medicine Name:");
        JTextField medicineNameField = new JTextField();
        JLabel quantityLabel = new JLabel("Quantity:");
        JTextField quantityField = new JTextField();
        JButton addToCartButton = new JButton("Add to Cart");

        addToCartButton.addActionListener(e -> {
            String medicineName = medicineNameField.getText();
            int quantity = Integer.parseInt(quantityField.getText());
            Medicine selectedMedicine = pharmacy.getMedicineByName(medicineName);
            if (selectedMedicine != null) {
                if (selectedMedicine.getQuantity() >= quantity) {
                    user.getCart().addToCart(new Medicine(medicineName, selectedMedicine.getPrice(), quantity));
                    selectedMedicine.setQuantity(selectedMedicine.getQuantity() - quantity);
                    displayArea.setText("Medicine added to cart: " + selectedMedicine.getName() + " (Quantity: " + quantity + ")");
                    medicineListArea.setText(pharmacy.listMedicines());
                } else {
                    displayArea.setText("Not enough stock for the requested quantity");
                }
            } else {
                displayArea.setText("Medicine not found");
            }
        });

        bottomPanel.add(medicineNameLabel);
        bottomPanel.add(medicineNameField);
        bottomPanel.add(quantityLabel);
        bottomPanel.add(quantityField);
        bottomPanel.add(addToCartButton);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }
}

// Pharmacy Class
class Pharmacy {
    private final List<Medicine> medicines;

    public Pharmacy() {
        this.medicines = new ArrayList<>();
    }

    public void addMedicine(Medicine medicine) {
        medicines.add(medicine);
    }

    public void addCommonMedicines() {
        addMedicine(new OverTheCounterMedicine("Paracetamol", 10.0, 50));
        addMedicine(new PrescriptionMedicine("Amoxicillin", 20.0, 30));
        addMedicine(new OverTheCounterMedicine("Ibuprofen", 8.0, 100));
        addMedicine(new OverTheCounterMedicine("Aspirin", 5.0, 75));
        addMedicine(new PrescriptionMedicine("Metformin", 15.0, 40));
        addMedicine(new PrescriptionMedicine("Lisinopril", 18.0, 25));
        addMedicine(new OverTheCounterMedicine("Cough Syrup", 12.0, 60));
        addMedicine(new PrescriptionMedicine("Atorvastatin", 22.0, 50));
    }


    public String listMedicines() {
        return medicines.stream()
                .map(Medicine::toString)
                .collect(Collectors.joining("\n"));
    }

    public Medicine getMedicineByName(String name) {
        for (Medicine medicine : medicines) {
            if (medicine.getName().equalsIgnoreCase(name)) {
                return medicine;
            }
        }
        return null;
    }
}

// Add Medicine Frame
class AddMedicineFrame extends JFrame {
    public AddMedicineFrame(Pharmacy pharmacy, JTextArea displayArea) {
        setTitle("Add Medicine");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2));
        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField();
        JLabel priceLabel = new JLabel("Price:");
        JTextField priceField = new JTextField();
        JLabel quantityLabel = new JLabel("Quantity:");
        JTextField quantityField = new JTextField();
        JLabel typeLabel = new JLabel("Type:");
        JComboBox<String> typeComboBox = new JComboBox<>(new String[]{"Prescription", "Over the Counter"});
        JButton addButton = new JButton("Add");

        addButton.addActionListener(e -> {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());
            String type = (String) typeComboBox.getSelectedItem();

            Medicine medicine;
            if (type.equals("Prescription")) {
                medicine = new PrescriptionMedicine(name, price, quantity);
            } else {
                medicine = new OverTheCounterMedicine(name, price, quantity);
            }

            pharmacy.addMedicine(medicine);
            displayArea.setText("Medicine added: " + medicine);
            dispose();
        });

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(priceLabel);
        panel.add(priceField);
        panel.add(quantityLabel);
        panel.add(quantityField);
        panel.add(typeLabel);
        panel.add(typeComboBox);
        panel.add(new JLabel());
        panel.add(addButton);

        add(panel);
        setVisible(true);
    }
}