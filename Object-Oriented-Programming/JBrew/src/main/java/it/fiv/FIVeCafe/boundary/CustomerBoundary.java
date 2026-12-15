package it.fiv.FIVeCafe.boundary;

import it.fiv.FIVeCafe.control.BeverageFactory;
import it.fiv.FIVeCafe.control.OrderController;
import it.fiv.FIVeCafe.entity.Beverage;
import it.fiv.FIVeCafe.entity.BeverageCategory;
import it.fiv.FIVeCafe.entity.BeverageType;
import it.fiv.FIVeCafe.entity.Extra;
import it.fiv.FIVeCafe.entity.Order;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert;

import java.util.HashSet;
import java.util.Set;

public class CustomerBoundary {
    private final OrderController controller = OrderController.getInstance();
    private final VBox root = new VBox(10);
    private Order currentOrder;

    // elements of the menu screen
    private final ComboBox<BeverageCategory> categoryBox = new ComboBox<>();
    private final ComboBox<BeverageType> typeBox = new ComboBox<>();

    private final CheckBox milkBox = new CheckBox("Milk");
    private final CheckBox sugarBox = new CheckBox("Sugar");
    private final CheckBox caramelBox = new CheckBox("Caramel");
    private final CheckBox cocoaBox = new CheckBox("Cocoa");

    private final Label priceLabel = new Label("Price: -");
    private final Label cartLabel = new Label("");
    private final Label totalLabel = new Label("Total: 0.00€");
    private final Label messageLabel = new Label("");

    public CustomerBoundary() {
        showStartScreen();
    }

    // delivers the complete UI layout of this view to the main Scene
    public Parent getView() {
        return root;
    }

    private void showAlert(Alert.AlertType type, String text) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }

    private void showStartScreen() {
        Label title = new Label("FIVe Cafè");
        title.getStyleClass().add("title");
        Button startButton = new Button("Start Order");
        startButton.setOnAction(event -> {
            currentOrder = controller.startOrder();
            messageLabel.setText("");
            showMenuScreen();
        });
        // clears any existing elements from the root container and replaces them with title and startButton
        root.getChildren().setAll(title, startButton, messageLabel);
    }

    private void showMenuScreen() {
        resetMenu();
        categoryBox.getItems().setAll(BeverageCategory.values());
        categoryBox.setOnAction(event -> {
            //.getValue() belongs to ComboBox and returns the element selected by the customer in the menu
            BeverageCategory category = categoryBox.getValue();
            if(category != null) {
                typeBox.getItems().setAll(BeverageType.getBeveragesByCategory(category));
            }
        });

        // every change of drink or extras recalculates the price
        typeBox.setOnAction(event -> updatePrice());
        milkBox.setOnAction(event -> updatePrice());
        sugarBox.setOnAction(event -> updatePrice());
        caramelBox.setOnAction(event -> updatePrice());
        cocoaBox.setOnAction(event -> updatePrice());

        Button addToCartButton = new Button("Add to cart");
        addToCartButton.setOnAction(event -> {
            if(typeBox.getValue() == null) {
                messageLabel.setText("Choose a drink first");
                return;
            }
            try {
                controller.addToCart(typeBox.getValue(), selectedExtras(), currentOrder.getOrderId());
                messageLabel.setText("");
                updateCart();
                resetExtras();
                updatePrice();
            } catch (RuntimeException e) {
                messageLabel.setText(e.getMessage());
            }
        });

        Button payButton = new Button("Pay");
        payButton.setOnAction(event -> {
            try {
                controller.pay(currentOrder.getOrderId());
                showAlert(Alert.AlertType.INFORMATION, "Order " + currentOrder.getOrderId() + " paid");
                showStartScreen();
            } catch (RuntimeException e) {
                messageLabel.setText(e.getMessage());
            }
        });

        Button cancelButton = new Button("Cancel");
        cancelButton.setOnAction(event -> {
            try {
                controller.cancelOrder(currentOrder.getOrderId());
                showAlert(Alert.AlertType.INFORMATION, "Order cancelled");
                showStartScreen();
            } catch (RuntimeException e) {
                messageLabel.setText(e.getMessage());
            }
        });

        root.getChildren().setAll(categoryBox, typeBox, milkBox, sugarBox, caramelBox, cocoaBox, priceLabel, addToCartButton, cartLabel, totalLabel, payButton, cancelButton, messageLabel);
    }

    //clears the menu when a new order starts
    private void resetMenu() {
        categoryBox.setValue(null);
        typeBox.getItems().clear();
        typeBox.setValue(null);
        resetExtras();
        priceLabel.setText("Price: -");
        cartLabel.setText("");
        totalLabel.setText("Total: 0.00€");
    }

    // unticks all the extras
    private void resetExtras() {
        milkBox.setSelected(false);
        sugarBox.setSelected(false);
        caramelBox.setSelected(false);
        cocoaBox.setSelected(false);
    }

    // returning the extras ticked by the customer
    private Set<Extra> selectedExtras() {
        Set<Extra> extras = new HashSet<>();
        BeverageType type = typeBox.getValue();
        if(type == null) {
            return extras;
        }
        // some drinks do not allow extras: in that case the set stays empty
        if (!type.allowsExtras()) {
            return extras;
        }
        if (milkBox.isSelected()) {
            extras.add(Extra.MILK);
        }
        if (sugarBox.isSelected()) {
            extras.add(Extra.SUGAR);
        }
        if (caramelBox.isSelected()) {
            extras.add(Extra.CARAMEL);
        }
        if (cocoaBox.isSelected()) {
            extras.add(Extra.COCOA);
        }
        return extras;
    }

    private void updatePrice() {
        BeverageType type = typeBox.getValue();
        if(type == null) {
            priceLabel.setText("Price: -");
            return;
        }
        double price = BeverageFactory.createBeverage(type, selectedExtras()).getBeveragePrice();
        priceLabel.setText("Price: " + String.format("%.2f", price) + "€");
    }

    private void updateCart() {
        String text = "";
        for(Beverage beverage : currentOrder.getBeverageList()) {
            text = text + beverage.getBeverageName() + " - " + String.format("%.2f", beverage.getBeveragePrice()) + "€\n";
        }
        cartLabel.setText(text);
        totalLabel.setText("Total: " + String.format("%.2f", currentOrder.getTotalPrice()) + "€");
    }

}
