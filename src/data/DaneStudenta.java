package src.data;

import src.models.LogEntry;
import src.models.SensorReading;
import src.models.WindFarm;
import src.models.WindTurbine;

import java.time.LocalDate;

// klasa z danymi testowymi
public class DaneStudenta {

    // statyczna metoda zwracajaca gotowa farme
    public static WindFarm utworzFarme() {
        WindFarm f = new WindFarm("Farma Baltyk Polnoc", "Polenergia Wiatr", "Pomorskie, Polska");

        // turbiny - rozne zestawy sensorow
        String[] sens1 = {"WIND_SPEED", "POWER", "TEMPERATURE", "ROTOR_RPM", "VIBRATION"};
        String[] sens2 = {"WIND_SPEED", "POWER", "TEMPERATURE", "NACELLE_DIRECTION"};
        String[] sens3 = {"WIND_SPEED", "POWER", "ROTOR_RPM", "VIBRATION", "HUMIDITY", "TEMPERATURE"};
        String[] sens4 = {"WIND_SPEED", "POWER", "TEMPERATURE"};

        WindTurbine t1 = new WindTurbine("T001", "Siemens SWT-4.0-130", 4000, 90, sens1);
        WindTurbine t2 = new WindTurbine("T002", "Vestas V126-3.45", 3450, 87, sens2);
        WindTurbine t3 = new WindTurbine("T003", "GE 5.5-158", 5500, 120, sens3);
        WindTurbine t4 = new WindTurbine("T004", "Nordex N117-2.4", 2400, 91, sens4);

        f.addTurbine(t1);
        f.addTurbine(t2);
        f.addTurbine(t3);
        f.addTurbine(t4);

        // operatorzy
        String anna = "Anna Kowalska";
        String piotr = "Piotr Nowak";
        String marta = "Marta Wisniewska";
        String jan = "Jan Kowalski";

        // ===== STYCZEN =====
        dodaj(f, t1, 2024, 1, 5, "06:00", "OPERATIONAL", anna, new double[]{8.5, 3500, 12.3, 14.2, 0.18});
        dodaj(f, t1, 2024, 1, 5, "12:00", "OPERATIONAL", anna, new double[]{9.2, 3800, 13.1, 15.0, 0.20});
        dodaj(f, t2, 2024, 1, 6, "08:30", "OPERATIONAL", piotr, new double[]{7.4, 2900, 11.5, 180.0});
        dodaj(f, t3, 2024, 1, 7, "09:15", "STARTUP", marta, new double[]{5.0, 1200, 8.0, 10.5, 65.0, 9.5});
        dodaj(f, t1, 2024, 1, 8, "14:45", "ALARM", anna, new double[]{18.5, 0, 14.0, 0.0, 0.85});
        dodaj(f, t2, 2024, 1, 10, "10:00", "MAINTENANCE", jan, new double[]{0.0, 0, 12.0, 0.0});
        dodaj(f, t3, 2024, 1, 12, "16:30", "OPERATIONAL", marta, new double[]{10.5, 5100, 11.2, 16.0, 70.0, 11.0});
        dodaj(f, t4, 2024, 1, 14, "07:20", "OPERATIONAL", piotr, new double[]{6.8, 1800, 10.5});
        dodaj(f, t1, 2024, 1, 18, "23:10", "ALARM", anna, new double[]{22.0, 0, 13.0, 0.0, 0.95});
        dodaj(f, t2, 2024, 1, 22, "11:00", "OPERATIONAL", jan, new double[]{8.0, 3100, 12.0, 175.0});
        dodaj(f, t3, 2024, 1, 25, "15:00", "SHUTDOWN", marta, new double[]{3.0, 0, 9.0, 0.0, 80.0, 9.0});
        dodaj(f, t4, 2024, 1, 28, "08:00", "OPERATIONAL", anna, new double[]{7.5, 2000, 11.0});

        // ===== LUTY =====
        dodaj(f, t1, 2024, 2, 2, "05:30", "STARTUP", anna, new double[]{6.0, 1500, 10.0, 12.0, 0.15});
        dodaj(f, t2, 2024, 2, 3, "13:00", "OPERATIONAL", piotr, new double[]{9.5, 3300, 12.5, 190.0});
        dodaj(f, t3, 2024, 2, 5, "17:45", "ALARM", marta, new double[]{20.0, 0, 11.5, 0.0, 75.0, 11.5});
        dodaj(f, t1, 2024, 2, 8, "09:00", "OPERATIONAL", jan, new double[]{8.8, 3700, 11.8, 14.5, 0.19});
        dodaj(f, t4, 2024, 2, 10, "14:20", "MAINTENANCE", piotr, new double[]{0.0, 0, 12.0});
        dodaj(f, t2, 2024, 2, 12, "21:00", "ALARM", anna, new double[]{19.5, 0, 13.5, 0.0});
        dodaj(f, t3, 2024, 2, 15, "10:30", "OPERATIONAL", marta, new double[]{11.0, 5300, 12.0, 16.5, 68.0, 12.0});
        dodaj(f, t1, 2024, 2, 18, "12:15", "OPERATIONAL", anna, new double[]{8.2, 3400, 13.0, 14.0, 0.17});
        dodaj(f, t4, 2024, 2, 20, "06:45", "STARTUP", jan, new double[]{5.5, 1100, 9.5});
        dodaj(f, t2, 2024, 2, 22, "18:30", "ALARM", piotr, new double[]{21.0, 0, 14.0, 0.0});
        dodaj(f, t3, 2024, 2, 25, "16:00", "OPERATIONAL", marta, new double[]{9.8, 4900, 11.8, 15.5, 72.0, 11.0});
        dodaj(f, t1, 2024, 2, 28, "20:00", "SHUTDOWN", jan, new double[]{2.5, 0, 10.0, 0.0, 0.10});

        // ===== MARZEC =====
        dodaj(f, t2, 2024, 3, 1, "07:00", "OPERATIONAL", anna, new double[]{8.6, 3200, 13.0, 185.0});
        dodaj(f, t1, 2024, 3, 4, "11:30", "ALARM", piotr, new double[]{23.0, 0, 14.5, 0.0, 0.92});
        dodaj(f, t4, 2024, 3, 6, "09:45", "OPERATIONAL", marta, new double[]{7.2, 1900, 12.0});
        dodaj(f, t3, 2024, 3, 9, "14:15", "MAINTENANCE", jan, new double[]{0.0, 0, 13.0, 0.0, 70.0, 13.0});
        dodaj(f, t1, 2024, 3, 12, "08:20", "OPERATIONAL", anna, new double[]{9.0, 3600, 13.5, 14.8, 0.18});
        dodaj(f, t2, 2024, 3, 15, "16:50", "OPERATIONAL", piotr, new double[]{8.9, 3250, 13.5, 188.0});
        dodaj(f, t3, 2024, 3, 18, "22:30", "ALARM", marta, new double[]{19.8, 0, 12.0, 0.0, 78.0, 12.0});
        dodaj(f, t4, 2024, 3, 20, "13:00", "OPERATIONAL", jan, new double[]{6.5, 1750, 11.5});
        dodaj(f, t1, 2024, 3, 23, "10:00", "STARTUP", anna, new double[]{5.8, 1400, 11.0, 12.5, 0.14});
        dodaj(f, t2, 2024, 3, 26, "19:15", "ALARM", piotr, new double[]{20.5, 0, 14.0, 0.0});
        dodaj(f, t3, 2024, 3, 28, "11:00", "OPERATIONAL", marta, new double[]{10.2, 5050, 13.0, 16.0, 65.0, 13.0});
        dodaj(f, t4, 2024, 3, 30, "15:45", "MAINTENANCE", jan, new double[]{0.0, 0, 14.0});

        // ===== KWIECIEN =====
        dodaj(f, t1, 2024, 4, 2, "07:30", "OPERATIONAL", anna, new double[]{8.3, 3450, 14.2, 14.3, 0.19});
        dodaj(f, t3, 2024, 4, 5, "12:30", "ALARM", marta, new double[]{21.5, 0, 13.5, 0.0, 72.0, 13.5});
        dodaj(f, t2, 2024, 4, 8, "09:00", "OPERATIONAL", piotr, new double[]{9.1, 3300, 14.0, 192.0});
        dodaj(f, t4, 2024, 4, 10, "17:00", "OPERATIONAL", jan, new double[]{7.0, 1850, 13.5});
        dodaj(f, t1, 2024, 4, 12, "20:45", "ALARM", anna, new double[]{22.5, 0, 14.8, 0.0, 0.88});
        dodaj(f, t3, 2024, 4, 15, "13:15", "OPERATIONAL", marta, new double[]{10.8, 5200, 14.0, 16.2, 68.0, 14.0});
        dodaj(f, t2, 2024, 4, 18, "08:00", "STARTUP", piotr, new double[]{5.5, 1300, 13.0, 180.0});
        dodaj(f, t4, 2024, 4, 20, "16:30", "MAINTENANCE", jan, new double[]{0.0, 0, 14.5});
        dodaj(f, t1, 2024, 4, 22, "11:00", "OPERATIONAL", anna, new double[]{8.7, 3550, 14.5, 14.6, 0.18});
        dodaj(f, t2, 2024, 4, 25, "23:45", "ALARM", piotr, new double[]{20.0, 0, 15.0, 0.0});
        dodaj(f, t3, 2024, 4, 27, "10:00", "SHUTDOWN", marta, new double[]{3.5, 0, 13.0, 0.0, 75.0, 13.0});
        dodaj(f, t4, 2024, 4, 29, "14:00", "OPERATIONAL", jan, new double[]{6.9, 1820, 14.0});

        // ===== MAJ =====
        dodaj(f, t1, 2024, 5, 2, "06:30", "STARTUP", anna, new double[]{6.2, 1550, 15.0, 12.8, 0.16});
        dodaj(f, t3, 2024, 5, 5, "15:30", "OPERATIONAL", marta, new double[]{11.2, 5400, 15.5, 16.8, 60.0, 15.5});
        dodaj(f, t2, 2024, 5, 8, "09:30", "OPERATIONAL", piotr, new double[]{8.4, 3100, 15.0, 195.0});
        dodaj(f, t4, 2024, 5, 10, "12:00", "ALARM", jan, new double[]{19.0, 0, 16.0, 0.0});
        dodaj(f, t1, 2024, 5, 13, "21:00", "ALARM", anna, new double[]{23.5, 0, 15.2, 0.0, 0.90});
        dodaj(f, t2, 2024, 5, 15, "10:45", "MAINTENANCE", piotr, new double[]{0.0, 0, 15.5, 0.0});

        return f;
    }

    // metoda pomocnicza zeby nie pisac za kazdym razem tego samego
    private static void dodaj(WindFarm f, WindTurbine t, int rok, int mc, int dzien,
                              String czas, String typ, String operator, double[] wartosci) {
        String[] sensory = t.getSensors();
        // bierzemy mniejsza z dwoch wartosci
        int n = sensory.length;
        if (wartosci.length < n) n = wartosci.length;

        SensorReading[] odczyty = new SensorReading[n];
        for (int i = 0; i < n; i++) {
            odczyty[i] = new SensorReading(sensory[i], wartosci[i]);
        }
        LogEntry e = new LogEntry(LocalDate.of(rok, mc, dzien), czas, t.getTurbineId(),
                typ, operator, odczyty);
        f.addEntry(e);
    }
}
