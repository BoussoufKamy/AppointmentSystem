package ui_launcher;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ui_admin.AdminApp;
import ui_client.ClientApp;

public class LauncherApp extends Application {

    @Override
    public void start(Stage stage) {

        Label title = new Label("Appointment System");
        title.getStyleClass().add("title");

        Label subtitle = new Label("Choose a mode to start:");
        subtitle.getStyleClass().add("subtitle");

        Button clientBtn = new Button("Open Client");
        clientBtn.getStyleClass().add("btn-primary");

        Button adminBtn = new Button("Open Admin");
        adminBtn.getStyleClass().add("btn-danger");

        clientBtn.setMaxWidth(Double.MAX_VALUE);
        adminBtn.setMaxWidth(Double.MAX_VALUE);

        clientBtn.setOnAction(e -> {
            try {
                new ClientApp().start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        adminBtn.setOnAction(e -> {
            try {
                new AdminApp().start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox root = new VBox(12, title, subtitle, clientBtn, adminBtn);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("card");

        Scene scene = new Scene(root, 360, 240);

        var cssUrl = getClass().getResource("/theme.css");
        if (cssUrl == null) {
            throw new RuntimeException("theme.css not found. Put it in resources and mark Resources Root.");
        }
        scene.getStylesheets().add(cssUrl.toExternalForm());

        stage.setTitle("Launcher");
        stage.setScene(scene);
        stage.show();
    }
}
