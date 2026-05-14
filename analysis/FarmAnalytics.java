package src.analysis;

import src.models.LogEntry;
import src.models.WindFarm;
import src.models.WindTurbine;

import java.util.ArrayList;

public class FarmAnalytics {

    public static double totalPower(WindFarm farma) {
        ArrayList<LogEntry> wpisy = farma.getEntries();
        double suma = 0.0;
        for (int i = 0; i < wpisy.size(); i++) {
            double p = wpisy.get(i).computePowerOutput();
            if (p >= 0) suma = suma + p;
        }
        return suma;
    }

    public static double sumPowerPerTurbine(WindFarm farma, String idTurbiny) {
        ArrayList<LogEntry> wpisy = farma.getEntries();
        double suma = 0.0;
        for (int i = 0; i < wpisy.size(); i++) {
            LogEntry e = wpisy.get(i);
            if (e.getTurbineId().equals(idTurbiny)) {
                double p = e.computePowerOutput();
                if (p >= 0) suma = suma + p;
            }
        }
        return suma;
    }

    public static String[][] averagePowerPerTurbine(WindFarm farma) {
        ArrayList<WindTurbine> turbiny = farma.getTurbines();
        ArrayList<LogEntry> wpisy = farma.getEntries();
        String[][] wynik = new String[turbiny.size()][2];
        for (int i = 0; i < turbiny.size(); i++) {
            String id = turbiny.get(i).getTurbineId();
            double suma = 0.0;
            int ile = 0;
            for (int j = 0; j < wpisy.size(); j++) {
                LogEntry e = wpisy.get(j);
                if (e.getTurbineId().equals(id)) {
                    double p = e.computePowerOutput();
                    if (p >= 0) {
                        suma = suma + p;
                        ile++;
                    }
                }
            }
            double srednia;
            if (ile == 0) {
                srednia = -1.0;
            } else {
                srednia = suma / ile;
            }
            wynik[i][0] = id;
            wynik[i][1] = "" + srednia;
        }
        return wynik;
    }

    public static String[][] countByEventType(WindFarm farma) {
        String[] typy = farma.getUniqueEventTypes();
        String[][] wynik = new String[typy.length][2];
        for (int i = 0; i < typy.length; i++) {
            int ile = policzTyp(farma, typy[i]);
            wynik[i][0] = typy[i];
            wynik[i][1] = "" + ile;
        }
        sortMalejacoPoLiczbie(wynik);
        return wynik;
    }

    private static int policzTyp(WindFarm farma, String typ) {
        ArrayList<LogEntry> wpisy = farma.getEntries();
        int ile = 0;
        for (int i = 0; i < wpisy.size(); i++) {
            if (wpisy.get(i).getEventType().equals(typ)) ile++;
        }
        return ile;
    }

    public static String[][] alarmsByTurbine(WindFarm farma) {
        ArrayList<WindTurbine> turbiny = farma.getTurbines();
        ArrayList<LogEntry> wpisy = farma.getEntries();
        String[][] wynik = new String[turbiny.size()][2];
        for (int i = 0; i < turbiny.size(); i++) {
            String id = turbiny.get(i).getTurbineId();
            int ile = 0;
            for (int j = 0; j < wpisy.size(); j++) {
                LogEntry e = wpisy.get(j);
                if (e.getTurbineId().equals(id) && e.isAlarm()) ile++;
            }
            wynik[i][0] = id;
            wynik[i][1] = "" + ile;
        }
        sortMalejacoPoLiczbie(wynik);
        return wynik;
    }

    public static String[][] monthlyPower(WindFarm farma) {
        ArrayList<String> miesiace = new ArrayList<String>();
        ArrayList<Double> sumy = new ArrayList<Double>();
        ArrayList<LogEntry> wpisy = farma.getEntries();
        for (int i = 0; i < wpisy.size(); i++) {
            LogEntry e = wpisy.get(i);
            double p = e.computePowerOutput();
            if (p < 0) continue;
            String klucz = zrobKluczMiesiaca(e.getDate().getYear(), e.getDate().getMonthValue());
            int idx = -1;
            for (int j = 0; j < miesiace.size(); j++) {
                if (miesiace.get(j).equals(klucz)) {
                    idx = j;
                    break;
                }
            }
            if (idx == -1) {
                miesiace.add(klucz);
                sumy.add(p);
            } else {
                sumy.set(idx, sumy.get(idx) + p);
            }
        }
        String[][] wynik = new String[miesiace.size()][2];
        for (int i = 0; i < miesiace.size(); i++) {
            wynik[i][0] = miesiace.get(i);
            wynik[i][1] = "" + sumy.get(i);
        }
        sortRosnacoPoNapisie(wynik);
        return wynik;
    }

    public static int[] alarmsPerHour(WindFarm farma) {
        int[] wynik = new int[24];
        ArrayList<LogEntry> wpisy = farma.getEntries();
        for (int i = 0; i < wpisy.size(); i++) {
            LogEntry e = wpisy.get(i);
            if (!e.isAlarm()) continue;
            int h = Integer.parseInt(e.getTime().substring(0, 2));
            if (h >= 0 && h < 24) wynik[h]++;
        }
        return wynik;
    }

    public static String operatorWithMaxEntries(WindFarm farma) {
        String[] ops = farma.getUniqueOperators();
        if (ops.length == 0) return null;
        ArrayList<LogEntry> wpisy = farma.getEntries();
        String najlepszy = null;
        int najlepszaIle = -1;
        for (int i = 0; i < ops.length; i++) {
            int ile = 0;
            for (int j = 0; j < wpisy.size(); j++) {
                if (wpisy.get(j).getOperator().equals(ops[i])) ile++;
            }
            if (ile > najlepszaIle) {
                najlepszaIle = ile;
                najlepszy = ops[i];
            }
        }
        return najlepszy;
    }

    public static String turbineWithMaxPower(WindFarm farma) {
        ArrayList<WindTurbine> turbiny = farma.getTurbines();
        String najlepszy = null;
        double max = -1.0;
        for (int i = 0; i < turbiny.size(); i++) {
            String id = turbiny.get(i).getTurbineId();
            double s = sumPowerPerTurbine(farma, id);
            if (s > max) {
                max = s;
                najlepszy = id;
            }
        }
        return najlepszy;
    }

    public static String monthWithMaxPower(WindFarm farma) {
        String[][] m = monthlyPower(farma);
        if (m.length == 0) return null;
        String najlepszy = m[0][0];
        double max = Double.parseDouble(m[0][1]);
        for (int i = 1; i < m.length; i++) {
            double v = Double.parseDouble(m[i][1]);
            if (v > max) {
                max = v;
                najlepszy = m[i][0];
            }
        }
        return najlepszy;
    }

    public static int countEntriesForTurbine(WindFarm farma, String idTurbiny) {
        ArrayList<LogEntry> wpisy = farma.getEntries();
        int ile = 0;
        for (int i = 0; i < wpisy.size(); i++) {
            if (wpisy.get(i).getTurbineId().equals(idTurbiny)) ile++;
        }
        return ile;
    }

    public static int countEventForTurbine(WindFarm farma, String idTurbiny, String typ) {
        ArrayList<LogEntry> wpisy = farma.getEntries();
        int ile = 0;
        for (int i = 0; i < wpisy.size(); i++) {
            LogEntry e = wpisy.get(i);
            if (e.getTurbineId().equals(idTurbiny) && e.getEventType().equals(typ)) ile++;
        }
        return ile;
    }

    public static String[][] monthlyPowerForTurbine(WindFarm farma, String idTurbiny) {
        ArrayList<String> miesiace = new ArrayList<String>();
        ArrayList<Double> sumy = new ArrayList<Double>();
        ArrayList<LogEntry> wpisy = farma.getEntries();
        for (int i = 0; i < wpisy.size(); i++) {
            LogEntry e = wpisy.get(i);
            if (!e.getTurbineId().equals(idTurbiny)) continue;
            double p = e.computePowerOutput();
            if (p < 0) continue;
            String klucz = zrobKluczMiesiaca(e.getDate().getYear(), e.getDate().getMonthValue());
            int idx = -1;
            for (int j = 0; j < miesiace.size(); j++) {
                if (miesiace.get(j).equals(klucz)) {
                    idx = j;
                    break;
                }
            }
            if (idx == -1) {
                miesiace.add(klucz);
                sumy.add(p);
            } else {
                sumy.set(idx, sumy.get(idx) + p);
            }
        }
        String[][] wynik = new String[miesiace.size()][2];
        for (int i = 0; i < miesiace.size(); i++) {
            wynik[i][0] = miesiace.get(i);
            wynik[i][1] = "" + sumy.get(i);
        }
        sortRosnacoPoNapisie(wynik);
        return wynik;
    }

    private static String zrobKluczMiesiaca(int rok, int mc) {
        String r = "" + rok;
        while (r.length() < 4) r = "0" + r;
        String m = "" + mc;
        if (m.length() < 2) m = "0" + m;
        return r + "-" + m;
    }

    private static void sortMalejacoPoLiczbie(String[][] tab) {
        for (int i = 0; i < tab.length - 1; i++) {
            for (int j = 0; j < tab.length - 1 - i; j++) {
                int a = Integer.parseInt(tab[j][1]);
                int b = Integer.parseInt(tab[j + 1][1]);
                if (a < b) {
                    String[] pom = tab[j];
                    tab[j] = tab[j + 1];
                    tab[j + 1] = pom;
                }
            }
        }
    }

    private static void sortRosnacoPoNapisie(String[][] tab) {
        for (int i = 0; i < tab.length - 1; i++) {
            for (int j = 0; j < tab.length - 1 - i; j++) {
                if (tab[j][0].compareTo(tab[j + 1][0]) > 0) {
                    String[] pom = tab[j];
                    tab[j] = tab[j + 1];
                    tab[j + 1] = pom;
                }
            }
        }
    }
}
