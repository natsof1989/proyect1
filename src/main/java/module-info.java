module com.mycompany.proyect1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.mail;
    requires com.google.gson;
    requires jbcrypt;

    /*
     * JasperReports queda declarado en el pom.xml, pero no se fuerza aqui
     * todavia porque sus artefactos auxiliares suelen comportarse como
     * modulos automaticos y es mas estable agregarlos cuando realmente
     * importes sus clases en el codigo.
     */

    opens com.mycompany.proyect1 to javafx.fxml;
    exports com.mycompany.proyect1;
}
