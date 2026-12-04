module dev.jd06p.caso_pixelvault {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;

    opens dev.jd06p.caso_pixelvault.controller to javafx.fxml;
    exports dev.jd06p.caso_pixelvault;
}