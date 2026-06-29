module com.invoiceapp {
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires jbcrypt;
    requires java.desktop;

    opens com.invoiceapp.controllers to javafx.fxml;
    opens com.invoiceapp.models to javafx.base;
    exports com.invoiceapp;
}
