package src.models;

import java.time.LocalDate;
import java.util.Arrays;

public class LogEntry {

    private LocalDate data;
    private String czas;
    private String idTurbiny;
    private String typZdarzenia;
    private String operator;
    private SensorReading[] odczyty;

    public LogEntry(LocalDate data, String czas, String idTurbiny, String typZdarzenia,
                    String operator, SensorReading[] odczyty) {
        if (data == null) {
            throw new IllegalArgumentException("data null");
        }
        if (czas == null || !sprawdzCzas(czas)) {
            throw new IllegalArgumentException("zly czas");
        }
        if (idTurbiny == null || idTurbiny.equals("")) {
            throw new IllegalArgumentException("brak id turbiny");
        }
        if (operator == null || operator.equals("")) {
            throw new IllegalArgumentException("brak operatora");
        }
        if (!poprawnyTyp(typZdarzenia)) {
            throw new IllegalArgumentException("zly typ zdarzenia: " + typZdarzenia);
        }
        if (odczyty == null) {
            throw new IllegalArgumentException("odczyty null");
        }
        this.data = data;
        this.czas = czas;
        this.idTurbiny = idTurbiny;
        this.typZdarzenia = typZdarzenia;
        this.operator = operator;
        this.odczyty = Arrays.copyOf(odczyty, odczyty.length);
    }

    private static boolean poprawnyTyp(String typ) {
        if (typ == null) return false;
        if (typ.equals("OPERATIONAL")) return true;
        if (typ.equals("ALARM")) return true;
        if (typ.equals("MAINTENANCE")) return true;
        if (typ.equals("SHUTDOWN")) return true;
        if (typ.equals("STARTUP")) return true;
        return false;
    }

    private static boolean sprawdzCzas(String s) {
        if (s.length() != 5) return false;
        if (s.charAt(2) != ':') return false;
        for (int i = 0; i < 5; i++) {
            if (i == 2) continue;
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    public LocalDate getDate() {
        return data;
    }

    public String getTime() {
        return czas;
    }

    public String getTurbineId() {
        return idTurbiny;
    }

    public String getEventType() {
        return typZdarzenia;
    }

    public String getOperator() {
        return operator;
    }

    public SensorReading[] getReadings() {
        return Arrays.copyOf(odczyty, odczyty.length);
    }

    public SensorReading getReadingByName(String nazwa) {
        if (nazwa == null) return null;
        for (int i = 0; i < odczyty.length; i++) {
            if (odczyty[i].getName().equals(nazwa)) {
                return odczyty[i];
            }
        }
        return null;
    }

    public double computePowerOutput() {
        SensorReading r = getReadingByName("POWER");
        if (r == null) return -1.0;
        return r.getValue();
    }

    public boolean isAlarm() {
        return typZdarzenia.equals("ALARM");
    }

    public int getHourOfDay() {
        String h = czas.substring(0, 2);
        return Integer.parseInt(h);
    }

    public String toString() {
        return "[" + data.toString() + " " + czas + "] " + idTurbiny + " | " + typZdarzenia
                + " | " + operator + " | " + odczyty.length + " odczytow";
    }

    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof LogEntry)) return false;
        LogEntry inny = (LogEntry) o;
        if (!this.data.equals(inny.data)) return false;
        if (!this.czas.equals(inny.czas)) return false;
        if (!this.idTurbiny.equals(inny.idTurbiny)) return false;
        if (!this.typZdarzenia.equals(inny.typZdarzenia)) return false;
        return true;
    }

    public int hashCode() {
        return data.hashCode() * 31 + czas.hashCode();
    }
}
