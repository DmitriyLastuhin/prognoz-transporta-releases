import com.noillicedert.bus_unofficial_client.trip.TripEngine;
import com.noillicedert.bus_unofficial_client.trip.TripStop;
import com.noillicedert.bus_unofficial_client.trip.TripText;

import java.util.ArrayList;
import java.util.List;

public class TripTest {

    private static int failures = 0;
    private static final double LAT0 = 54.6269;
    private static final double LON0 = 39.6916;
    private static final double M_PER_DEG_LAT = 111195.0;

    public static void main(String[] args) {
        testApproachAndArrive();
        testNoDuplicates();
        testDedupeSameName();
        testOppositeDirectionStop();
        testIdlePause();
        testMissedArrivalOnHighSpeed();
        testNearStopBehindIsNotNext();
        testSideStopOutsideCorridorIgnored();
        testDifferentNamesAtOnePlaceDeduped();
        testApproachFitsIntoStopGap();
        if (failures > 0) {
            System.out.println("FAILURES: " + failures);
            System.exit(1);
        }
        System.out.println("ALL TESTS PASSED");
    }

    // Остановки вдоль линии на север, каждые stepMeters метров.
    private static ArrayList<TripStop> routeStops(double[] distances, String prefix) {
        ArrayList<TripStop> stops = new ArrayList<>();
        for (int i = 0; i < distances.length; i++) {
            double lat = LAT0 + distances[i] / M_PER_DEG_LAT;
            stops.add(new TripStop(prefix + i, prefix + " " + i, lat, LON0));
        }
        return stops;
    }

    private static TripStop stopAt(double meters, String key, String name) {
        return new TripStop(key, name, LAT0 + meters / M_PER_DEG_LAT, LON0);
    }

    private static TripStop stopAtOffset(double metersForward, double metersEast, String key, String name) {
        double lat = LAT0 + metersForward / M_PER_DEG_LAT;
        double lon = LON0 + metersEast / (M_PER_DEG_LAT * Math.cos(Math.toRadians(LAT0)));
        return new TripStop(key, name, lat, lon);
    }

    private static TripEngine engine(List<TripStop> stops) {
        TripEngine engine = new TripEngine(stops);
        engine.setApproachMeters(250);
        engine.setArriveMeters(60);
        engine.setAnnouncePassed(true);
        engine.setIdleMillis(120000);
        return engine;
    }

    private static List<TripEngine.Event> drive(TripEngine engine, double fromMeters, double toMeters,
                                                double speedMps, long startMs, StringBuilder log) {
        List<TripEngine.Event> all = new ArrayList<>();
        double stepMeters = speedMps * 4.0; // координаты раз в 4 секунды
        long time = startMs;
        for (double m = fromMeters; m <= toMeters; m += stepMeters) {
            double lat = LAT0 + m / M_PER_DEG_LAT;
            List<TripEngine.Event> events = engine.onFix(lat, LON0, 8.0, time, speedMps, 0.0f);
            for (TripEngine.Event event : events) {
                all.add(event);
                log.append(time / 1000).append("s ").append(typeName(event.type))
                        .append(" ").append(event.stop.name).append(" @").append(event.distanceMeters)
                        .append("m -> ").append(text(event)).append('\n');
            }
            time += 4000L;
        }
        return all;
    }

    private static String text(TripEngine.Event event) {
        switch (event.type) {
            case TripEngine.EVENT_APPROACH:
                return TripText.approach(event.stop.name, event.distanceMeters, true);
            case TripEngine.EVENT_ARRIVE:
                return TripText.arrive(event.stop.name);
            default:
                return TripText.passed(event.stop.name);
        }
    }

    private static String typeName(int type) {
        switch (type) {
            case TripEngine.EVENT_APPROACH:
                return "APPROACH";
            case TripEngine.EVENT_ARRIVE:
                return "ARRIVE";
            default:
                return "PASSED";
        }
    }

    private static void testApproachAndArrive() {
        ArrayList<TripStop> stops = routeStops(new double[]{300, 800, 1300}, "A");
        TripEngine engine = engine(stops);
        StringBuilder log = new StringBuilder();
        List<TripEngine.Event> events = drive(engine, 0, 1600, 10.0, 1000, log);
        check("approach events = 3, got " + count(events, TripEngine.EVENT_APPROACH) + "\n" + log,
                count(events, TripEngine.EVENT_APPROACH) == 3);
        check("arrive events = 3, got " + count(events, TripEngine.EVENT_ARRIVE) + "\n" + log,
                count(events, TripEngine.EVENT_ARRIVE) == 3);
        check("passed events = 3, got " + count(events, TripEngine.EVENT_PASSED) + "\n" + log,
                count(events, TripEngine.EVENT_PASSED) == 3);
        check("first approach before arrive", events.get(0).type == TripEngine.EVENT_APPROACH);
        check("approach distance near 250, got " + events.get(0).distanceMeters,
                events.get(0).distanceMeters >= 200 && events.get(0).distanceMeters <= 300);
        check("speak text: " + text(events.get(0)),
                text(events.get(0)).contains("метров остановка «A 0»"));
    }

    private static void testNoDuplicates() {
        ArrayList<TripStop> stops = routeStops(new double[]{200, 700}, "B");
        TripEngine engine = engine(stops);
        StringBuilder log = new StringBuilder();
        List<TripEngine.Event> events = drive(engine, 0, 1000, 10.0, 1000, log);
        java.util.HashSet<String> approachNames = new java.util.HashSet<>();
        for (TripEngine.Event event : events) {
            if (event.type == TripEngine.EVENT_APPROACH) {
                check("duplicate approach " + event.stop.name + "\n" + log,
                        approachNames.add(event.stop.name));
            }
        }
    }

    private static void testDedupeSameName() {
        ArrayList<TripStop> stops = new ArrayList<>();
        stops.add(stopAt(300, "d1", "Площадь Ленина"));
        stops.add(stopAtOffset(300, 25, "d2", "Площадь Ленина"));
        stops.add(stopAt(900, "d3", "Площадь Ленина")); // далеко, другое место
        TripEngine engine = engine(stops);
        check("dedupe keeps 2 stops, got " + engine.getStopCount(), engine.getStopCount() == 2);
        StringBuilder log = new StringBuilder();
        List<TripEngine.Event> events = drive(engine, 0, 1200, 10.0, 1000, log);
        int approaches = 0;
        for (TripEngine.Event event : events) {
            if (event.type == TripEngine.EVENT_APPROACH) {
                approaches++;
            }
        }
        check("two separate stops announced, got " + approaches + "\n" + log, approaches == 2);
    }

    private static void testOppositeDirectionStop() {
        // Остановка «назад» в 150 м позади старта не должна объявляться при движении вперёд.
        ArrayList<TripStop> stops = new ArrayList<>();
        stops.add(stopAt(-150, "back", "Задняя"));
        stops.add(stopAt(400, "fwd", "Передняя"));
        TripEngine engine = engine(stops);
        StringBuilder log = new StringBuilder();
        List<TripEngine.Event> events = drive(engine, 0, 900, 10.0, 1000, log);
        boolean announcedBack = false;
        for (TripEngine.Event event : events) {
            if ("Задняя".equals(event.stop.name)) {
                announcedBack = true;
            }
        }
        check("stop behind is not announced\n" + log, !announcedBack);
        check("stop ahead is announced\n" + log, !events.isEmpty());
    }

    private static void testIdlePause() {
        ArrayList<TripStop> stops = routeStops(new double[]{50}, "C");
        TripEngine engine = engine(stops);
        List<TripEngine.Event> events = engine.onFix(LAT0, LON0, 8.0, 1000L, 0.0, 0.0f);
        check("no events while standing", events.isEmpty());
        // Стоим 3 минуты: остановка в 50 м не объявляется, потому что нет движения.
        for (int i = 1; i <= 45; i++) {
            events = engine.onFix(LAT0, LON0, 8.0, 1000L + i * 4000L, 0.0, -1.0f);
            if (!events.isEmpty()) {
                failures++;
                System.out.println("FAIL: idle produced event " + typeName(events.get(0).type));
                return;
            }
        }
    }

    private static void testMissedArrivalOnHighSpeed() {
        // 20 м/с и редкие координаты: проскакиваем зону «рядом» между точками.
        ArrayList<TripStop> stops = new ArrayList<>();
        stops.add(stopAt(300, "fast1", "Быстрая"));
        TripEngine engine = engine(stops);
        StringBuilder log = new StringBuilder();
        List<TripEngine.Event> events = drive(engine, 0, 500, 20.0, 1000, log);
        int arrives = 0;
        for (TripEngine.Event event : events) {
            if (event.type == TripEngine.EVENT_ARRIVE) {
                arrives++;
            }
        }
        check("arrival announced on speed, got " + arrives + "\n" + log, arrives >= 1);
    }

    private static void testNearStopBehindIsNotNext() {
        ArrayList<TripStop> stops = new ArrayList<>();
        stops.add(stopAt(-40, "behind", "Позади"));
        stops.add(stopAt(300, "ahead", "Впереди"));
        TripEngine engine = engine(stops);
        engine.onFix(LAT0, LON0, 8.0, 1000000L, 10.0, 0.0f);
        TripEngine.Snapshot state = engine.snapshot();
        check("near stop behind must not become next",
                state.nextStop != null && "Впереди".equals(state.nextStop.name));
    }

    private static void testSideStopOutsideCorridorIgnored() {
        ArrayList<TripStop> stops = new ArrayList<>();
        stops.add(stopAtOffset(95, 261, "side", "Сбоку"));
        stops.add(stopAt(300, "ahead", "Прямая"));
        TripEngine engine = engine(stops);
        engine.onFix(LAT0, LON0, 8.0, 1000000L, 10.0, 0.0f);
        TripEngine.Snapshot state = engine.snapshot();
        check("stop on a cross street must not become next",
                state.nextStop != null && "Прямая".equals(state.nextStop.name));
    }

    private static void testDifferentNamesAtOnePlaceDeduped() {
        ArrayList<TripStop> stops = new ArrayList<>();
        stops.add(stopAt(300, "a", "Площадь"));
        stops.add(stopAtOffset(300, 20, "b", "Торговый центр"));
        stops.add(stopAt(700, "c", "Следующая"));
        TripEngine engine = engine(stops);
        check("different names of one interchange are one stop, got "
                + engine.getStopCount(), engine.getStopCount() == 2);
    }

    private static void testApproachFitsIntoStopGap() {
        ArrayList<TripStop> stops = routeStops(new double[]{300, 600}, "G");
        TripEngine engine = engine(stops);
        engine.setApproachMeters(200);
        StringBuilder log = new StringBuilder();
        List<TripEngine.Event> events = drive(engine, 0, 540, 10.0, 1000000L, log);
        int secondApproach = -1;
        int firstArriveIndex = -1;
        int secondApproachIndex = -1;
        for (int i = 0; i < events.size(); i++) {
            TripEngine.Event event = events.get(i);
            if ("G 0".equals(event.stop.name) && event.type == TripEngine.EVENT_ARRIVE) {
                firstArriveIndex = i;
            }
            if ("G 1".equals(event.stop.name) && event.type == TripEngine.EVENT_APPROACH) {
                secondApproach = event.distanceMeters;
                secondApproachIndex = i;
            }
        }
        check("first arrival before second approach\n" + log,
                firstArriveIndex >= 0 && secondApproachIndex > firstArriveIndex);
        check("approach of second stop is limited by half the 300m gap, got "
                + secondApproach + "\n" + log, secondApproach > 0 && secondApproach <= 150);
    }

    private static int count(List<TripEngine.Event> events, int type) {
        int result = 0;
        for (TripEngine.Event event : events) {
            if (event.type == type) {
                result++;
            }
        }
        return result;
    }

    private static void check(String message, boolean condition) {
        if (!condition) {
            failures++;
            System.out.println("FAIL: " + message);
        }
    }
}
