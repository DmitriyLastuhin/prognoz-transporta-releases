package com.noillicedert.bus_unofficial_client.recycler;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import com.noillicedert.bus_unofficial_client.entities.Transport;

/**
 * Раскрываемые подробности конкретного рейса: где машина сейчас (lastst),
 * её направление (where) и через сколько минут она будет у остановки (arrt).
 *
 * Все три поля уже приходят в ответе сервера в строке прогноза остановки.
 */
public final class WamTripDetails {
    private WamTripDetails() {
    }

    /** Стабильный ключ рейса для запоминания раскрытых подробностей. */
    public static String key(Transport transport) {
        if (transport == null) {
            return "";
        }
        String route = transport.getUniqStr();
        String id = transport.vehicleId == null ? "" : transport.vehicleId.trim();
        if (id.length() == 0) {
            id = transport.getBoardNumber();
        }
        if (id.length() == 0) {
            return route + "|arr|" + transport.wamArrAt;
        }
        return route + "|veh|" + id;
    }

    /** Идентификатор представления, привязанный к рейсу: фокус TalkBack не съедет на чужой рейс. */
    private static int viewId(String kind, Transport transport) {
        int hash = (kind + ":" + key(transport)).hashCode() & 0x0fffffff;
        return 0x21000000 | hash;
    }

    public static int summaryViewId(Transport transport) {
        return viewId("summary", transport);
    }

    public static int toggleViewId(Transport transport) {
        return viewId("toggle", transport);
    }

    public static int stopsButtonViewId(Transport transport) {
        return viewId("stops", transport);
    }

    public static int detailsViewId(Transport transport) {
        return viewId("details", transport);
    }

    /** Название рейса для озвучки: «троллейбус 15, борт 1234». */
    public static String tripTitle(Transport transport) {
        if (transport == null || transport.route == null) {
            return "рейс";
        }
        String route = WamForecastA11y.routeOf(
                transport.route.getType() + "-" + transport.route.getNum());
        route = route == null ? "" : route.trim();
        if (route.length() == 0) {
            route = "рейс";
        }
        String board = transport.getBoardNumber();
        return board.length() == 0 ? route : route + ", борт " + board;
    }

    /** Подпись кнопки и действия TalkBack: «Подробности рейса: …» или «Свернуть …». */
    public static String toggleSpeech(Transport transport, boolean expanded) {
        return (expanded ? "Свернуть подробности рейса: " : "Подробности рейса: ")
                + tripTitle(transport);
    }

    /** Кнопка-значок в строке прогноза. */
    public static void bindIconToggle(ImageButton toggle, Transport transport, boolean expanded) {
        if (toggle == null) {
            return;
        }
        toggle.setContentDescription(toggleSpeech(transport, expanded));
        ViewCompat.setStateDescription(toggle, expanded ? "развёрнуто" : "свёрнуто");
    }

    /** Текстовая кнопка под дополнительным рейсом в раскрытой строке прогноза. */
    public static void bindTextToggle(Button toggle, Transport transport, boolean expanded) {
        if (toggle == null) {
            return;
        }
        toggle.setText(expanded ? "Свернуть подробности" : "Подробности рейса");
        toggle.setContentDescription(toggleSpeech(transport, expanded));
        ViewCompat.setStateDescription(toggle, expanded ? "развёрнуто" : "свёрнуто");
    }

    /**
     * Кнопка перехода к оставшимся остановкам рейса. Она доступна только
     * после раскрытия подробностей и только когда сервер дал идентификатор
     * машины (vehid): без него прогноз конкретного рейса не запросить.
     */
    public static void bindStopsButton(Button button, Transport transport, boolean expanded) {
        if (button == null) {
            return;
        }
        String id = transport == null || transport.vehicleId == null
                ? "" : transport.vehicleId.trim();
        boolean visible = expanded && id.length() > 0;
        button.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (!visible) {
            return;
        }
        button.setText("Следующие остановки этого рейса");
        button.setContentDescription("Следующие остановки этого рейса: " + tripTitle(transport));
    }

    /** Показать или скрыть текст подробностей; при раскрытии текст всегда свежий. */
    public static void bindDetails(TextView details, Transport transport, boolean expanded,
                                   Context context) {
        if (details == null) {
            return;
        }
        if (context == null) {
            context = details.getContext();
        }
        details.setText(detailsText(transport, context));
        details.setVisibility(expanded ? View.VISIBLE : View.GONE);
    }

    /**
     * Подробности рейса. Первая строка называет рейс, чтобы после обновления
     * прогноза или при переходе по строкам TalkBack не терял контекст.
     */
    public static String detailsText(Transport transport, Context context) {
        if (transport == null) {
            return "";
        }
        StringBuilder text = new StringBuilder();
        addLine(text, "Рейс: " + tripTitle(transport));

        String last = clean(transport.lastStop);
        addLine(text, last.length() == 0
                ? "Где машина сейчас: нет данных"
                : "Где машина сейчас: остановка «" + last + "»");

        String direction = clean(transport.direction);
        addLine(text, direction.length() == 0
                ? "Направление: не указано"
                : "Направление: «" + direction + "»");

        addLine(text, arrivalLine(transport, context));
        return text.toString();
    }

    private static String arrivalLine(Transport transport, Context context) {
        String raw = transport.wamText(context);
        raw = raw == null ? "" : raw.trim();
        if (raw.length() == 0) {
            return "До вашей остановки: нет данных";
        }
        String speech = WamForecastA11y.timeOf(raw);
        if (speech == null || speech.trim().length() == 0) {
            speech = raw;
        }
        if ("подъезжает".equalsIgnoreCase(speech)) {
            return "Подъезжает к вашей остановке";
        }
        if (speech.startsWith("примерно ")) {
            return "Будет у вашей остановки примерно через "
                    + speech.substring("примерно ".length());
        }
        if (speech.startsWith("меньше")) {
            return "Будет у вашей остановки меньше чем через минуту";
        }
        return "Будет у вашей остановки через " + speech;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static void addLine(StringBuilder text, String line) {
        if (line == null) {
            return;
        }
        String trimmed = line.trim();
        if (trimmed.length() == 0) {
            return;
        }
        if (text.length() > 0) {
            text.append('\n');
        }
        text.append(trimmed);
        char last = trimmed.charAt(trimmed.length() - 1);
        if (last != '.' && last != '!' && last != '?') {
            text.append('.');
        }
    }
}
