package application;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;

public class AddTasks {

	private Stage dialogStage;
	private TextField nameField;
	private TextField timeField;
	private TextField valueField;
	private Task newTask;
	private boolean taskAdded = false;

	public AddTasks() {
		createDialog();
	}

	private void createDialog() {
		dialogStage = new Stage();
		dialogStage.setTitle("Add New Task");
		dialogStage.initModality(Modality.APPLICATION_MODAL);
		dialogStage.setResizable(false);

		VBox mainLayout = new VBox(15);
		mainLayout.setPadding(new Insets(20));
		mainLayout.setStyle("-fx-background-color: #f5f5f5;");

		Label nameLabel = new Label("Task Name:");
		nameField = new TextField();

		Label timeLabel = new Label("Time (hours):");
		timeField = new TextField();

		Label valueLabel = new Label("Value:");
		valueField = new TextField();

		HBox buttonsBox = new HBox(10);
		buttonsBox.setAlignment(Pos.CENTER);

		Button addButton = new Button("Add Task");
		addButton.setOnAction(e -> addTask());

		Button cancelButton = new Button("Cancel");
		cancelButton.setOnAction(e -> dialogStage.close());

		buttonsBox.getChildren().addAll(addButton, cancelButton);

		mainLayout.getChildren().addAll(nameLabel, nameField, timeLabel, timeField, valueLabel, valueField, buttonsBox);

		Scene scene = new Scene(mainLayout, 350, 280);
		dialogStage.setScene(scene);
	}

	private void addTask() {
		try {
			String name = nameField.getText().trim();
			double time = Double.parseDouble(timeField.getText().trim());
			int value = Integer.parseInt(valueField.getText().trim());

			if (name.isEmpty() || valueField.getText().isEmpty() || timeField.getText().isEmpty()) {
				showAlert("Please enter task name , time and value");
				return;
			}

			newTask = new Task(name, time, value);
			taskAdded = true;

			showAlert("Task added successfully");
			dialogStage.close();

		} catch (NumberFormatException ex) {
			showAlert("Please enter valid numbers");
		} catch (Exception ex) {
			showAlert(ex.getMessage());
		}
	}


	private void showAlert(String message) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.setTitle("Info");
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.initOwner(dialogStage);
		alert.showAndWait();
	}

	public void showAndWait() {
		dialogStage.showAndWait();
	}

	public Task getNewTask() {
		return newTask;
	}

	public boolean isTaskAdded() {
		return taskAdded;
	}
}


