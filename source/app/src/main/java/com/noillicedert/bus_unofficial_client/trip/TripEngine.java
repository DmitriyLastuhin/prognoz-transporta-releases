package com.noillicedert.bus_unofficial_client.trip;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Логика объявления остановок по геолокации.
 *
 * Класс не зависит от Android: на вход подаются координаты, точность, скорость
 * и курс, на выходе — события «приближаемся», «остановка», «проехали».
 * Поэтому поведение можно проверить обычным запуском на компьютере.
 *
 * Как выбирается остановка:
 *  - рассматриваются остановки в радиусе окна (по умолчанию 800 м);
 *  - при известном курсе отбрасываются остановки сбоку и позади (угол больше
 *    65°); уже объявленная и пройденная остановка больше не задерживает
 *    следующую;
 *  - из оставшихся выбирается ближайшая;
 *  - остановки с одинаковым названием в пределах 150 м и остановки с разными
 *    названиями в пределах 60 м считаются одной: две платформы на разных
 *    сторонах улицы или разные названия одного перекрёстка не объявляются
 *    дважды.
 *
 * Защита от повторов:
 *  - про приближение к остановке сообщается один раз за поездку;
 *  - про саму остановку — один раз;
 *  - дистанция приближения не больше половины промежутка от предыдущей
 *    объявленной остановки: зоны двух соседних предупреждений не перекрываются;
 *  - между объявлениями выдерживается пауза (по умолчанию 3,5 с);
 *  - если пассажир не двигается дольше двух минут, объявления замирают;
 *  - после отъезда дальше 1,5 км и 10 минут молчания остановка снова считается
 *    новой — на обратном пути она объявится, как положено.
 */
public final class TripEngine {

    /** Пора предупредить: остановка впереди. */
    public static final int EVENT_APPROACH = 1;
    /** Остановка рядом. */
    public static final int EVENT_ARRIVE = 2;
    /** Остановка осталась позади. */
    public static final int EVENT_PASSED = 3;

    private static final double EARTH_RADIUS_METERS = 6371000.0d;
    /** Хуже этой точности координату не используем совсем. */
    private static final double MAX_ACCURACY_METERS = 150.0d;
    /** Ниже этой скорости считаем, что транспорт стоит. */
    private static final double MIN_SPEED_MPS = 1.0d;
    /** Курс старше минуты считаем неактуальным. */
    private static final long HEADING_TTL_MS = 60000L;
    /** Радиус склейки остановок с одинаковым названием. */
    private static final double DEDUPE_RADIUS_METERS = 150.0d;
    /** Радиус склейки по-разному названных остановок одного места. */
    private static final double SAME_PLACE_RADIUS_METERS = 60.0d;
    /** Дальше этого остановка «забывается» и может объявиться снова. */
    private static final double RESET_RADIUS_METERS = 1500.0d;
    private static final long RESET_AFTER_MS = 10 * 60 * 1000L;

    private final ArrayList<StopState> states = new ArrayList<>();

    private int approachMeters = 150;
    private int arriveMeters = 60;
    private int windowMeters = 800;
    private long minGapMs = 3500L;
    private long idleMs = 2 * 60 * 1000L;
    private double aheadDegrees = 65.0d;
    private boolean announcePassed = false;

    private boolean hasFix;
    private boolean lastFixValid;
    private double lastLat;
    private double lastLon;
    private long lastFixAt;
    private long firstFixAt;
    private long movingAt;
    private double speedMps;
    private double heading;
    private boolean headingValid;
    private long headingAt;
    private boolean idle;
    private boolean moving;
    private double accuracyMeters;

    private long lastApproachAt;
    private long lastArriveAt;

    /** Последняя объявленная и уже пройденная (или достигнутая) остановка. */
    private TripStop lastFinishedStop;
    private TripStop nextStop;
    private int nextDistanceMeters = -1;

    public TripEngine(Collection<TripStop> stops) {
        if (stops == null) {
            return;
        }
        for (TripStop stop : stops) {
            if (stop == null || stop.name.isEmpty()) {
                continue;
            }
            if (hasSameNameNearby(stop) || hasCloseStop(stop)) {
                continue;
            }
            states.add(new StopState(stop));
        }
    }

    // ------------------------------------------------------------------
    // Настройки, которые пассажир меняет на экране
    // ------------------------------------------------------------------

    public void setApproachMeters(int meters) {
        this.approachMeters = clamp(meters, 80, 600);
    }

    public int getApproachMeters() {
        return approachMeters;
    }

    public void setArriveMeters(int meters) {
        this.arriveMeters = clamp(meters, 30, 150);
    }

    public void setWindowMeters(int meters) {
        this.windowMeters = clamp(meters, 300, 2000);
    }

    public void setIdleMillis(long millis) {
        this.idleMs = Math.max(20000L, millis);
    }

    public void setMinGapMillis(long millis) {
        this.minGapMs = Math.max(1000L, millis);
    }

    public void setAheadDegrees(double degrees) {
        this.aheadDegrees = degrees < 10 ? 10 : (degrees > 179 ? 179 : degrees);
    }

    public void setAnnouncePassed(boolean announce) {
        this.announcePassed = announce;
    }

    public int getStopCount() {
        return states.size();
    }

    /** Сбросить состояние перед новой поездкой. */
    public void reset() {
        hasFix = false;
        lastFixValid = false;
        lastFixAt = 0L;
        firstFixAt = 0L;
        movingAt = 0L;
        speedMps = 0.0d;
        heading = 0.0d;
        headingValid = false;
        headingAt = 0L;
        idle = false;
        moving = false;
        accuracyMeters = 0.0d;
        lastApproachAt = 0L;
        lastArriveAt = 0L;
        lastFinishedStop = null;
        nextStop = null;
        nextDistanceMeters = -1;
        for (int i = 0; i < states.size(); i++) {
            states.get(i).reset();
        }
    }

    // ------------------------------------------------------------------
    // Главный вход: новая координата
    // ------------------------------------------------------------------

    /**
     * Обработать координату.
     *
     * @param lat           широта, градусы
     * @param lon           долгота, градусы
     * @param accuracy      точность в метрах (<= 0, если неизвестна)
     * @param timeMs        монотонное время в миллисекундах
     * @param speedMps      скорость в м/с (отрицательная, если неизвестна)
     * @param bearingDeg    курс в градусах (отрицательный, если неизвестен)
     * @return события в том порядке, в каком их надо озвучить
     */
    public List<Event> onFix(double lat, double lon, double accuracy, long timeMs,
                             double speedMps, double bearingDeg) {
        ArrayList<Event> events = new ArrayList<>(2);
        if (Double.isNaN(lat) || Double.isNaN(lon) || timeMs <= 0L) {
            return events;
        }
        if (accuracy > MAX_ACCURACY_METERS) {
            return events;
        }
        if (accuracy > 0) {
            this.accuracyMeters = accuracy;
        }

        boolean first = !hasFix;
        hasFix = true;
        if (first) {
            firstFixAt = timeMs;
            movingAt = timeMs;
        }

        double distanceFromLast = -1.0d;
        double derivedSpeed = -1.0d;
        long deltaMs = timeMs - lastFixAt;
        if (lastFixValid && deltaMs > 0L) {
            distanceFromLast = distance(lastLat, lastLon, lat, lon);
            derivedSpeed = distanceFromLast * 1000.0d / deltaMs;
            if (speedMps < 0) {
                speedMps = derivedSpeed;
            }
        }
        if (speedMps < 0) {
            speedMps = 0.0d;
        }
        this.speedMps = speedMps;

        // Некоторые приёмники сообщают скорость 0, хотя координаты меняются.
        // Тогда движением считаем заметное перемещение между точками.
        boolean moving = speedMps >= MIN_SPEED_MPS
                || (derivedSpeed >= 2.0d && distanceFromLast >= 8.0d);

        // Курс: доверяем встроенному курсу на скорости, иначе считаем по двум точкам.
        if (bearingDeg >= 0 && speedMps >= 1.5d) {
            heading = bearingDeg;
            headingValid = true;
            headingAt = timeMs;
        } else if (lastFixValid && distanceFromLast >= 15.0d) {
            heading = bearing(lastLat, lastLon, lat, lon);
            headingValid = true;
            headingAt = timeMs;
        }
        if (headingValid && timeMs - headingAt > HEADING_TTL_MS) {
            headingValid = false;
        }

        if (moving) {
            movingAt = timeMs;
        }
        idle = timeMs - movingAt > idleMs;
        this.moving = moving;

        // Обновляем расстояния и «память» об остановках.
        for (int i = 0; i < states.size(); i++) {
            StopState st = states.get(i);
            double d = distance(lat, lon, st.stop.lat, st.stop.lon);
            st.distance = d;
            if (d < st.minDistance) {
                st.minDistance = d;
            }
            if (d > arriveMeters + 30) {
                st.seenFar = true;
            }
            if (d <= windowMeters) {
                st.lastSeenAt = timeMs;
            } else if (d > RESET_RADIUS_METERS && timeMs - st.lastSeenAt > RESET_AFTER_MS) {
                st.reset();
                st.lastSeenAt = timeMs;
            }
        }

        StopState best = findNext(lat, lon);
        if (best != null) {
            nextStop = best.stop;
            nextDistanceMeters = (int) Math.round(best.distance);
        } else {
            nextStop = null;
            nextDistanceMeters = -1;
        }

        if (best != null && !idle) {
            boolean mayArrive = best.seenFar || timeMs - firstFixAt > 20000L;
            if (best.distance <= arriveMeters + 25) {
                // Остановка уже рядом: предупреждать «через 50 метров» поздно и странно.
                if (!best.arrived && headingValid && mayArrive
                        && timeMs - lastArriveAt >= 2000L) {
                    best.arrived = true;
                    best.approached = true;
                    lastArriveAt = timeMs;
                    events.add(new Event(EVENT_ARRIVE, best.stop, (int) Math.round(best.distance)));
                }
            } else if (!best.approached && timeMs - lastApproachAt >= minGapMs) {
                double approachLimit = approachMeters;
                if (lastFinishedStop != null) {
                    double previousGap = distance(lastFinishedStop.lat, lastFinishedStop.lon,
                            best.stop.lat, best.stop.lon);
                    approachLimit = Math.min(approachLimit, previousGap / 2.0d);
                }
                if (best.distance <= approachLimit) {
                    best.approached = true;
                    lastApproachAt = timeMs;
                    events.add(new Event(EVENT_APPROACH, best.stop,
                            (int) Math.round(best.distance)));
                }
            }
        }

        if (!idle) {
            events.addAll(collectPassedEvents(lat, lon, timeMs));
            rememberFinished(lat, lon, events);
        }

        lastLat = lat;
        lastLon = lon;
        lastFixAt = timeMs;
        lastFixValid = true;
        return events;
    }

    /**
     * Остановки, которые остались позади.
     *
     * Если остановку проскочили и «остановка рядом» не успела прозвучать
     * (частые пропуски GPS на скорости), здесь же выдаётся отложенное
     * объявление о ней — лучше поздно, чем молча проехать.
     */
    private List<Event> collectPassedEvents(double lat, double lon, long timeMs) {
        ArrayList<Event> events = new ArrayList<>(1);
        for (int i = 0; i < states.size(); i++) {
            StopState st = states.get(i);
            if (st.passed) {
                continue;
            }
            if (!st.approached && !st.arrived) {
                continue;
            }
            double d = st.distance;
            if (d <= st.minDistance + 35 || d <= arriveMeters + 25) {
                continue;
            }
            if (!moving) {
                continue;
            }            if (headingValid) {
                double toStop = bearing(lat, lon, st.stop.lat, st.stop.lon);
                if (angleDiff(heading, toStop) <= 100) {
                    continue;
                }
            }
            st.passed = true;
            if (!st.arrived && st.minDistance <= arriveMeters + 15) {
                st.arrived = true;
                events.add(new Event(EVENT_ARRIVE, st.stop, (int) Math.round(st.minDistance)));
            } else if (st.arrived && announcePassed) {
                events.add(new Event(EVENT_PASSED, st.stop, (int) Math.round(d)));
            }
        }
        return events;
    }

    /** Ближайшая остановка впереди (или просто ближайшая, пока курс неизвестен). */
    private StopState findNext(double lat, double lon) {
        StopState best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int i = 0; i < states.size(); i++) {
            StopState st = states.get(i);
            if (st.arrived || st.passed) {
                continue;
            }
            double d = st.distance;
            if (d > windowMeters) {
                continue;
            }
            if (headingValid) {
                double toStop = bearing(lat, lon, st.stop.lat, st.stop.lon);
                if (angleDiff(heading, toStop) > aheadDegrees) {
                    continue;
                }
            }
            if (d < bestDistance) {
                bestDistance = d;
                best = st;
            }
        }
        return best;
    }

    /**
     * Запоминает последнюю завершённую остановку, чтобы ограничить зону
     * следующего предупреждения половиной реального промежутка между ними.
     */
    private void rememberFinished(double lat, double lon, List<Event> events) {
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            if (event.type != EVENT_ARRIVE && event.type != EVENT_PASSED) {
                continue;
            }
            double d = distance(lat, lon, event.stop.lat, event.stop.lon);
            if (d < nearest) {
                nearest = d;
                lastFinishedStop = event.stop;
            }
        }
    }

    // ------------------------------------------------------------------
    // Состояние для экрана
    // ------------------------------------------------------------------

    public Snapshot snapshot() {
        return new Snapshot(hasFix, idle, headingValid, nextStop, nextDistanceMeters,
                (int) Math.round(accuracyMeters));
    }

    /** Снимок состояния для экрана «Объявление остановок». */
    public static final class Snapshot {
        public final boolean hasFix;
        public final boolean idle;
        public final boolean headingKnown;
        public final TripStop nextStop;
        public final int nextDistanceMeters;
        public final int accuracyMeters;

        Snapshot(boolean hasFix, boolean idle, boolean headingKnown, TripStop nextStop,
                 int nextDistanceMeters, int accuracyMeters) {
            this.hasFix = hasFix;
            this.idle = idle;
            this.headingKnown = headingKnown;
            this.nextStop = nextStop;
            this.nextDistanceMeters = nextDistanceMeters;
            this.accuracyMeters = accuracyMeters;
        }
    }

    /** Одно событие: что объявить. */
    public static final class Event {
        public final int type;
        public final TripStop stop;
        /** Расстояние в метрах на момент события. */
        public final int distanceMeters;

        Event(int type, TripStop stop, int distanceMeters) {
            this.type = type;
            this.stop = stop;
            this.distanceMeters = distanceMeters;
        }
    }

    // ------------------------------------------------------------------
    // Внутренности
    // ------------------------------------------------------------------

    private boolean hasSameNameNearby(TripStop stop) {
        String key = normalizeName(stop.name);
        if (key.isEmpty()) {
            return true;
        }
        for (int i = 0; i < states.size(); i++) {
            TripStop other = states.get(i).stop;
            if (!key.equals(normalizeName(other.name))) {
                continue;
            }
            if (distance(stop.lat, stop.lon, other.lat, other.lon) <= DEDUPE_RADIUS_METERS) {
                return true;
            }
        }
        return false;
    }

    /** Соседние платформы и по-разному названные остановки одного места. */
    private boolean hasCloseStop(TripStop stop) {
        for (int i = 0; i < states.size(); i++) {
            TripStop other = states.get(i).stop;
            if (distance(stop.lat, stop.lon, other.lat, other.lon)
                    <= SAME_PLACE_RADIUS_METERS) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeName(String name) {
        if (name == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(name.length());
        boolean pendingSpace = false;
        for (int i = 0; i < name.length(); i++) {
            char c = Character.toLowerCase(name.charAt(i));
            if (c == '\u0451') { // ё -> е
                c = '\u0435';
            }
            if (Character.isLetterOrDigit(c)) {
                if (pendingSpace && out.length() > 0) {
                    out.append(' ');
                }
                out.append(c);
                pendingSpace = false;
            } else {
                pendingSpace = true;
            }
        }
        return out.toString();
    }

    private static int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        }
        return value > max ? max : value;
    }

    private static double angleDiff(double a, double b) {
        double diff = Math.abs(a - b) % 360.0d;
        return diff > 180.0d ? 360.0d - diff : diff;
    }

    private static double distance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2.0d) * Math.sin(dLat / 2.0d)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2.0d) * Math.sin(dLon / 2.0d);
        return 2.0d * EARTH_RADIUS_METERS * Math.asin(Math.min(1.0d, Math.sqrt(a)));
    }

    private static double bearing(double lat1, double lon1, double lat2, double lon2) {
        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double deltaLon = Math.toRadians(lon2 - lon1);
        double y = Math.sin(deltaLon) * Math.cos(phi2);
        double x = Math.cos(phi1) * Math.sin(phi2)
                - Math.sin(phi1) * Math.cos(phi2) * Math.cos(deltaLon);
        double degrees = Math.toDegrees(Math.atan2(y, x));
        return (degrees + 360.0d) % 360.0d;
    }

    private static final class StopState {
        final TripStop stop;
        boolean approached;
        boolean arrived;
        boolean passed;
        boolean seenFar;
        double minDistance = Double.MAX_VALUE;
        double distance = Double.MAX_VALUE;
        long lastSeenAt;

        StopState(TripStop stop) {
            this.stop = stop;
        }

        void reset() {
            approached = false;
            arrived = false;
            passed = false;
            seenFar = false;
            minDistance = Double.MAX_VALUE;
        }
    }
}
