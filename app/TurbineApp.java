package src.app;

import src.analysis.FarmAnalytics;
import src.data.DaneStudenta;
import src.models.LogEntry;
import src.models.SensorReading;
import src.models.WindFarm;
import src.models.WindTurbine;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class TurbineApp {

    private WindFarm farma;
    private Scanner scan;

    public TurbineApp() {
        this.farma = DaneStudenta.utworzFarme();
        this.scan = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            System.out.println();
            System.out.println("=== MENU ===");
            System.out.println("1) Statystyki farmy");
            System.out.println("2) Analiza turbiny");
            System.out.println("3) Przegladaj zdarzenia");
            System.out.println("4) Dodaj wpis");
            System.out.println("5) Informacje o farmie");
            System.out.println("0) Wyjscie");
            System.out.print("Twoj wybor: ");
            String wybor = czytajLinie();

            try {
                if (wybor.equals("1")) {
                    statystykiFarmy();
                } else if (wybor.equals("2")) {
                    analizaTurbiny();
                } else if (wybor.equals("3")) {
                    przegladajZdarzenia();
                } else if (wybor.equals("4")) {
                    dodajWpis();
                } else if (wybor.equals("5")) {
                    infoFarmy();
                } else if (wybor.equals("0")) {
                    System.out.println("Do widzenia!");
                    return;
                } else {
                    System.out.println("Nie ma takiej opcji.");
                }
            } catch (Exception ex) {
                System.out.println("Cos poszlo nie tak: " + ex.getMessage());
            }
        }
    }

    private void statystykiFarmy() {
        System.out.println();
        System.out.println("--- Statystyki ---");

        double laczna = FarmAnalytics.totalPower(farma);
        System.out.println("Laczna POWER: " + formatPower(laczna));

        System.out.println();
        System.out.println("Ranking turbin:");
        ArrayList<WindTurbine> turbiny = farma.getTurbines();
        String[] idki = new String[turbiny.size()];
        double[] sumy = new double[turbiny.size()];
        for (int i = 0; i < turbiny.size(); i++) {
            idki[i] = turbiny.get(i).getTurbineId();
            sumy[i] = FarmAnalytics.sumPowerPerTurbine(farma, idki[i]);
        }
        for (int i = 0; i < sumy.length - 1; i++) {
            for (int j = 0; j < sumy.length - 1 - i; j++) {
                if (sumy[j] < sumy[j + 1]) {
                    double td = sumy[j]; sumy[j] = sumy[j + 1]; sumy[j + 1] = td;
                    String ts = idki[j]; idki[j] = idki[j + 1]; idki[j + 1] = ts;
                }
            }
        }
        for (int i = 0; i < idki.length; i++) {
            double procent;
            if (laczna > 0) {
                procent = sumy[i] / laczna * 100.0;
            } else {
                procent = 0.0;
            }
            System.out.println("  " + idki[i] + ": " + formatPower(sumy[i])
                    + " (" + formatProcent(procent) + "%)");
        }

        System.out.println();
        System.out.println("Typy zdarzen:");
        String[][] typy = FarmAnalytics.countByEventType(farma);
        for (int i = 0; i < typy.length; i++) {
            System.out.println("  " + typy[i][0] + ": " + typy[i][1]);
        }

        System.out.println();
        System.out.println("Miesiace (POWER):");
        String[][] miesiace = FarmAnalytics.monthlyPower(farma);
        for (int i = 0; i < miesiace.length; i++) {
            double v = Double.parseDouble(miesiace[i][1]);
            System.out.println("  " + miesiace[i][0] + ": " + formatPower(v));
        }

        System.out.println();
        String topOp = FarmAnalytics.operatorWithMaxEntries(farma);
        if (topOp == null) {
            System.out.println("Operator z max wpisami: brak");
        } else {
            System.out.println("Operator z max wpisami: " + topOp);
        }

        System.out.println();
        System.out.println("Alarmy w godzinach doby:");
        int[] godziny = FarmAnalytics.alarmsPerHour(farma);
        int maxAlarm = 0;
        for (int i = 0; i < 24; i++) {
            if (godziny[i] > maxAlarm) maxAlarm = godziny[i];
        }
        for (int h = 0; h < 24; h++) {
            int dlugosc = 0;
            if (maxAlarm > 0) {
                dlugosc = (int) Math.round((double) godziny[h] / maxAlarm * 20.0);
            }
            String pasek = "";
            for (int b = 0; b < dlugosc; b++) {
                pasek = pasek + "*";
            }
            while (pasek.length() < 20) {
                pasek = pasek + " ";
            }
            String hh = "" + h;
            if (hh.length() < 2) hh = "0" + hh;
            System.out.println("  " + hh + ": " + pasek + " " + godziny[h]);
        }
    }

    private void analizaTurbiny() {
        System.out.println();
        System.out.println("--- Analiza turbiny ---");
        ArrayList<WindTurbine> turbiny = farma.getTurbines();
        for (int i = 0; i < turbiny.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + turbiny.get(i).getTurbineId()
                    + " - " + turbiny.get(i).getModel());
        }
        System.out.print("Podaj id turbiny (lub Enter zeby wrocic): ");
        String id = czytajLinie();
        if (id.equals("")) return;

        WindTurbine t = farma.getTurbineById(id);
        if (t == null) {
            System.out.println("Nie ma takiej turbiny: " + id);
            return;
        }

        System.out.println();
        System.out.println("Dane: " + t);
        String[] sensory = t.getSensors();
        System.out.print("Sensory: ");
        for (int i = 0; i < sensory.length; i++) {
            if (i > 0) System.out.print(", ");
            System.out.print(sensory[i]);
        }
        System.out.println();

        int wszystkie = FarmAnalytics.countEntriesForTurbine(farma, t.getTurbineId());
        int alarmy = FarmAnalytics.countEventForTurbine(farma, t.getTurbineId(), "ALARM");
        int serwisy = FarmAnalytics.countEventForTurbine(farma, t.getTurbineId(), "MAINTENANCE");

        System.out.println();
        System.out.println("Wpisow: " + wszystkie + " (ALARM: " + alarmy + ", MAINTENANCE: " + serwisy + ")");

        System.out.println();
        System.out.println("POWER po miesiacach:");
        String[][] miesiace = FarmAnalytics.monthlyPowerForTurbine(farma, t.getTurbineId());
        if (miesiace.length == 0) {
            System.out.println("  brak danych POWER");
        } else {
            for (int i = 0; i < miesiace.length; i++) {
                double v = Double.parseDouble(miesiace[i][1]);
                System.out.println("  " + miesiace[i][0] + ": " + formatPower(v));
            }
        }

        ArrayList<LogEntry> wpisy = farma.filterByTurbine(t.getTurbineId()).getEntries();
        wypiszZPaginacja(wpisy);
    }

    private void przegladajZdarzenia() {
        System.out.println();
        System.out.println("--- Przegladaj zdarzenia ---");
        System.out.println("1) wg turbiny");
        System.out.println("2) wg typu");
        System.out.println("3) wg operatora");
        System.out.println("4) wg dat");
        System.out.println("0) powrot");
        System.out.print("Wybor: ");
        String c = czytajLinie();

        WindFarm filtr = null;
        if (c.equals("1")) {
            System.out.print("Id turbiny: ");
            String id = czytajLinie();
            filtr = farma.filterByTurbine(id);
        } else if (c.equals("2")) {
            System.out.print("Typ (OPERATIONAL/ALARM/MAINTENANCE/SHUTDOWN/STARTUP): ");
            String typ = czytajLinie();
            filtr = farma.filterByEventType(typ);
        } else if (c.equals("3")) {
            System.out.print("Operator: ");
            String op = czytajLinie();
            filtr = farma.filterByOperator(op);
        } else if (c.equals("4")) {
            LocalDate od = null;
            while (od == null) {
                od = czytajDate("Data od (DD.MM.RRRR): ");
            }
            LocalDate doD = null;
            while (doD == null) {
                doD = czytajDate("Data do (DD.MM.RRRR): ");
            }
            filtr = farma.filterByDateRange(od, doD);
        } else if (c.equals("0")) {
            return;
        } else {
            System.out.println("Nie ma takiej opcji.");
            return;
        }

        ArrayList<LogEntry> wpisy = filtr.getEntries();
        wypiszZPaginacja(wpisy);

        double sumP = 0.0;
        for (int i = 0; i < wpisy.size(); i++) {
            double p = wpisy.get(i).computePowerOutput();
            if (p >= 0) sumP = sumP + p;
        }
        System.out.println();
        System.out.println("Podsumowanie: wpisow = " + wpisy.size()
                + ", POWER = " + formatPower(sumP));
    }

    private void dodajWpis() {
        System.out.println();
        System.out.println("--- Dodaj wpis ---");

        WindTurbine t = null;
        while (t == null) {
            System.out.print("Id turbiny: ");
            String id = czytajLinie();
            t = farma.getTurbineById(id);
            if (t == null) {
                System.out.println("  Nie ma takiej turbiny, sprobuj jeszcze raz.");
            }
        }

        LocalDate data = null;
        while (data == null) {
            data = czytajDate("Data (DD.MM.RRRR): ");
        }

        String czas = null;
        while (czas == null) {
            System.out.print("Czas (HH:MM): ");
            String s = czytajLinie();
            if (s.matches("\\d{2}:\\d{2}")) {
                int hh = Integer.parseInt(s.substring(0, 2));
                int mm = Integer.parseInt(s.substring(3, 5));
                if (hh >= 0 && hh < 24 && mm >= 0 && mm < 60) {
                    czas = s;
                } else {
                    System.out.println("  Zly czas.");
                }
            } else {
                System.out.println("  Zly format.");
            }
        }

        String typ = null;
        while (typ == null) {
            System.out.print("Typ (OPERATIONAL/ALARM/MAINTENANCE/SHUTDOWN/STARTUP): ");
            String s = czytajLinie().toUpperCase(Locale.ROOT);
            if (s.equals("OPERATIONAL") || s.equals("ALARM") || s.equals("MAINTENANCE")
                    || s.equals("SHUTDOWN") || s.equals("STARTUP")) {
                typ = s;
            } else {
                System.out.println("  Zly typ.");
            }
        }

        String op = null;
        while (op == null) {
            System.out.print("Operator: ");
            String s = czytajLinie();
            if (!s.equals("")) {
                op = s;
            } else {
                System.out.println("  Operator pusty.");
            }
        }

        String[] sensory = t.getSensors();
        SensorReading[] odczyty = new SensorReading[sensory.length];
        for (int i = 0; i < sensory.length; i++) {
            Double w = null;
            while (w == null) {
                System.out.print("Wartosc dla " + sensory[i] + ": ");
                String s = czytajLinie();
                try {
                    w = Double.parseDouble(s.replace(',', '.'));
                } catch (NumberFormatException ex) {
                    System.out.println("  To nie jest liczba.");
                }
            }
            odczyty[i] = new SensorReading(sensory[i], w);
        }

        try {
            LogEntry e = new LogEntry(data, czas, t.getTurbineId(), typ, op, odczyty);
            farma.addEntry(e);
            System.out.println("Dodano: " + e);
        } catch (IllegalArgumentException ex) {
            System.out.println("Blad: " + ex.getMessage());
        }
    }

    private void infoFarmy() {
        System.out.println();
        System.out.println("--- Informacje o farmie ---");
        System.out.println("Nazwa: " + farma.getName());
        System.out.println("Operator: " + farma.getOperator());
        System.out.println("Lokalizacja: " + farma.getLocation());
        System.out.println("Liczba turbin: " + farma.turbineCount());
        System.out.println("Liczba wpisow: " + farma.logCount());

        ArrayList<LogEntry> wpisy = farma.getEntries();
        if (wpisy.size() > 0) {
            LocalDate min = wpisy.get(0).getDate();
            LocalDate max = wpisy.get(0).getDate();
            for (int i = 1; i < wpisy.size(); i++) {
                LocalDate d = wpisy.get(i).getDate();
                if (d.isBefore(min)) min = d;
                if (d.isAfter(max)) max = d;
            }
            System.out.println("Zakres dat: " + min + " - " + max);
        }

        System.out.println();
        System.out.println("Operatorzy:");
        String[] ops = farma.getUniqueOperators();
        for (int i = 0; i < ops.length; i++) {
            System.out.println("  - " + ops[i]);
        }

        System.out.println();
        System.out.println("Typy zdarzen:");
        String[][] typy = FarmAnalytics.countByEventType(farma);
        for (int i = 0; i < typy.length; i++) {
            System.out.println("  " + typy[i][0] + ": " + typy[i][1]);
        }
    }

    private void wypiszZPaginacja(ArrayList<LogEntry> wpisy) {
        if (wpisy.size() == 0) {
            System.out.println("Brak wpisow.");
            return;
        }
        int strona = 20;
        int idx = 0;
        while (idx < wpisy.size()) {
            System.out.println();
            int koniec = idx + strona;
            if (koniec > wpisy.size()) koniec = wpisy.size();
            for (int i = idx; i < koniec; i++) {
                System.out.println("  " + wpisy.get(i));
            }
            idx = koniec;
            if (idx < wpisy.size()) {
                int pozostalo = wpisy.size() - idx;
                System.out.print("Pokazac kolejne (T/N)? Pozostalo: " + pozostalo + " ");
                String odp = czytajLinie();
                if (!odp.equalsIgnoreCase("T") && !odp.equalsIgnoreCase("TAK")) {
                    break;
                }
            }
        }
    }

    private LocalDate czytajDate(String prompt) {
        System.out.print(prompt);
        String s = czytajLinie();
        if (!s.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) {
            System.out.println("  Zly format daty.");
            return null;
        }
        try {
            int d = Integer.parseInt(s.substring(0, 2));
            int m = Integer.parseInt(s.substring(3, 5));
            int r = Integer.parseInt(s.substring(6, 10));
            return LocalDate.of(r, m, d);
        } catch (Exception ex) {
            System.out.println("  Zla data.");
            return null;
        }
    }

    private String czytajLinie() {
        if (scan.hasNextLine()) {
            return scan.nextLine().trim();
        }
        return "";
    }

    private String formatPower(double v) {
        String s = String.format(Locale.US, "%,.2f", v);
        s = s.replace(',', ' ');
        return s + " kW";
    }

    private String formatProcent(double v) {
        return String.format(Locale.US, "%.1f", v);
    }
}
