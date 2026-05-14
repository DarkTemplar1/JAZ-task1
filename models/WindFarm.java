package src.models;

import java.time.LocalDate;
import java.util.ArrayList;

public class WindFarm {

    private String nazwa;
    private String operator;
    private String lokalizacja;
    private ArrayList<WindTurbine> turbiny;
    private ArrayList<LogEntry> wpisy;

    public WindFarm(String nazwa, String operator, String lokalizacja) {
        this.nazwa = nazwa;
        this.operator = operator;
        this.lokalizacja = lokalizacja;
        this.turbiny = new ArrayList<WindTurbine>();
        this.wpisy = new ArrayList<LogEntry>();
    }

    public WindFarm(String nazwa, String operator, String lokalizacja,
                    ArrayList<WindTurbine> turbiny, ArrayList<LogEntry> wpisy) {
        this.nazwa = nazwa;
        this.operator = operator;
        this.lokalizacja = lokalizacja;
        this.turbiny = new ArrayList<WindTurbine>(turbiny);
        this.wpisy = new ArrayList<LogEntry>(wpisy);
    }

    public String getName() {
        return nazwa;
    }

    public String getOperator() {
        return operator;
    }

    public String getLocation() {
        return lokalizacja;
    }

    public ArrayList<WindTurbine> getTurbines() {
        return new ArrayList<WindTurbine>(turbiny);
    }

    public ArrayList<LogEntry> getEntries() {
        return new ArrayList<LogEntry>(wpisy);
    }

    public void addTurbine(WindTurbine t) {
        if (t == null) return;
        turbiny.add(t);
    }

    public void addEntry(LogEntry e) {
        if (e == null) return;
        wpisy.add(e);
    }

    public int logCount() {
        return wpisy.size();
    }

    public int turbineCount() {
        return turbiny.size();
    }

    public WindTurbine getTurbineById(String id) {
        if (id == null) return null;
        for (int i = 0; i < turbiny.size(); i++) {
            WindTurbine t = turbiny.get(i);
            if (t.getTurbineId().equals(id)) return t;
        }
        return null;
    }

    public WindFarm filterByTurbine(String idTurbiny) {
        ArrayList<LogEntry> wynik = new ArrayList<LogEntry>();
        if (idTurbiny != null) {
            for (int i = 0; i < wpisy.size(); i++) {
                LogEntry e = wpisy.get(i);
                if (e.getTurbineId().equalsIgnoreCase(idTurbiny)) {
                    wynik.add(e);
                }
            }
        }
        return new WindFarm(nazwa, operator, lokalizacja, turbiny, wynik);
    }

    public WindFarm filterByEventType(String typ) {
        ArrayList<LogEntry> wynik = new ArrayList<LogEntry>();
        if (typ != null) {
            for (int i = 0; i < wpisy.size(); i++) {
                LogEntry e = wpisy.get(i);
                if (e.getEventType().equalsIgnoreCase(typ)) {
                    wynik.add(e);
                }
            }
        }
        return new WindFarm(nazwa, operator, lokalizacja, turbiny, wynik);
    }

    public WindFarm filterByDateRange(LocalDate od, LocalDate doData) {
        ArrayList<LogEntry> wynik = new ArrayList<LogEntry>();
        if (od != null && doData != null) {
            for (int i = 0; i < wpisy.size(); i++) {
                LogEntry e = wpisy.get(i);
                LocalDate d = e.getDate();
                if (!d.isBefore(od) && !d.isAfter(doData)) {
                    wynik.add(e);
                }
            }
        }
        return new WindFarm(nazwa, operator, lokalizacja, turbiny, wynik);
    }

    public WindFarm filterByOperator(String op) {
        ArrayList<LogEntry> wynik = new ArrayList<LogEntry>();
        if (op != null) {
            for (int i = 0; i < wpisy.size(); i++) {
                LogEntry e = wpisy.get(i);
                if (e.getOperator().equalsIgnoreCase(op)) {
                    wynik.add(e);
                }
            }
        }
        return new WindFarm(nazwa, operator, lokalizacja, turbiny, wynik);
    }

    public String[] getUniqueTurbineIds() {
        ArrayList<String> lista = new ArrayList<String>();
        for (int i = 0; i < wpisy.size(); i++) {
            String id = wpisy.get(i).getTurbineId();
            boolean jest = false;
            for (int j = 0; j < lista.size(); j++) {
                if (lista.get(j).equals(id)) {
                    jest = true;
                    break;
                }
            }
            if (!jest) lista.add(id);
        }
        String[] tab = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) tab[i] = lista.get(i);
        return tab;
    }

    public String[] getUniqueOperators() {
        ArrayList<String> lista = new ArrayList<String>();
        for (int i = 0; i < wpisy.size(); i++) {
            String x = wpisy.get(i).getOperator();
            boolean jest = false;
            for (int j = 0; j < lista.size(); j++) {
                if (lista.get(j).equals(x)) {
                    jest = true;
                    break;
                }
            }
            if (!jest) lista.add(x);
        }
        String[] tab = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) tab[i] = lista.get(i);
        return tab;
    }

    public String[] getUniqueEventTypes() {
        ArrayList<String> lista = new ArrayList<String>();
        for (int i = 0; i < wpisy.size(); i++) {
            String x = wpisy.get(i).getEventType();
            boolean jest = false;
            for (int j = 0; j < lista.size(); j++) {
                if (lista.get(j).equals(x)) {
                    jest = true;
                    break;
                }
            }
            if (!jest) lista.add(x);
        }
        String[] tab = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) tab[i] = lista.get(i);
        return tab;
    }
}
