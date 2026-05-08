package src.models;

import java.util.Arrays;

public class WindTurbine {

    private final String id;
    private final String model;
    private final int mocKw;
    private final int wysokoscM;
    private final String[] sensory;

    public WindTurbine(String id, String model, int mocKw, int wysokoscM, String[] sensory) {
        if (id == null || id.equals("")) {
            throw new IllegalArgumentException("id pusty");
        }
        if (model == null || model.equals("")) {
            throw new IllegalArgumentException("model pusty");
        }
        if (mocKw < 500 || mocKw > 10000) {
            throw new IllegalArgumentException("moc poza zakresem 500-10000");
        }
        if (wysokoscM < 50 || wysokoscM > 200) {
            throw new IllegalArgumentException("wysokosc poza zakresem 50-200");
        }
        if (sensory == null || sensory.length == 0) {
            throw new IllegalArgumentException("brak sensorow");
        }
        this.id = id;
        this.model = model;
        this.mocKw = mocKw;
        this.wysokoscM = wysokoscM;
        this.sensory = Arrays.copyOf(sensory, sensory.length);
    }

    public String getTurbineId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public int getRatedPowerKw() {
        return mocKw;
    }

    public int getHubHeightM() {
        return wysokoscM;
    }

    public String[] getSensors() {
        return Arrays.copyOf(sensory, sensory.length);
    }

    public boolean hasSensor(String nazwa) {
        if (nazwa == null) return false;
        for (int i = 0; i < sensory.length; i++) {
            if (sensory[i].equals(nazwa)) return true;
        }
        return false;
    }

    public String toString() {
        return "[" + id + "] " + model + " | " + mocKw + " kW | " + wysokoscM + " m | " + sensory.length + " sensorow";
    }

    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof WindTurbine)) return false;
        WindTurbine inna = (WindTurbine) o;
        return this.id.equals(inna.id);
    }

    public int hashCode() {
        return id.hashCode();
    }
}
