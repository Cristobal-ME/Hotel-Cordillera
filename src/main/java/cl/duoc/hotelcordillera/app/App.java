package cl.duoc.hotelcordillera.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/hotelcordillera/view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Hotel Cordillera");
        stage.setScene(scene);
        stage.show();
    }
}
