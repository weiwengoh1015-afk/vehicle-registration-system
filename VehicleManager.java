package com;

import java.util.ArrayList;

public class VehicleManager {
    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    public boolean addVehicle(Vehicle v) {
        for (Vehicle existing : vehicles) {
            if (existing.getModel().equalsIgnoreCase(v.getModel())) {
                return false; 
            }
        }
        vehicles.add(v);
        return true;
    }

    public String searchCar(String model) {
        StringBuilder results = new StringBuilder();
        for (Vehicle v : vehicles) {
            if (v instanceof Car && v.getModel().equalsIgnoreCase(model)) {
                results.append(v.displayInfo()).append("\n");
            }
        }
        return results.toString();
    }

    public String displayAllVehicles() {
        if (vehicles.isEmpty()) return "No vehicles registered yet.";
        StringBuilder sb = new StringBuilder();
        for (Vehicle v : vehicles) {
            sb.append(v.displayInfo()).append("\n");
        }
        return sb.toString();
    }
}