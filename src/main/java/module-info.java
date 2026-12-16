
module org.example.motosur {

    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;

    opens org.example.motosur to javafx.fxml;
    exports org.example.motosur;
}

