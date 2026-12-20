package ElectronicStore;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class StoreGUI {
    JFrame frame;
    CardLayout cardLayout;
    JPanel mainPanel;

    ArrayList<Product> products = new ArrayList<>();
    Product selectedProduct;

    JTable productsTable;
    DefaultTableModel tableModel;
    JTable customerProductsTable;
    DefaultTableModel customerTableModel;

    JTextField idField;
    JTextField nameField;
    JTextField descriptionField;
    JTextField priceField;
    JTextField stockField;

    Color backgroundColor = new Color(24, 28, 36);
    Color panelColor = new Color(35, 41, 52);
    Color textColor = new Color(240, 240, 240);
    Color secondaryColor = new Color(170, 180, 195);
    Color blueColor = new Color(45, 110, 190);
    Color greenColor = new Color(40, 145, 100);
    Color redColor = new Color(190, 65, 65);
    Color grayColor = new Color(85, 95, 110);

    Order currentOrder;
    JLabel totalLabel;
    int nextOrderId = 1;
    JTextField customerNameField;
    JSpinner quantitySpinner;
    JTable cartTable;
    DefaultTableModel cartTableModel;

    public StoreGUI() {
        frame = new JFrame("Electronic Store");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 650);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(createHomePanel(), "HOME");
        mainPanel.add(createAdminPanel(), "ADMIN");
        mainPanel.add(createCustomerPanel(), "CUSTOMER");

        frame.add(mainPanel);
        cardLayout.show(mainPanel, "HOME");
        frame.setVisible(true);
    }

    JPanel createHomePanel() {
        JPanel homePanel = new JPanel(new BorderLayout());
        homePanel.setBackground(backgroundColor);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(backgroundColor);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(100, 20, 30, 20));

        JLabel title = new JLabel("ELECTRONIC STORE", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 34));
        title.setForeground(textColor);

        JLabel subtitle = new JLabel("Manage your products and orders", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(secondaryColor);
        headerPanel.add(title);
        headerPanel.add(subtitle);

        JPanel buttonsPanel = new JPanel(new GridLayout(3, 1, 0, 18));
        buttonsPanel.setBackground(backgroundColor);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(20, 250, 100, 250));

        JButton adminButton = createButton("ADMIN", blueColor);
        JButton customerButton = createButton("CUSTOMER", greenColor);
        JButton exitButton = createButton("EXIT", redColor);

        adminButton.addActionListener(e -> cardLayout.show(mainPanel, "ADMIN"));
        customerButton.addActionListener(e -> {
            refreshCustomerProducts();
            cardLayout.show(mainPanel, "CUSTOMER");
        });
        exitButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(frame, "Are you sure you want to exit?",
                    "Exit", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) System.exit(0);
        });

        buttonsPanel.add(adminButton);
        buttonsPanel.add(customerButton);
        buttonsPanel.add(exitButton);
        homePanel.add(headerPanel, BorderLayout.NORTH);
        homePanel.add(buttonsPanel, BorderLayout.CENTER);
        return homePanel;
    }

    JPanel createAdminPanel() {
        JPanel adminPanel = new JPanel(new BorderLayout(15, 15));
        adminPanel.setBackground(backgroundColor);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(backgroundColor);

        JLabel title = new JLabel("ADMIN PANEL");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(textColor);

        JButton backButton = createButton("BACK", grayColor);
        backButton.setPreferredSize(new Dimension(110, 40));
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "HOME"));
        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(backButton, BorderLayout.EAST);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 12, 12));
        formPanel.setBackground(panelColor);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(grayColor),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        idField = new JTextField();
        nameField = new JTextField();
        descriptionField = new JTextField();
        priceField = new JTextField();
        stockField = new JTextField();

        addFormField(formPanel, "Product ID", idField);
        addFormField(formPanel, "Product Name", nameField);
        addFormField(formPanel, "Description", descriptionField);
        addFormField(formPanel, "Price", priceField);
        addFormField(formPanel, "Stock Quantity", stockField);

        String[] columns = {"ID", "Product Name", "Price", "Stock"};
        tableModel = createTableModel(columns);
        productsTable = new JTable(tableModel);
        styleTable(productsTable);
        productsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedProduct();
        });

        JScrollPane scrollPane = new JScrollPane(productsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(grayColor));

        JPanel actionsPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        actionsPanel.setBackground(backgroundColor);
        JButton addButton = createButton("ADD PRODUCT", greenColor);
        JButton updateButton = createButton("UPDATE", blueColor);
        JButton deleteButton = createButton("DELETE", redColor);
        JButton clearButton = createButton("CLEAR", grayColor);

        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        clearButton.addActionListener(e -> clearForm());

        actionsPanel.add(addButton);
        actionsPanel.add(updateButton);
        actionsPanel.add(deleteButton);
        actionsPanel.add(clearButton);

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBackground(backgroundColor);
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        adminPanel.add(headerPanel, BorderLayout.NORTH);
        adminPanel.add(centerPanel, BorderLayout.CENTER);
        adminPanel.add(actionsPanel, BorderLayout.SOUTH);
        return adminPanel;
    }

    JPanel createCustomerPanel() {
        JPanel customerPanel = new JPanel(new BorderLayout(10, 10));
        customerPanel.setBackground(backgroundColor);

        JLabel title = new JLabel("CUSTOMER PAGE", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(textColor);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(backgroundColor);
        topPanel.add(title, BorderLayout.CENTER);

        JPanel customerInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        customerInfoPanel.setBackground(panelColor);

        JLabel nameLabel = new JLabel("Customer Name:");
        nameLabel.setForeground(textColor);
        customerNameField = new JTextField(15);
        customerNameField.setFont(new Font("Arial", Font.PLAIN, 15));

        JLabel quantityLabel = new JLabel("Quantity:");
        quantityLabel.setForeground(textColor);
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

        JButton addToCartButton = createButton("ADD TO CART", greenColor);
        addToCartButton.addActionListener(e -> addToCart());
        customerInfoPanel.add(nameLabel);
        customerInfoPanel.add(customerNameField);
        customerInfoPanel.add(quantityLabel);
        customerInfoPanel.add(quantitySpinner);
        customerInfoPanel.add(addToCartButton);
        topPanel.add(customerInfoPanel, BorderLayout.SOUTH);
        customerPanel.add(topPanel, BorderLayout.NORTH);

        customerTableModel = createTableModel(new String[]{"ID", "Product Name", "Price", "Available Stock"});
        customerProductsTable = new JTable(customerTableModel);
        styleTable(customerProductsTable);
        JScrollPane productsScrollPane = new JScrollPane(customerProductsTable);

        cartTableModel = createTableModel(new String[]{"Product Name", "Quantity", "Unit Price", "Subtotal"});
        cartTable = new JTable(cartTableModel);
        styleTable(cartTable);
        JScrollPane cartScrollPane = new JScrollPane(cartTable);

        JPanel tablesPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        tablesPanel.setBackground(backgroundColor);
        tablesPanel.add(productsScrollPane);
        tablesPanel.add(cartScrollPane);
        customerPanel.add(tablesPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setBackground(backgroundColor);

        JButton removeButton = createButton("REMOVE ITEM", redColor);
        removeButton.addActionListener(e -> removeCartItem());
        JButton checkoutButton = createButton("CHECKOUT", greenColor);
        checkoutButton.addActionListener(e -> checkout());
        JButton backButton = createButton("BACK", grayColor);
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "HOME"));

        totalLabel = new JLabel("Total: 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setForeground(textColor);
        bottomPanel.add(removeButton);
        bottomPanel.add(totalLabel);
        bottomPanel.add(checkoutButton);
        bottomPanel.add(backButton);
        customerPanel.add(bottomPanel, BorderLayout.SOUTH);
        return customerPanel;
    }

    void addProduct() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String name = nameField.getText().trim();
            String description = descriptionField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());

            for (Product product : products) {
                if (product.getProductId() == id) {
                    showMessage("Product ID already exists!", "Duplicate ID", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            Product product = new Product(id, name, description, price, stock);
            products.add(product);
            refreshAdminProducts();
            refreshCustomerProducts();
            showMessage("Product added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        } catch (NumberFormatException e) {
            showMessage("Please enter valid numeric values for ID, Price and Stock.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), "Invalid Product", JOptionPane.ERROR_MESSAGE);
        }
    }

    void loadSelectedProduct() {
        int selectedRow = productsTable.getSelectedRow();
        if (selectedRow == -1) return;

        int modelRow = productsTable.convertRowIndexToModel(selectedRow);
        int productId = (int) tableModel.getValueAt(modelRow, 0);
        selectedProduct = findProduct(productId);
        if (selectedProduct == null) return;

        idField.setText(String.valueOf(selectedProduct.getProductId()));
        nameField.setText(selectedProduct.getProductName());
        descriptionField.setText(selectedProduct.getDescription());
        priceField.setText(String.valueOf(selectedProduct.getPrice()));
        stockField.setText(String.valueOf(selectedProduct.getStockQuantity()));
        idField.setEditable(false);
    }

    void clearForm() {
        idField.setText("");
        nameField.setText("");
        descriptionField.setText("");
        priceField.setText("");
        stockField.setText("");
        selectedProduct = null;
        idField.setEditable(true);
        productsTable.clearSelection();
    }

    void addToCart() {
        String customerName = customerNameField.getText().trim();
        if (customerName.isEmpty()) {
            showMessage("Please enter your name first!", "Missing Name", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = customerProductsTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select a product first!", "No Product Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int modelRow = customerProductsTable.convertRowIndexToModel(selectedRow);
            int productId = (int) customerTableModel.getValueAt(modelRow, 0);
            Product product = findProduct(productId);
            if (product == null) throw new IllegalStateException("This product is no longer available");

            Order order = currentOrder == null ? new Order(nextOrderId, customerName) : currentOrder;
            order.addItem(product, (int) quantitySpinner.getValue());

            if (currentOrder == null) {
                currentOrder = order;
                nextOrderId++;
                customerNameField.setEnabled(false);
            }

            refreshCartTable();
            quantitySpinner.setValue(1);
            showMessage("Product added to cart successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            showMessage(e.getMessage(), "Cart Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void removeCartItem() {
        if (currentOrder == null || currentOrder.getItems().isEmpty()) {
            showMessage("Your cart is empty!", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow == -1) {
            showMessage("Please select an item from the cart!", "No Item Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = cartTable.convertRowIndexToModel(selectedRow);
        OrderItem selectedItem = currentOrder.getItems().get(modelRow);
        currentOrder.removeItem(selectedItem.getProduct().getProductId());
        refreshCartTable();
        showMessage("Item removed from cart successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    void refreshCartTable() {
        cartTableModel.setRowCount(0);
        if (currentOrder == null) {
            totalLabel.setText("Total: 0.00");
            return;
        }

        for (OrderItem item : currentOrder.getItems()) {
            cartTableModel.addRow(new Object[]{item.getProduct().getProductName(), item.getQuantity(),
                    item.getUnitPrice(), item.calculateSubtotal()});
        }
        totalLabel.setText(String.format("Total: %.2f", currentOrder.calculateTotal()));
    }

    void checkout() {
        if (currentOrder == null || currentOrder.getItems().isEmpty()) {
            showMessage("Your cart is empty!", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(frame, "Are you sure you want to complete this order?",
                "Confirm Checkout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;

        try {
            Order completedOrder = currentOrder;
            double total = completedOrder.calculateTotal();
            completedOrder.checkout();

            showMessage("Order completed successfully!\n\nCustomer: " + completedOrder.getCustomerName()
                    + "\nOrder ID: " + completedOrder.getOrderId()
                    + "\nDate: " + completedOrder.getOrderDate()
                    + "\n" + String.format("Total: %.2f", total),
                    "Checkout Successful", JOptionPane.INFORMATION_MESSAGE);

            currentOrder = null;
            refreshCartTable();
            refreshCustomerProducts();
            refreshAdminProducts();
            customerNameField.setText("");
            customerNameField.setEnabled(true);
            quantitySpinner.setValue(1);
        } catch (IllegalArgumentException | IllegalStateException e) {
            showMessage(e.getMessage(), "Checkout Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void refreshAdminProducts() {
        tableModel.setRowCount(0);
        for (Product product : products) addProductRow(tableModel, product);
    }

    void refreshCustomerProducts() {
        customerTableModel.setRowCount(0);
        for (Product product : products) addProductRow(customerTableModel, product);
    }

    void updateProduct() {
        if (selectedProduct == null) {
            showMessage("Please select a product first!", "No Product Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String name = nameField.getText().trim();
            String description = descriptionField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());

            if (name.isEmpty()) throw new IllegalArgumentException("Product name cannot be empty");
            if (!Double.isFinite(price) || price < 0) throw new IllegalArgumentException("Invalid product price");
            if (stock < 0) throw new IllegalArgumentException("Stock quantity cannot be negative");

            selectedProduct.setProductName(name);
            selectedProduct.setDescription(description);
            selectedProduct.setPrice(price);
            selectedProduct.setStockQuantity(stock);

            refreshAdminProducts();
            refreshCustomerProducts();
            clearForm();
            showMessage("Product updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            showMessage("Price and Stock must be valid numbers!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    void deleteProduct() {
        if (selectedProduct == null) {
            showMessage("Please select a product first!", "No Product Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (currentOrder != null) {
            for (OrderItem item : currentOrder.getItems()) {
                if (item.getProduct().getProductId() == selectedProduct.getProductId()) {
                    showMessage("This product is in the active cart and cannot be deleted.",
                            "Product In Cart", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
        }

        int choice = JOptionPane.showConfirmDialog(frame, "Are you sure you want to delete this product?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;

        products.remove(selectedProduct);
        refreshAdminProducts();
        refreshCustomerProducts();
        clearForm();
        showMessage("Product deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    Product findProduct(int productId) {
        for (Product product : products) {
            if (product.getProductId() == productId) return product;
        }
        return null;
    }

    void addProductRow(DefaultTableModel model, Product product) {
        model.addRow(new Object[]{product.getProductId(), product.getProductName(),
                product.getPrice(), product.getStockQuantity()});
    }

    DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setForeground(textColor);
        table.setBackground(panelColor);
        table.setSelectionBackground(blueColor);
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(grayColor);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);
    }

    void addFormField(JPanel panel, String labelText, JTextField textField) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(textColor);

        textField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        textField.setBackground(new Color(241, 243, 245));
        textField.setForeground(new Color(32, 36, 43));
        textField.setCaretColor(new Color(32, 36, 43));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 210, 218)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        panel.add(label);
        panel.add(textField);
    }

    JButton createButton(String text, Color buttonColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(buttonColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { button.setBackground(buttonColor.brighter()); }
            @Override
            public void mouseExited(MouseEvent e) { button.setBackground(buttonColor); }
        });
        return button;
    }

    void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(frame, message, title, messageType);
    }
}
