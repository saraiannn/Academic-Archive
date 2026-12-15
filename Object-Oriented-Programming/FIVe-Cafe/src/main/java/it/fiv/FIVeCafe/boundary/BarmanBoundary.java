package it.fiv.FIVeCafe.boundary;

import it.fiv.FIVeCafe.control.OrderController;
import it.fiv.FIVeCafe.entity.Order;
import it.fiv.FIVeCafe.observer.OrderObserver;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class BarmanBoundary implements OrderObserver{
    private final OrderController controller = OrderController.getInstance();
    private final VBox root = new VBox(10);
    // text lines on the screen
    private final ListView<String> orderListView = new ListView<>();
    // real Order type objects (same order as the rows of the list on screen)
    private final List<Order> orders = new ArrayList<>();

    public BarmanBoundary() {
        Label title = new Label("Orders");
        title.getStyleClass().add("title");
        Button nextButton = new Button("Next status");
        nextButton.setOnAction(event -> advanceSelectedOrder());
        root.getChildren().setAll(title, orderListView, nextButton);

        // the barman subscribes to the controller
        controller.addObserver(this);
    }

    public Parent getView() {
        return root;
    }

    // called by the controller every time an order changes
    @Override
    public void updateOrder(Order order) {
        if (!orders.contains(order)) {
            orders.add(order);
        }
        refreshList();
    }

    private void advanceSelectedOrder() {
        // allows to change the status of the selected order
        int index = orderListView.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            showAlert(Alert.AlertType.INFORMATION, "Select an order first");
            return;
        }
        Order order = orders.get(index);
        try {
            // calling updateOrder() method from within the OrderController
            controller.moveOrderToNextStatus(order.getOrderId());
        } catch (RuntimeException e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    // changes the status text on the screen
    private void refreshList() {
        int selected = orderListView.getSelectionModel().getSelectedIndex();
        // clear() allows the rows with the old status to be canceled after the status gets changed
        orderListView.getItems().clear();
        for (Order order : orders) {
            orderListView.getItems().add("Order " + order.getOrderId() + " - " + order.getStatus());
        }
        if (selected >= 0) {
            orderListView.getSelectionModel().select(selected);
        }
    }

    private void showAlert(Alert.AlertType type, String text) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(text);
        alert.showAndWait();
    }
}
