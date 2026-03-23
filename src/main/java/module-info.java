module org.example.slideshow {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.slideshow to javafx.fxml;
    exports org.example.slideshow;
}