# PROJEKT — odpowiedzi na pytania

## 1) Niemutowalność SensorReading
Klasa `src/models/SensorReading.java` jest niemutowalna z czterech powodów:
- Pola `name` i `value` są zadeklarowane jako `private final` (linie 4–5), więc nie da się ich zmienić po przypisaniu w konstruktorze.
- Klasa udostępnia wyłącznie gettery `getName()` i `getValue()` — nie ma żadnych setterów.
- Pola są typów niemutowalnych (`String`, prymityw `double`), więc nie istnieje "wewnętrzna" referencja, którą można by zmodyfikować z zewnątrz.
- Konstruktor waliduje stan (`name == null || name.isEmpty()` rzuca `IllegalArgumentException`), więc obiekt po utworzeniu już zawsze jest spójny.

Konsekwencja: `SensorReading` można bezpiecznie współdzielić między wątkami i kolekcjami bez obawy, że ktoś go zmieni; `equals` (z tolerancją 1e-9) działa deterministycznie.

## 2) Atak na niezmiennik bez kopii obronnej `getSensors()`
Gdyby `WindTurbine.getSensors()` zwracało `this.sensors` zamiast `Arrays.copyOf(sensors, sensors.length)` (linia 53 `WindTurbine.java`), wywołujący dostawałby referencję do oryginalnej tablicy. Wystarczyłby kod:
```java
WindTurbine t = farm.getTurbineById("T001");
String[] s = t.getSensors();
s[0] = "FAKE_SENSOR";          // mutacja oryginalnej tablicy w obiekcie t
```
Po takim ataku metoda `t.hasSensor("WIND_SPEED")` zwróciłaby `false`, a `t.toString()` mogłoby się rozejść z prawdą. Złamane zostałyby też niezmienniki `LogEntry`: `getReadingByName("WIND_SPEED")` mógłby nie znaleźć odczytu, mimo że wcześniej był deklarowany przez turbinę. Dlatego getter zwraca kopię — zewnętrzna mutacja kopii nie ma wpływu na stan turbiny.

Analogicznie `LogEntry.getReadings()` zwraca `Arrays.copyOf(readings, readings.length)` — w przeciwnym razie wystarczyłoby `entry.getReadings()[0] = new SensorReading("X", 999)` aby zniszczyć zapisany odczyt.

## 3) Nowy/istniejący obiekt w `filterBy`
Wszystkie cztery metody `filterByTurbine`, `filterByEventType`, `filterByDateRange`, `filterByOperator` w `WindFarm.java` zwracają **nowy** `WindFarm`, zbudowany konstruktorem `new WindFarm(name, operator, location, turbines, filtered)`. Konstruktor robi defensywne kopie list (`new ArrayList<>(turbines)`, `new ArrayList<>(entries)`), więc oryginalna farma pozostaje nietknięta.

Konsekwencje:
- Można łańcuchować filtry: `farm.filterByTurbine("T001").filterByEventType("ALARM")` — każde wywołanie tworzy świeży obiekt, oryginał `farm` ma wszystkie 54 wpisy mimo filtrowania.
- Opcja 3 (Przeglądaj zdarzenia) działa wyłącznie na nowym obiekcie i — jak wymaga specyfikacja — nie modyfikuje głównego zbioru.
- Cena: wyższe zużycie pamięci (kopia listy turbin i wybranych wpisów). Korzyść: brak ukrytych mutacji, kod łatwiejszy do testowania.

## 4) Statyczne/instancyjne metody `FarmAnalytics`
`FarmAnalytics` jest celowo klasą tylko ze statycznymi metodami (`totalPower(WindFarm)`, `averagePowerPerTurbine(WindFarm)` itd.). Powody:
- Klasa nie ma własnego stanu — każda metoda pobiera `WindFarm` jako parametr i nic poza wynikiem nie zwraca. Statyczna metoda jest tu naturalna; tworzenie instancji `new FarmAnalytics()` byłoby pustym overheadem.
- Statyczne API odwzorowuje semantykę "funkcji": dwa wywołania z tą samą farmą dają ten sam wynik, niezależnie od kolejności. Sprzyja to testowalności i równoległości.
- Gdyby kiedyś analiza wymagała konfiguracji (np. progi alarmowe, strefa czasowa), warto byłoby przejść na instancyjną klasę z polami; obecnie nie ma to uzasadnienia.

W kodzie aplikacji widać to po stronie wywołań: `FarmAnalytics.totalPower(farm)`, bez tworzenia obiektu (`TurbineApp.java`, m.in. `menuStatystyki`).

## 5) Struktura danych dla grupowania vs `HashMap`
W tym etapie celowo nie używam `java.util.HashMap`. Grupowanie (np. `monthlyPower` w `FarmAnalytics.java`) jest zrealizowane przez dwie równoległe `ArrayList`: jedna z kluczami (`String` "RRRR-MM"), druga z wartościami (`Double`). Dodanie polega na `indexOf(key)`; jeśli -1 — dopisz, jeśli >=0 — zaktualizuj sumę.

Zalety i wady względem `HashMap`:
- **Zaleta dydaktyczna**: pokazuje mechanizm "ręcznie" — uczeń widzi, że grupowanie to po prostu znalezienie indeksu klucza i akumulacja.
- **Zaleta porządku**: po wstawieniu można łatwo posortować chronologicznie (`sortByStringAsc`) i deterministycznie iterować — `HashMap` wymagałby `LinkedHashMap` lub `TreeMap`, żeby uzyskać porządek.
- **Wada**: złożoność `indexOf` to O(n), więc cała pętla grupowania jest O(n·k), gdzie k = liczba unikalnych miesięcy. Dla 54 wpisów i 5 miesięcy nie ma to znaczenia, dla 10⁶ wpisów `HashMap` byłaby istotnie szybsza (oczekiwane O(1) na wstawienie).
- **Wada**: `String[][]` z ręcznym sortowaniem jest mniej czytelny niż `Map<String, Double>` z `Comparator`.

Ten sam wzorzec stosuję w `countByEventType`, `alarmsByTurbine`, `monthlyPowerForTurbine`. Migracja na `HashMap`/`TreeMap` w kolejnym etapie jest mechaniczna: zamienić dwie listy na jeden `Map` i sortowanie odbywa się w `TreeMap` "za darmo".

## 6) `computePowerOutput()` zwraca -1.0 vs wyjątek
`LogEntry.computePowerOutput()` zwraca -1.0, gdy w `readings` nie ma sensora "POWER". Decyzja jest świadoma:
- Brak sensora POWER **nie jest błędem**, tylko stanem dziedziny — turbina T002 może po prostu nie mierzyć mocy w tym wpisie. Wyjątek (`NoSuchElementException`) zmuszałby każde wywołanie do `try/catch`, a metoda byłaby nieprzyjazna w pętli (np. w `FarmAnalytics.totalPower` iterujemy po wszystkich wpisach i sumujemy tylko te z `p >= 0`).
- Wartość strażnik (-1.0) działa, bo POWER w turbinie wiatrowej z definicji jest nieujemny — -1.0 nie kolidują z prawdziwym pomiarem.
- Spójność z dalszym kodem: w `FarmAnalytics.totalPower`, `averagePowerPerTurbine`, `monthlyPower` jest wszędzie ten sam test `if (p >= 0)`, dzięki czemu logika jest jednolita.

Cena: wywołujący musi pamiętać o sprawdzeniu znaku. To rozsądny kompromis — przepływ sterowania (pętla sumująca) jest wówczas liniowy, bez wyjątków jako "kanału powrotu".

## 7) Cztery scenariusze graniczne
1. **Turbina bez sensora POWER (np. T002 z `WIND_SPEED, POWER, TEMPERATURE, NACELLE_DIRECTION` — w danych testowych jest, ale rozważmy hipotetyczną turbinę bez POWER)**: `LogEntry.computePowerOutput()` zwróci -1.0; `FarmAnalytics.totalPower` jej pominie; w `Opcja 1` % udziału takiej turbiny wyniesie 0,0% bez błędu.
2. **Pusty zbiór wpisów (po agresywnym filtrowaniu)**: w `Opcja 3` filtr `filterByDateRange` z zakresem 01.01.2030–02.01.2030 zwraca `WindFarm` z 0 wpisami. `paginatedList` wypisze "Brak wpisow.", podsumowanie pokaże "liczba wpisow = 0, laczna POWER = 0,00 kW". Brak `NullPointerException`, brak `IndexOutOfBoundsException`.
3. **Wpis z godziną 23:xx jako ALARM**: hour = 23, `alarmsPerHour[23]++`. W histogramie godziny 23 pojawi się odpowiednio długi pasek `*`. Jeżeli nikt nie miał alarmu, `maxHour == 0` i pasek dla wszystkich godzin to pusty łańcuch (zabezpieczone w `menuStatystyki` przez `if (maxHour > 0)` przed dzieleniem przez zero).
4. **Wprowadzenie wartości `abc` w opcji 4**: `Double.parseDouble` rzuci `NumberFormatException`; pętla `while (val == null)` przechwyci wyjątek, wypisze "Niepoprawna liczba." i ponowi pytanie — nie wracamy do menu głównego, zgodnie ze specyfikacją.

Dodatkowo: nieznana opcja menu nie kończy aplikacji (zwykła diagnostyka "Nieznana opcja."), a globalny `try/catch` w `run()` chroni przed jakimkolwiek nieoczekiwanym wyjątkiem.
