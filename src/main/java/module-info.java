module com.jschxll.tetris {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.naming;
    requires java.sql;
    requires java.desktop;
    requires javafx.media;


    opens com.jschxll.tetris to javafx.fxml;
    exports com.jschxll.tetris;
}