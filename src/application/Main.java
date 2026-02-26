package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main extends Application {

	private List<Task> tasks = new ArrayList<>();
	private TextField totalTimeField;
	private TableView<Task> tasksTable;
	private TableView<Task> selectedTasksTable;
	private Label totalTimeLabel;
	private Label totalValueLabel;
	private TextArea dpTableTextArea;
	private TextArea recurrenceTextArea;
	private Label greedyTimeLabel;
	private Label greedyValueLabel;
	private TableView<Task> greedySelectedTable;
	private TextArea greedySortedArea;
	private TextArea comparisonTextArea;
	private File currentFile = null;
	private Button addTaskButton;
	private double totalTimeFromFile = 0; // متغير جديد لحفظ Total Time من الملف
	private long dpExecTime = 0;
	private long gredyExecTime = 0;

	@Override
	public void start(Stage primaryStage) {
		primaryStage.setTitle(" Intelligent Daily Task Scheduling System");

		BorderPane root = new BorderPane();
		VBox leftPanel = createLeftPanel();
		TabPane rightPanel = createRightPanel();

		SplitPane splitPane = new SplitPane();
		splitPane.getItems().addAll(leftPanel, rightPanel); //
		splitPane.setDividerPositions(0.35);

		root.setCenter(splitPane);

		Scene scene = new Scene(root, 1400, 800);
		scene.getStylesheets().add(getClass().getResource("stayles.css").toExternalForm());

		primaryStage.setScene(scene);
		primaryStage.show();
	}

	////////////////////////////////////////////////////////
	// LEFT PANEL
	///////////////////////////////////////////////////////

	private VBox createLeftPanel() {
		VBox vbox = new VBox(25);
		vbox.getStyleClass().add("left-panel");

		Label titleLabel = new Label(" Input Section"); // 1
		titleLabel.getStyleClass().add("section-title");

		VBox vboxTimeText = new VBox(8);

		Label timeLabel = new Label(" Total Available Time:");
		timeLabel.getStyleClass().add("field-label");

		totalTimeField = new TextField("8.0");
		totalTimeField.getStyleClass().add("time-field");

		vboxTimeText.getChildren().addAll(timeLabel, totalTimeField); // 2

		Button loadFileButton = new Button(" Load Tasks from File"); // 3
		loadFileButton.getStyleClass().add("load-button");
		loadFileButton.setOnAction(e -> loadTasksFromFile());

		Label tasksLabel = new Label(" Loaded Tasks:");
		tasksLabel.getStyleClass().add("tasks-label");

		tasksTable = createInputTasksTable(); // 4

		HBox buttonsBox = createButtons(); // 5

		Separator separator = new Separator(); // line زي فاصل

		vbox.getChildren().addAll(titleLabel, separator, vboxTimeText, loadFileButton, tasksLabel, tasksTable,
				buttonsBox);

		return vbox;
	}

	private TableView<Task> createInputTasksTable() {
		TableView<Task> table = new TableView<>();
		table.setPrefHeight(280);
		table.getStyleClass().add("input-table");

		TableColumn<Task, String> nameCol = new TableColumn<>("Task Name");
		nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
		nameCol.setPrefWidth(200);

		TableColumn<Task, Integer> timeCol = new TableColumn<>("Time");
		timeCol.setCellValueFactory(new PropertyValueFactory<>("time"));
		timeCol.setPrefWidth(70);

		TableColumn<Task, Integer> valueCol = new TableColumn<>("Value");
		valueCol.setCellValueFactory(new PropertyValueFactory<>("value"));
		valueCol.setPrefWidth(70);

		table.getColumns().addAll(nameCol, timeCol, valueCol);

		return table;
	}

	private HBox createButtons() {
		HBox hbox = new HBox(15);
		hbox.setAlignment(Pos.CENTER);
		hbox.setPadding(new Insets(10, 0, 0, 0));

		addTaskButton = new Button("Add Task");
		addTaskButton.getStyleClass().add("add-button");
		addTaskButton.setDisable(true);
		addTaskButton.setOnAction(e -> openAddTaskDialog());

		Button solveButton = new Button(" Solve ");
		solveButton.getStyleClass().add("solve-button");
		solveButton.setOnAction(e -> solveWithDPAndGreedy());

		Button clearButton = new Button(" Clear");
		clearButton.getStyleClass().add("clear-button");
		clearButton.setOnAction(e -> clearAll());

		hbox.getChildren().addAll(addTaskButton, solveButton, clearButton);

		return hbox;
	}

	////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	// RIGHT INTERFACE

	private TabPane createRightPanel() { // TAB 1 , 2 , 3 , 4 , 5
		TabPane tabPane = new TabPane();
		tabPane.getStyleClass().add("right-panel");

		Tab resultsTab = new Tab(" Results");
		resultsTab.setClosable(false);
		resultsTab.setContent(createResultsSection());

		Tab dpTableTab = new Tab(" DP Table");
		dpTableTab.setClosable(false);
		dpTableTab.setContent(createDPTableSection());

		Tab recurrenceTab = new Tab(" Recurrence Relation");
		recurrenceTab.setClosable(false);
		recurrenceTab.setContent(createRecurrenceSection());

		Tab greedyTab = new Tab(" Greedy");
		greedyTab.setClosable(false);
		greedyTab.setContent(createGreedySection());

		Tab comparisonTab = new Tab(" Comparison");
		comparisonTab.setClosable(false);
		comparisonTab.setContent(createComparisonSection());

		tabPane.getTabs().addAll(resultsTab, dpTableTab, recurrenceTab, greedyTab, comparisonTab);

		return tabPane;
	}

	// RESULTS SECTION (DP) tab 1
	///////////////////////////////////

	private VBox createResultsSection() {
		VBox vbox = new VBox(25);
		vbox.setAlignment(Pos.CENTER);
		vbox.getStyleClass().add("results-section");

		Label titleLabel = new Label(" OPTIMAL SOLUTION"); // 1
		titleLabel.getStyleClass().add("results-title");

		Separator separator = new Separator();

		Label tasksLabel = new Label(" Selected Tasks (Dynamic Programming )"); // 2
		tasksLabel.getStyleClass().add("results-tasks-label");

		selectedTasksTable = createSelectedTasksTable(); // 3

		HBox summaryBox = createSummaryBox(); // 4

		vbox.getChildren().addAll(titleLabel, separator, tasksLabel, selectedTasksTable, summaryBox);

		return vbox;
	}

	private TableView<Task> createSelectedTasksTable() { // tab1
		TableView<Task> table = new TableView<>();
		table.setPrefHeight(350);
		table.getStyleClass().add("selected-table");

		// Number Column
		TableColumn<Task, Void> numberCol = new TableColumn<>("NUM");
		numberCol.setPrefWidth(50);
		numberCol.setCellFactory(col -> new TableCell<>() {
			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				if (empty) {
					setText(null);
					setStyle("");
				} else {
					setText(String.valueOf(getIndex() + 1));
					setStyle("-fx-alignment: CENTER; -fx-font-weight: bold; "
							+ "-fx-font-size: 14px; -fx-text-fill: #1976D2;");
				}
			}
		});

		// Row styling
		table.setRowFactory(tv -> {
			TableRow<Task> row = new TableRow<>() {
				@Override
				protected void updateItem(Task item, boolean empty) {
					super.updateItem(item, empty);
					if (empty || item == null) {
						setStyle("");
					} else {
						if (getIndex() % 2 == 0) {
							setStyle("-fx-background-color: #E3F2FD; -fx-border-color: #90CAF9; "
									+ "-fx-border-width: 0 0 1 0;");
						} else {
							setStyle("-fx-background-color: white; -fx-border-color: #90CAF9; "
									+ "-fx-border-width: 0 0 1 0;");
						}
					}
				}
			};

			row.setOnMouseEntered(e -> {
				if (!row.isEmpty()) {
					row.setStyle("-fx-background-color: #BBDEFB; -fx-border-color: #1976D2; "
							+ "-fx-border-width: 2; -fx-cursor: hand;");
				}
			});

			row.setOnMouseExited(e -> {
				if (!row.isEmpty()) {
					if (row.getIndex() % 2 == 0) {
						row.setStyle("-fx-background-color: #E3F2FD; -fx-border-color: #90CAF9; "
								+ "-fx-border-width: 0 0 1 0;");
					} else {
						row.setStyle("-fx-background-color: white; -fx-border-color: #90CAF9; "
								+ "-fx-border-width: 0 0 1 0;");
					}
				}
			});

			return row;
		});

		// Name Column
		TableColumn<Task, String> nameCol = new TableColumn<>("Task Name");
		nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
		nameCol.setPrefWidth(350);
		nameCol.setStyle("-fx-alignment: CENTER-LEFT; -fx-font-size: 15px; -fx-font-weight: bold;");

		// Time Column
		TableColumn<Task, Double> timeCol = new TableColumn<>("Time (hrs)");
		timeCol.setCellValueFactory(new PropertyValueFactory<>("time"));
		timeCol.setPrefWidth(120);

		// Value Column
		TableColumn<Task, Integer> valueCol = new TableColumn<>("Productivity");
		valueCol.setCellValueFactory(new PropertyValueFactory<>("value"));
		valueCol.setPrefWidth(120);

		// Efficiency Column
		TableColumn<Task, String> efficiencyCol = new TableColumn<>("Efficiency");
		efficiencyCol.setPrefWidth(120);
		efficiencyCol.setCellValueFactory(cellData -> {
			double eff = cellData.getValue().getEfficiency();
			return new javafx.beans.property.SimpleStringProperty(String.format("%.2f", eff));
		});

		table.getColumns().addAll(numberCol, nameCol, timeCol, valueCol, efficiencyCol);

		return table;
	}

	private HBox createSummaryBox() { // ---- | ---- // tab1
		HBox hbox = new HBox(50);
		hbox.getStyleClass().add("summary-box");
		hbox.setAlignment(Pos.CENTER);

		VBox timeBox = new VBox(10);
		timeBox.setAlignment(Pos.CENTER);

		Label timeTitle = new Label(" TOTAL TIME");
		timeTitle.getStyleClass().add("summary-time-title");

		totalTimeLabel = new Label("0 hours");
		totalTimeLabel.getStyleClass().add("summary-time-value");

		timeBox.getChildren().addAll(timeTitle, totalTimeLabel);

		Separator separator = new Separator(Orientation.VERTICAL); /////////// | ////////
		separator.setPrefHeight(80);
		separator.getStyleClass().add("summary-separator");

		VBox valueBox = new VBox(10);
		valueBox.setAlignment(Pos.CENTER);

		Label valueTitle = new Label(" TOTAL PRODUCTIVITY");
		valueTitle.getStyleClass().add("summary-value-title");

		totalValueLabel = new Label("0");
		totalValueLabel.getStyleClass().add("summary-value-value");

		valueBox.getChildren().addAll(valueTitle, totalValueLabel);

		hbox.getChildren().addAll(timeBox, separator, valueBox); // summary

		return hbox;
	}

	//////////////////////////////////////////////////////////////////////////////////////////////////////
	// DP TABLE SECTION

	private VBox createDPTableSection() { // tab 2
		VBox vbox = new VBox(20);
		vbox.getStyleClass().add("dp-section");

		Label titleLabel = new Label(" Dynamic Programming Table");
		titleLabel.getStyleClass().add("dp-title");

		dpTableTextArea = new TextArea();
		dpTableTextArea.setEditable(false);
		dpTableTextArea.getStyleClass().add("dp-textarea");

		ScrollPane scrollPane = new ScrollPane(dpTableTextArea);
		scrollPane.setFitToWidth(true);
		scrollPane.setFitToHeight(true);

		vbox.getChildren().addAll(titleLabel, scrollPane);
		VBox.setVgrow(scrollPane, Priority.ALWAYS);

		return vbox;
	}

	///////////////////////////////////////////////////////////////////////////////////////////////

	// RECURRENCE SECTION

	private VBox createRecurrenceSection() { // Tab3
		VBox vbox = new VBox(20);
		vbox.getStyleClass().add("recurrence-section");

		Label titleLabel = new Label(" Dynamic Programming Recurrence Relation");
		titleLabel.getStyleClass().add("recurrence-title");

		recurrenceTextArea = new TextArea();
		recurrenceTextArea.setEditable(false);
		recurrenceTextArea.setPrefHeight(500);
		recurrenceTextArea.getStyleClass().add("recurrence-textarea");

		vbox.getChildren().addAll(titleLabel, recurrenceTextArea);

		return vbox;
	}

	////////////////////////////////////////////////////////////////////////////////////////////////////

	// GREEDY SECTION
	private VBox createGreedySection() { // Tap 4
		VBox vbox = new VBox(20);
		vbox.getStyleClass().add("greedy-section");
		vbox.setAlignment(Pos.CENTER);

		Label titleLabel = new Label(" Greedy Approach"); // 1
		titleLabel.getStyleClass().add("greedy-title");

		Label sortedLabel = new Label("Tasks Sorted by Efficiency:"); // 2
		sortedLabel.getStyleClass().add("greedy-label");

		greedySortedArea = new TextArea(); // 3
		greedySortedArea.setEditable(false);
		greedySortedArea.setPrefHeight(180);
		greedySortedArea.getStyleClass().add("greedy-sorted-area");

		Label selectedLabel = new Label("Selected Tasks:"); // 4 make table title
		selectedLabel.getStyleClass().add("greedy-label");

		greedySelectedTable = createSelectedTasksTable(); // table greedy

		HBox summaryBox = new HBox(40);
		summaryBox.getStyleClass().add("greedy-summary"); // 6 box summary --- | ---
		summaryBox.setAlignment(Pos.CENTER);

		greedyTimeLabel = new Label("Time Used: 0");
		greedyTimeLabel.getStyleClass().add("greedy-summary-label");

		Separator sep = new Separator(Orientation.VERTICAL);
		sep.setPrefHeight(30);
		sep.getStyleClass().add("greedy-summary-separator");

		greedyValueLabel = new Label("Total Value: 0");
		greedyValueLabel.getStyleClass().add("greedy-summary-label");

		summaryBox.getChildren().addAll(greedyTimeLabel, sep, greedyValueLabel);

		vbox.getChildren().addAll(titleLabel, sortedLabel, greedySortedArea, selectedLabel, greedySelectedTable,
				summaryBox);

		return vbox;
	}

	///////////////////////////////////////////////////////////////////////////////////////////

	// COMPARISON SECTION

	private VBox createComparisonSection() {
		VBox vbox = new VBox(20);
		vbox.getStyleClass().add("comparison-section");

		Label titleLabel = new Label(" DP vs Greedy Comparison"); // 1
		titleLabel.getStyleClass().add("comparison-title");

		comparisonTextArea = new TextArea();
		comparisonTextArea.setEditable(false);
		comparisonTextArea.setPrefHeight(550);
		comparisonTextArea.getStyleClass().add("comparison-textarea");

		vbox.getChildren().addAll(titleLabel, comparisonTextArea);

		return vbox;
	}

	//////////////////////////////////////////////////////////////////////////////////
	////////////////////////////// LOGIC METHOD
	//////////////////////////////////////////////////////////////////////////////////
	/////////////////////////////////////////////////////////////////////////////////

	private void loadTasksFromFile() {
		FileChooser fileChooser = new FileChooser();
		File file = fileChooser.showOpenDialog(null);

		if (file != null) {
			try {
				currentFile = file; // نحفظ مسار الملف في متغير عشان لما نضيف تاسك جديد، نعرف وين نحفظه
				tasks = readTasksFromFile(file); // بنقل الليست الي من الفايل عالاراي الي فوق الساسية
				tasksTable.getItems().clear(); // بنظف الجدول لو فيه اشي قديم
				tasksTable.getItems().addAll(tasks); // بعبي بالجدول

				totalTimeField.setText(String.valueOf(totalTimeFromFile)); // تحديث Total Time من الملف
				addTaskButton.setDisable(false); // add task action

				showAlert(Alert.AlertType.INFORMATION, " Success", tasks.size() + " tasks loaded successfully!");

			} catch (IOException ex) {
				showAlert(Alert.AlertType.ERROR, " Error", "Failed to read file: " + ex.getMessage());
			}
		}
	}

	private List<Task> readTasksFromFile(File file) throws IOException {
		List<Task> tasksList = new ArrayList<>();
		try (BufferedReader r = new BufferedReader(new FileReader(file))) {

			String firstLine = r.readLine(); // قراءة السطر الأول
			String[] firstLineParts = firstLine.trim().split(" "); // split بالمسافة

			if (firstLineParts.length != 2) {
				throw new IOException("First line must contain: [number_of_tasks] [total_time]");
			}

			int numberOfTasks = Integer.parseInt(firstLineParts[0]);
			totalTimeFromFile = Double.parseDouble(firstLineParts[1]);
			/////////////////////////// باقي الاسطر
			String line;
			int taskCount = 0;

			while ((line = r.readLine()) != null) {

				if (line.isEmpty())
					continue;

				String[] parts = line.trim().split(",");

				if (parts.length == 3) {
					String name = parts[0].trim();
					double time = Double.parseDouble(parts[1].trim());
					int value = Integer.parseInt(parts[2].trim());

					tasksList.add(new Task(name, time, value));
					taskCount++;
				}
			}

			// التحقق من عدد المهام
			if (taskCount != numberOfTasks) {
				throw new IOException(
						String.format("File corrupted: Expected %d tasks but found %d", numberOfTasks, taskCount));
			}
		}

		return tasksList;
	}

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	private void openAddTaskDialog() { // adddddddddddddd taskkkkkkkkk
		AddTasks addClass = new AddTasks();
		addClass.showAndWait();

		if (addClass.isTaskAdded() && addClass.getNewTask() != null) {
			Task newTask = addClass.getNewTask();
			tasks.add(newTask);
			tasksTable.getItems().add(newTask);

			saveTaskToCurrentFile(newTask);
		}
	}

	private void saveTaskToCurrentFile(Task task) { // بتم ةتنفيذها بعد كل عملية Add task
		if (currentFile == null) {
			showAlert(Alert.AlertType.ERROR, "Error", "No file loaded");
			return;
		}

		try {
			try (java.io.BufferedWriter writer = new java.io.BufferedWriter(
					new java.io.FileWriter(currentFile, false))) { // false = overwrite

				int totalTime = Integer.parseInt(totalTimeField.getText());
				// كتابة السطر الأول
				writer.write(String.format("%d %d\n", tasks.size(), totalTime));

				// باقي الاسطر ،كتابة المهام
				for (Task t : tasks) {
					writer.write(String.format("%s,%d,%d\n", t.getName(), t.getTime(), t.getValue()));
				}
			}

		} catch (Exception ex) {
			showAlert(Alert.AlertType.ERROR, " Error", "Failed to save to file: " + ex.getMessage());
		}
	}

	/////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	private void solveWithDPAndGreedy() {
		if (tasks.isEmpty()) {
			showAlert(Alert.AlertType.WARNING, " Warning", "Please load tasks first");
			return;
		}

		try {
			double totalTime = Double.parseDouble(totalTimeField.getText().trim());

			if (totalTime <= 0) {
				showAlert(Alert.AlertType.ERROR, "Error", "Total time must be positive");
				return;
			}

			Task[] tasksArray = tasks.toArray(new Task[0]); // ملف المهام أصله ArrayList، لكن خوارزمية DP تعمل على
															// مصفوفة، لذلك يحوّلها لمصفوفة Tasks[].

			// Solve with DP
			long startDp = System.nanoTime();
			Knapsack dpSolver = new Knapsack(tasksArray, totalTime);
			dpSolver.solve();
			long endDp = System.nanoTime();
			dpExecTime = endDp - startDp;
			displayResults(dpSolver);
			displayDPTable(dpSolver);
			displayRecurrence(dpSolver);

			// Solve with Greedy
			long startG = System.nanoTime();
			Greedy greedySolver = new Greedy(tasksArray, totalTime);
			greedySolver.solve();
			long endG = System.nanoTime();
			gredyExecTime = endG - startG;
			displayGreedyResults(greedySolver);

			// Comparison
			updateComparison(greedySolver, dpSolver);

		} catch (NumberFormatException ex) {
			showAlert(Alert.AlertType.ERROR, " Error", "Invalid total time value");
		}
	}

	private void displayResults(Knapsack solver) {
		selectedTasksTable.getItems().clear();
		selectedTasksTable.getItems().addAll(solver.getSelectedTasks());

		totalTimeLabel.setText(solver.getTotalTimeUsed() + " hours");
		totalValueLabel.setText(String.valueOf(solver.getTotalValue()));
	}

	private void displayDPTable(Knapsack solver) { // Tab 2
		int[][] dp = solver.getDPTable();
		StringBuilder sb = new StringBuilder();

		sb.append("        ");
		for (int i = 0; i < dp[0].length; i++) { // 1 2 3 4 .. dp[0].length = عدد الأعمدة = عدد المهام
			sb.append(String.format("%6d", i));
		}
		sb.append("\n        ");
		sb.append("────────────────────────────────────────────────────────────────────────────────");
		sb.append("\n");

		// Rows (الوقت: 0, 0.5, 1.0, 1.5)
		for (int w = 0; w < dp.length; w++) {
			double displayTime = w / 2.0; // تحويل الوقت إلى 0.5
			sb.append(String.format("%6.1f  ", displayTime)); // طباعة الوقت على يسار الجدول

			for (int i = 0; i < dp[0].length; i++) { // لكل وقت اطبع قيمة الدي بي لكل عدد مهام
				sb.append(String.format("%6d", dp[w][i]));
			}
			sb.append("\n");
		}

		dpTableTextArea.setText(sb.toString());
	}

	private void displayRecurrence(Knapsack solver) { // Tab 3
		recurrenceTextArea.setText(solver.getRecurrenceRelation());
	}

	private void displayGreedyResults(Greedy greedySolver) { // Tab 4

		StringBuilder sb = new StringBuilder();
		sb.append(String.format("%-30s %-8s %-8s %-10s\n", "Task Name", "Time", "Value", "Efficiency"));
		sb.append("--------------------------------------------------------------------------\n");

		for (Task t : greedySolver.getSortedTasks()) {
			sb.append(String.format("%-30s %-8.1f %-8d %-10.2f\n", t.getName(), t.getTime(), t.getValue(),
					t.getEfficiency()));
		}
		greedySortedArea.setText(sb.toString());

		greedySelectedTable.getItems().clear();
		greedySelectedTable.getItems().addAll(greedySolver.getSelectedTasks());

		greedyTimeLabel.setText("Time Used: " + greedySolver.getTotalTimeUsed());
		greedyValueLabel.setText("Total Value: " + greedySolver.getTotalValue());

	}

	private void updateComparison(Greedy greedySolver, Knapsack knapsackSlover) {

		int dpValue = knapsackSlover.getTotalValue();
		double dpTime = knapsackSlover.getTotalTimeUsed();
		int greedyValue = greedySolver.getTotalValue();
		double greedyTime = greedySolver.getTotalTimeUsed();

		StringBuilder sb = new StringBuilder();
		sb.append("                 DP vs Greedy Comparison\n");
		sb.append("--------------------------------------------------------------------------------\n\n");

		sb.append(String.format("%-15s %15s %15s %20s\n", "Method", "Total Time", "Total Value", "Execution Time"));
		sb.append("---------------------------------------------------------------------------------\n");
		sb.append(String.format("%-15s %12.2f h %15d %17.4f ms\n", "DP", dpTime, dpValue, dpExecTime / 1_000_000.0));
		sb.append(String.format("%-15s %12.2f h %15d %17.4f ms\n", "Greedy", greedyTime, greedyValue,
				gredyExecTime / 1_000_000.0));
		sb.append("---------------------------------------------------------------------------------\n\n");

		// DP Selected Tasks
		sb.append("DP Selected Tasks:\n");
		sb.append("───────────────────────────────────────────────────────────────\n");
		List<Task> dpTasks = new ArrayList<>(selectedTasksTable.getItems());

		for (int i = 0; i < dpTasks.size(); i++) {
			Task t = dpTasks.get(i);
			sb.append(String.format("  %d. %-30s (Time: %.1f, Value: %d)\n", (i + 1), t.getName(), t.getTime(),
					t.getValue()));
		}

		sb.append("\n");

		// Greedy Selected Tasks
		sb.append("Greedy Selected Tasks:\n");
		sb.append("───────────────────────────────────────────────────────────────\n");
		List<Task> greedyTasks = greedySolver.getSelectedTasks();
		if (greedyTasks.isEmpty()) {
			sb.append("  No tasks selected\n");
		} else {
			for (int i = 0; i < greedyTasks.size(); i++) {
				Task t = greedyTasks.get(i);
				sb.append(String.format("  %d. %-30s (Time: %.1f, Value: %d)\n", (i + 1), t.getName(), t.getTime(),
						t.getValue()));
			}
		}

		comparisonTextArea.setText(sb.toString());
	}

	/////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	private void clearAll() {
		tasks.clear();
		tasksTable.getItems().clear();
		selectedTasksTable.getItems().clear();
		greedySelectedTable.getItems().clear();
		totalTimeLabel.setText("0 hours");
		totalValueLabel.setText("0");
		greedyTimeLabel.setText("Time Used: 0.0");
		greedyValueLabel.setText("Total Value: 0.0");
		dpTableTextArea.clear();
		recurrenceTextArea.clear();
		greedySortedArea.clear();
		comparisonTextArea.clear();
		totalTimeField.setText("8");
		currentFile = null;
		addTaskButton.setDisable(true);
	}

	private void showAlert(Alert.AlertType type, String title, String message) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(null);
		alert.setContentText(message);
		alert.showAndWait();
	}

	public static void main(String[] args) {
		launch(args);
	}
}

//

//--module-path "C:\Users\HP\Downloads\javafx-sdk-23.0.2\lib" --add-modules javafx.controls,javafx.fxml