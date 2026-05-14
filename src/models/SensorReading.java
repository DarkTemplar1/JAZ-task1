package src.models;

import java.util.Locale;

public class SensorReading {

    private final String nazwa;
    private final double wartosc;

    public SensorReading(String nazwa, double wartosc) {
        if (nazwa == null || nazwa.equals("")) {
            throw new IllegalArgumentException("Nazwa sensora pusta");
        }
        this.nazwa = nazwa;
        this.wartosc = wartosc;
    }

    public String getName() {
        return nazwa;
    }

    public double getValue() {
        return wartosc;
    }

    public String toString() {
        return String.format(Locale.US, "%s: %.3f", nazwa, wartosc);
    }

    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof SensorReading)) return false;
        SensorReading inny = (SensorReading) o;
        if (!this.nazwa.equals(inny.nazwa)) return false;
        double roznica = this.wartosc - inny.wartosc;
        if (roznica < 0) roznica = -roznica;
        return roznica < 1e-9;
    }

    public int hashCode() {
        return nazwa.hashCode();
    }
}
