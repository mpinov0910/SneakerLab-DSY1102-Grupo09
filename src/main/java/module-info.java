module cl.duoc.sneakerlab {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.sneakerlab to javafx.fxml;
    opens cl.duoc.sneakerlab.controller to javafx.fxml;
    opens cl.duoc.sneakerlab.model to javafx.base;

    exports cl.duoc.sneakerlab;
    exports cl.duoc.sneakerlab.controller;
    exports cl.duoc.sneakerlab.model;
    exports cl.duoc.sneakerlab.dao;
    exports cl.duoc.sneakerlab.repository;
}