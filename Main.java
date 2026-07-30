package com;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {
    private VehicleManager manager = new VehicleManager();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Vehicle Registration System - CSS Premium");

        // 1. 标题
        Label lblHeader = new Label("Vehicle Registration Management");
        lblHeader.getStyleClass().add("header-title");

        // 2. 输入表单网格布局
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setAlignment(Pos.CENTER);
        grid.getStyleClass().add("form-card"); // 应用白色卡片样式

        TextField tfId = new TextField();
        TextField tfModel = new TextField();
        TextField tfBrand = new TextField();
        TextField tfCapacity = new TextField();
        TextField tfExtra = new TextField(); 
        
        ComboBox<String> cbType = new ComboBox<>();
        cbType.getItems().addAll("Car", "Motorcycle", "Van");
        cbType.setValue("Car");
        cbType.setMaxWidth(Double.MAX_VALUE);

        Label lblExtra = new Label("Num of Doors:");

        // 绑定表单标签的 CSS 样式
        Label l1 = new Label("Vehicle ID:"); l1.getStyleClass().add("form-label");
        Label l2 = new Label("Brand:"); l2.getStyleClass().add("form-label");
        Label l3 = new Label("Model:"); l3.getStyleClass().add("form-label");
        Label l4 = new Label("Type:"); l4.getStyleClass().add("form-label");
        Label l5 = new Label("Engine Capacity:"); l5.getStyleClass().add("form-label");
        lblExtra.getStyleClass().add("form-label");

        // 下拉框联动逻辑（使用完美兼容各版本的传统 Switch-Case）
        cbType.setOnAction(e -> {
            String selected = cbType.getValue();
            switch (selected) {
                case "Car":
                    lblExtra.setText("Num of Doors:");
                    break;
                case "Motorcycle":
                    lblExtra.setText("Has Carrier (true/false):");
                    break;
                case "Van":
                    lblExtra.setText("Load Capacity (kg):");
                    break;
            }
        });

        grid.add(l1, 0, 0); grid.add(tfId, 1, 0);
        grid.add(l2, 2, 0); grid.add(tfBrand, 3, 0);
        grid.add(l3, 0, 1); grid.add(tfModel, 1, 1);
        grid.add(l4, 2, 1); grid.add(cbType, 3, 1);
        grid.add(l5, 0, 2); grid.add(tfCapacity, 1, 2);
        grid.add(lblExtra, 2, 2); grid.add(tfExtra, 3, 2);

        // 3. 按钮区域
        Button btnAdd = new Button("Add Vehicle");
        Button btnSearch = new Button("Search Car");
        Button btnDisplay = new Button("Display All");

        // 为按钮绑定通用的基础样式类，和各自特有的颜色样式类
        btnAdd.getStyleClass().addAll("btn-base", "btn-add");
        btnSearch.getStyleClass().addAll("btn-base", "btn-search");
        btnDisplay.getStyleClass().addAll("btn-base", "btn-display");

        HBox btnBox = new HBox(20, btnAdd, btnSearch, btnDisplay);
        btnBox.setAlignment(Pos.CENTER);
        btnBox.setPadding(new Insets(10, 0, 10, 0));

        // 4. 输出日志区域
        Label lblOutput = new Label("Console Output:");
        lblOutput.getStyleClass().add("output-label");

        TextArea txtOutput = new TextArea();
        txtOutput.setEditable(false);
        txtOutput.setPrefHeight(180);
        txtOutput.getStyleClass().add("output-area"); // 应用黑客暗色控制台样式

        // 5. 按钮核心逻辑业务代码
        btnAdd.setOnAction(e -> {
            try {
                if (tfId.getText().isBlank() || tfModel.getText().isBlank() || 
                    tfBrand.getText().isBlank() || tfCapacity.getText().isBlank() || tfExtra.getText().isBlank()) {
                    txtOutput.setText(">> [ERROR] All input attributes must be fully filled out.");
                    return;
                }

                String id = tfId.getText().trim();
                String model = tfModel.getText().trim();
                String brand = tfBrand.getText().trim();
                double capacity = Double.parseDouble(tfCapacity.getText().trim());
                String type = cbType.getValue();
                Vehicle newVehicle = null;

                if (type.equals("Car")) {
                    int doors = Integer.parseInt(tfExtra.getText().trim());
                    newVehicle = new Car(id, model, brand, capacity, doors);
                } else if (type.equals("Motorcycle")) {
                    boolean carrier = Boolean.parseBoolean(tfExtra.getText().trim().toLowerCase());
                    newVehicle = new Motorcycle(id, model, brand, capacity, carrier);
                } else if (type.equals("Van")) {
                    double load = Double.parseDouble(tfExtra.getText().trim());
                    newVehicle = new Van(id, model, brand, capacity, load);
                }

                if (manager.addVehicle(newVehicle)) {
                    txtOutput.setText(">> [SUCCESS] Vehicle successfully registered!\n" + newVehicle.displayInfo());
                    tfId.clear(); tfModel.clear(); tfBrand.clear(); tfCapacity.clear(); tfExtra.clear();
                } else {
                    txtOutput.setText(">> [REJECTED] Duplicate vehicle model identifier detected. Access denied!");
                }
            } catch (NumberFormatException ex) {
                txtOutput.setText(">> [TYPE ERROR] Verification failed: Formats for numeric attributes are invalid.");
            }
        });

        btnSearch.setOnAction(e -> {
            String searchTarget = tfModel.getText().trim();
            if (searchTarget.isEmpty()) {
                txtOutput.setText(">> [HINT] Please insert a target vehicle model inside the 'Model' field to initiate targeted tracking.");
                return;
            }
            String result = manager.searchCar(searchTarget);
            txtOutput.setText(result.isEmpty() ? ">> [NOT FOUND] Strict database sweep found no matched Cars for identity '" + searchTarget + "'." : ">> [MATCHES RETRIEVED]:\n" + result);
        });

        btnDisplay.setOnAction(e -> txtOutput.setText(">> [FETCHING ALL RECORDS]:\n" + manager.displayAllVehicles()));

        // 6. 总体大布局包装
        VBox mainLayout = new VBox(15, lblHeader, grid, btnBox, lblOutput, txtOutput);
        mainLayout.getStyleClass().add("root-layout");
        
        Scene scene = new Scene(mainLayout, 680, 560);
        
        // 【核心操作】：加载外界的 style.css 样式文件
        try {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        } catch (Exception ex) {
            System.out.println("CSS file load failed, please ensure style.css is placed in the correct directory.");
        }

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}