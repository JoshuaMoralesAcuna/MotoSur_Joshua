module org.example.motosur {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.motosur to javafx.fxml;
    exports org.example.motosur;
}