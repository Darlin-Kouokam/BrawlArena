module g62415.prj4.BrawlArena {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires tess4j;
    requires jdk.compiler;
    requires java.desktop;


    opens g62415.prj4.BrawlArena to javafx.fxml;
    exports g62415.prj4.BrawlArena;
    exports g62415.prj4.BrawlArena.Controller;
    exports g62415.prj4.BrawlArena.model;
    opens g62415.prj4.BrawlArena.Controller to javafx.fxml;
}