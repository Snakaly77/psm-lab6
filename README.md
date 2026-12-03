# Laboratorium 6: Aplikacja z nawigacją (Zegar światowy)

Aplikacja prezentująca nawigację w systemie Android w dwóch wariantach: z wykorzystaniem dwóch osobnych aktywności połączonych jawnym obiektem `Intent` oraz w obrębie jednej aktywności z biblioteką **Navigation 3**.

---

## 1. Cykl życia stosu aktywności (Zadanie 1)

* **Po przejściu na drugi ekran i obróceniu telefonu – ile aktywności zostało zniszczonych i odtworzonych?**  
  Analiza dziennika `Logcat` pokazuje, że **zniszczona (`onDestroy`) i odtworzona (`onCreate`) zostaje tylko aktywność znajdująca się aktualnie na wierzchu stosu (`TimeActivity`)**.  
  Pierwsza aktywność (`MainActivity`) w chwili uruchomienia drugiej przeszła w stan zatrzymania (`onStop`), więc system nie tworzy jej na nowo podczas obrotu – zostanie odtworzona dopiero w momencie powrotu użytkownika przyciskiem wstecz.

---

## 2. Czas i strefy czasowe IANA (Zadanie 2)

* **Uzasadnienie wyboru między podniesieniem `minSdk` a odcukrzaniem (*core library desugaring*):**  
  Wybrano **podniesienie `minSdk` do poziomu 26**, ponieważ pakiet `java.time` jest tam wbudowany natywnie, a w 2026 roku udział urządzeń z starszym systemem jest marginalny. Pozwala to uniknąć dodatkowej konfiguracji i narzutu bibliotek *desugaring* oraz wyeliminować przestarzałe klasy `Date`, `Calendar` i `SimpleDateFormat`.
* **Dlaczego różnica czasu między Warszawą a Nowym Jorkiem wynosi zwykle 6 godzin, ale przez kilka tygodni w roku – 5 albo 7?**  
  Europa i Ameryka Północna zmieniają czas na letni (DST) i zimowy w różnych terminach. W USA czas letni zaczyna się w drugą niedzielę marca (2 tygodnie wcześniej niż w Europie – różnica wynosi wtedy **5 godzin**), a kończy w pierwszą niedzielę listopada (tydzień później niż w Europie – różnica wynosi wtedy **7 godzin**). Dlatego strefy zapisuje się identyfikatorami regionu bazy **IANA** (`Europe/Warsaw`, `America/New_York`), a nie sztywnym przesunięciem `GMT+2`.

---

## 3. Odświeżanie co sekundę i zarządzanie cyklem życia (Zadanie 3)

* **Eliminacja dryfu czasowego:** Zamiast stałego `delay(1000L)`, które sumuje czas wykonania kodu i opóźnia zegar, obliczono dokładny czas pozostały do kolejnej pełnej sekundy: `1000L - (System.currentTimeMillis() % 1000L)`.
* **Zatrzymywanie w tle:** Wykorzystano korutynę `LaunchedEffect` powiązaną z widocznością ekranu (`LifecycleEventEffect` dla `ON_START` i `ON_STOP`). Po wyjściu z ekranu lub przeniesieniu aplikacji w tło pętla odświeżania zostaje anulowana, co zapobiega wyciekom pamięci i zbędnemu zużyciu baterii.

---

## 4. Porównanie: Dwie aktywności vs. Navigation 3 (Zadanie 4)

| Kryterium | Dwie aktywności (`Intent`) | Jedna aktywność (`Navigation 3`) |
| :--- | :--- | :--- |
| **Przekazywanie wyboru stref** | Pakowanie prostych typów lub list do `Intent` poprzez pary klucz–wartość (`putStringArrayListExtra`) i ręczny odczyt z obsługą wartości domyślnej. | Przekazanie typowanego obiektu klasy danych (`ClocksRoute(zones)`) bezpośrednio na stos nawigacji z kontrolą typów w czasie kompilacji. |
| **Zachowanie przycisku wstecz** | Obsługiwane przez systemowy stos aktywności (zdjęcie `TimeActivity` ze stosu i wznowienie `MainActivity`). | Obsługiwane przez listę kluczy `rememberNavBackStack` oraz wywołanie `onBack = { backStack.removeLastOrNull() }` w `NavDisplay`. |
| **Zachowanie przy obrocie ekranu** | Niszczona i odtwarzana jest tylko wierzchnia aktywność (`TimeActivity`); dane w `Intent` przetrwają automatycznie. | Niszczona jest jedyna `MainActivity`, a cały stos ekranów wraz z argumentami w `rememberNavBackStack` jest serializowany do `Bundle`. |
| **Dodanie trzeciego ekranu** | Wymaga utworzenia nowej klasy `Activity`, wpisania jej do `AndroidManifest.xml` oraz zdefiniowania nowych stałych dla `Intent`. | Wymaga jedynie dopisania nowej klasy klucza (`@Serializable data class ... : NavKey`) i jednego bloku `entry<...> { ... }` w `entryProvider`. |

* **Kiedy druga aktywność nadal jest potrzebna?**  
  Osobna aktywność jest konieczna, gdy dany ekran aplikacji ma być **niezależnym punktem wejścia z zewnątrz** – na przykład ze skrótu na pulpicie, z powiadomienia systemowego lub z systemowego menu **„Udostępnij”** w innej aplikacji (wymaga wtedy `<intent-filter>` oraz `android:exported="true"` w manifeście)[cite: 28, 33].
