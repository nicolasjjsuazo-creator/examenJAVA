module com.example.examen_javafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires com.almasb.fxgl.all;

    opens com.example.examen_javafx to javafx.fxml;
    opens com.example.examen_javafx.Controller to javafx.fxml;
    opens com.example.examen_javafx.Model to javafx.base;

    exports com.example.examen_javafx;
    exports com.example.examen_javafx.Conexion;
    exports com.example.examen_javafx.Controller;
    exports com.example.examen_javafx.Dao;
    exports com.example.examen_javafx.Model;
}