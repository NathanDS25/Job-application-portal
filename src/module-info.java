module jobportalapp {
    requires transitive javafx.controls;
    requires transitive javafx.fxml;
    requires transitive javafx.graphics;
    requires transitive javafx.base;
    requires java.desktop;
    requires java.logging;
    requires java.sql;
    
    exports controllers;
    opens controllers to javafx.fxml, javafx.graphics, javafx.base;
}