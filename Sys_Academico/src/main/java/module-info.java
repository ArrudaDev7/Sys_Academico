module org.sys_academico {

    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires java.sql;
    requires java.naming;
    requires java.desktop;

    requires static lombok;

    opens org.sys_academico.Model to
            org.hibernate.orm.core,
            javafx.base,
            lombok;

    opens org.sys_academico.Controller to javafx.fxml;
    opens org.sys_academico.view to javafx.fxml;

    opens org.sys_academico to javafx.fxml;

    exports org.sys_academico;
}