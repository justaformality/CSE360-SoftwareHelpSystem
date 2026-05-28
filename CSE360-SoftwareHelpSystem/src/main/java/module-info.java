module HelloWorldJavaFX {
	
	opens com.example to javafx.graphics, javafx.fxml, javafx.base;
	requires java.sql;
	requires javafx.graphics;
	requires javafx.controls;
	requires javafx.fxml;
	}
	
