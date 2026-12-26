package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.view.Menu;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.noillicedert.bus_unofficial_client.activities.HelpActivity;
/* loaded from: classes.dex */
public final class WamHelp {
    public static final int MENU_ID = 2131392378;

    private static final String DOWNLOAD_URL =
            "https://github.com/DmitriyLastuhin/prognoz-transporta/releases/latest/download/bus-update.apk";

    private static final String[] SECTIONS = {
        "<b>Коротко о приложении</b><br/>«Прогноз транспорта» показывает, какой транспорт подойдёт к выбранной остановке и через сколько минут. Приложение создано в первую очередь для незрячих и слабовидящих людей: экраны, прогнозы и объявления рассчитаны на работу с TalkBack.",
        "<b>Первый запуск</b><br/>1. Выберите город в списке городов.<br/>2. Когда приложение попросит, разрешите уведомления и доступ к местоположению. Местоположение нужно для ближайших остановок и поездки, уведомления — для объявлений на заблокированном экране и напоминаний.<br/>3. На главном экране откройте вкладку «Открыть ближайшие остановки» или через «Меню» выберите «Поиск остановок».<br/>4. Найдите остановку и откройте её. Откроется прогноз: маршруты, тип транспорта и время прибытия.<br/><br/>На главном экране есть вкладки «Открыть ближайшие остановки» и «Открыть избранные остановки». Если разрешена геолокация, при запуске может сразу открыться ближайшая остановка.",
        "<b>Остановки и прогноз</b><br/>Вкладка «Список» показывает маршруты и время прибытия, вкладка «Карта» — транспорт и остановки на карте.<br/><br/>Если сервер сообщает направления, над списком появляется кнопка «Направление». Нажмите её и выберите конечную остановку — в списке останутся только маршруты этого направления. Пункт «Все направления» возвращает полный список.<br/><br/>У каждого рейса можно раскрыть подробности: нажмите кнопку «Подробности рейса». TalkBack прочитает, где машина сейчас, её направление и через сколько минут она будет у вашей остановки. Такая кнопка есть у ближайшего рейса в строке прогноза и у каждого рейса в раскрытом списке маршрута. Повторное нажатие скрывает подробности. В меню действий TalkBack у рейса есть пункт «Подробности рейса»; когда подробности раскрыты, он называется «Свернуть подробности рейса».<br/><br/>После раскрытия подробностей доступна кнопка «Следующие остановки этого рейса». Она запрашивает у сервера прогноз выбранной машины и показывает оставшиеся остановки от ближайшей до конечной со временем прибытия. Такую же кнопку можно нажать в карточке выбранной машины на карте.<br/><br/>Добавить остановку в избранное можно из строки ближайшей остановки или из результатов поиска. На строке есть действие TalkBack «Добавить остановку … в избранное»; после добавления оно называется «Убрать остановку … из избранного». Если у строки есть такие действия, TalkBack подсказывает: «Доступны действия». Чтобы открыть действия TalkBack на строке, смахните одним пальцем вверх или вниз.<br/><br/>В избранных остановках на строке доступны действия «Переименовать остановку …», «Выбрать остановку … для действий» — чтобы выбрать несколько остановок — и «Удалить остановку … из избранного».<br/><br/>Чтобы следить за одной остановкой, откройте её прогноз и включите «Автообновление» в меню прогноза. Если при этом заблокировать экран, приложение продолжит обновлять данные и объявлять «Подъезжает» и «Уехал». Пока экран заблокирован, в уведомлении остаётся последняя фраза; после разблокировки фоновый режим отключается.<br/><br/>Для маршрута доступно напоминание: в окне «Напоминание о маршруте …» можно выбрать, сколько времени сообщать о движении ближайшей машины — 15, 30 или 60 минут. Там же можно один раз попросить сообщить, когда по прогнозу до прибытия останется не больше 10, 5 или 3 минут. Приближение считается по свежему ответу сервера. Действие TalkBack «Напоминание о маршруте …» находится на строке маршрута. Если рейсов несколько, там же есть действия «Показать все рейсы маршрута …» или, когда они раскрыты, «Скрыть все рейсы маршрута …». При периодическом напоминании приложение раз в минуту сообщает, где ближайшая машина этого маршрута. Нужно разрешение на уведомления.<br/><br/>Если нужны только определённые маршруты, создайте список в разделе «Списки маршрутов» и отфильтруйте прогноз по нему. На строке списка доступны действия «Изменить название списка …» и «Удалить список …».",
        "<b>Поездка</b><br/>Кнопка «Начать поездку» есть на экране остановки и на главном экране над нижними вкладками. Поездка по геолокации работает без интернета: приложение использует сохранённые остановки города. Оно определяет ваше местоположение и объявляет, какие остановки приближаются. Экран можно погасить: объявления продолжают работать. На главном экране, пока поездка идёт, кнопка называется «Остановить поездку».<br/><br/>В уведомлении доступны «Следующая» (повторить информацию о следующей остановке), «Повторить» (последнее объявление) и «Остановить». На экране поездки есть «Следующая остановка», «Повторить объявление» и кнопка, которая называется «Начать поездку», пока поездка не идёт, и «Остановить поездку», когда она идёт.<br/><br/>Настройки объявлений находятся в «Настройках» → «Объявление остановок»: объявлять расстояние, дистанция приближения, объявлять проезд остановки, только избранные остановки и вибрация.<br/><br/>«Дистанция приближения» задаёт, за сколько метров до следующей остановки один раз прозвучит предупреждение. Доступны 100, 150 и 200 метров. Если соседние остановки стоят ближе, приложение само сокращает дистанцию — не больше половины промежутка, чтобы предупреждения не накладывались. На объявления «Остановка …» и «Проехали …» эта настройка не влияет; в поездке до выбранной остановки остаются отдельные пороги 500, 150 и 60 метров.<br/><br/>Синтезатор речи, скорость речи и проверка голоса находятся в «Настройках» → «Специальные возможности».", 
        "<b>Поездка до конкретной остановки</b><br/>1. Найдите нужную остановку в поиске, избранном или списке ближайших.<br/>2. Откройте её прогноз.<br/>3. Выберите «Поездка до этой остановки».<br/><br/>Приложение следит за расстоянием до выбранной остановки. В пути оно сообщает примерно за 500, 150 и 60 метров до цели, а затем — что вы приехали. Расстояние до цели показывается на экране поездки и в уведомлении; кнопка «Следующая» сообщает его голосом. Для поездки нужен доступ к геолокации и уведомлениям.",
        "<b>Города и поиск</b><br/>Город выбирается из списка городов. Маршруты текущего города обновляются автоматически раз в сутки. Если вы оказались в другом скачанном городе, приложение может предложить переключиться только с вашего согласия.<br/><br/>Поиск идёт по базе текущего города. В ней могут быть остановки общих маршрутов, расположенные в соседнем городе. Гостевой город выбирают в «Настройках» → «Город и поиск»; избранное и списки маршрутов у каждого города свои.<br/><br/>Лишний скачанный город можно удалить там же. Вместе с ним удалятся его избранное и списки маршрутов. Текущий, основной и гостевой город удалить нельзя.",
        "<b>Настройки и доступность</b><br/>В боковом меню и в «Настройках» → «Специальные возможности» есть переключатель «Режим для слабовидящих». Включите его: увеличится шрифт, кнопки станут крупнее, цвета — контрастнее. В настройках можно выбрать светлый или тёмный фон.<br/><br/>В «Настройках» → «Общие» выбираются тема, интервал автообновления, размер номера маршрута на карте и автообновление транспорта.",
        "<b>Если нет интернета</b><br/>Последний успешный прогноз по остановке сохраняется на устройстве на 5 минут. Если связи нет, TalkBack прочитает сохранённые данные и предупредит, что они не свежие. Когда прогноз старше 5 минут, время прибытия не показывается.",
        "<b>Обновление приложения</b><br/>Приложение проверяет обновления при каждом запуске. Если новая версия найдена, APK скачивается с GitHub и сразу открывается системный установщик; избранные остановки и настройки сохраняются. Проверить обновления вручную можно в «О приложении» → «Проверить обновления».<br/><br/>Android может попросить разрешение на установку из этого приложения, а при установке предупредить через Google Play Защиту. Это обычное поведение для APK вне магазина. Постоянная ссылка: <a href=\"https://github.com/DmitriyLastuhin/prognoz-transporta/releases/latest/download/bus-update.apk\">скачать приложение</a>.",
        "<b>Свободная лицензия</b><br/>«Прогноз транспорта» — свободное программное обеспечение. Платной активации и пробного периода нет. Программа распространяется по лицензии GNU General Public License v3.0 only (GPL-3.0-only), без гарантий. Исходный код и полный текст лицензии: <a href=\"https://github.com/DmitriyLastuhin/prognoz-transporta\">github.com/DmitriyLastuhin/prognoz-transporta</a>.",
        "<b>Правовая информация</b><br/>«Прогноз транспорта» — неофициальное приложение, не связанное с перевозчиками, администрациями городов и поставщиками данных. Данные используются только для отображения пользователю; права на них принадлежат правообладателям. Программа распространяется как свободное программное обеспечение по лицензии GNU General Public License v3.0 only (GPL-3.0-only), без гарантий. Исходный код: <a href=\"https://github.com/DmitriyLastuhin/prognoz-transporta\">https://github.com/DmitriyLastuhin/prognoz-transporta</a>. Информация предоставляется «как есть»: её точность и доступность зависят от источника. Границы городов: © OpenStreetMap contributors, ODbL."
    };

    private static final String TITLE = "Помощь";

    private WamHelp() {
    }

    public static void addMenuItem(Activity activity) {
        try {
            View findViewById = activity.findViewById(R.id.navigation_view);
            if (findViewById == null) {
                return;
            }
            Object invoke = findViewById.getClass().getMethod("getMenu", new Class[0]).invoke(findViewById, new Object[0]);
            if (invoke instanceof Menu) {
                ((Menu) invoke).add(0, MENU_ID, 98, TITLE).setCheckable(false).setIcon(R.drawable.all_info_24dp);
            }
        } catch (Throwable th) {
        }
    }

    public static void show(final Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            activity.startActivity(new Intent(activity, HelpActivity.class));
        } catch (Throwable th) {
        }
    }

    /** Собирает содержимое экрана «Помощь» для HelpActivity. */
    public static View createContent(final Activity activity) {
        try {
            float f = activity.getResources().getDisplayMetrics().density;
            LinearLayout linearLayout2 = new LinearLayout(activity);
            linearLayout2.setOrientation(1);
            int i = (int) ((24.0f * f) + 0.5f);
            linearLayout2.setPadding(i, i, i, i);
            int sectionIndex = 0;
            for (String str : SECTIONS) {
                int headingEnd = str.indexOf("</b>");
                String headingHtml = null;
                String bodyHtml = str;
                if (str.startsWith("<b>") && headingEnd > 3) {
                    headingHtml = str.substring(3, headingEnd);
                    bodyHtml = str.substring(headingEnd + 4);
                    if (bodyHtml.startsWith("<br/>")) {
                        bodyHtml = bodyHtml.substring(5);
                    } else if (bodyHtml.startsWith("<br>")) {
                        bodyHtml = bodyHtml.substring(4);
                    }
                }
                if (headingHtml != null) {
                    // Заголовок и текст — отдельные элементы, как в «Барометре»:
                    // так TalkBack читает заголовок отдельно от раздела, а не
                    // склеивает их в один длинный текст.
                    TextView headingView = new TextView(activity);
                    headingView.setText(Html.fromHtml(headingHtml));
                    headingView.setTextSize(2, 16.0f);
                    headingView.setTypeface(Typeface.DEFAULT_BOLD);
                    markAsAccessibilityHeading(headingView);
                    headingView.setPadding(0, sectionIndex == 0 ? 0
                            : (int) ((16.0f * f) + 0.5f), 0, 0);
                    linearLayout2.addView(headingView, new LinearLayout.LayoutParams(-1, -2));
                }
                TextView textView = new TextView(activity);
                Spanned spanned = Html.fromHtml(bodyHtml);
                if (bodyHtml.contains(DOWNLOAD_URL)) {
                    SpannableStringBuilder builder = new SpannableStringBuilder(spanned);
                    URLSpan[] spans = builder.getSpans(0, builder.length(), URLSpan.class);
                    for (URLSpan span : spans) {
                        if (DOWNLOAD_URL.equals(span.getURL())) {
                            int start = builder.getSpanStart(span);
                            int end = builder.getSpanEnd(span);
                            builder.removeSpan(span);
                            builder.setSpan(new DownloadLink(activity), start, end,
                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        }
                    }
                    textView.setText(builder);
                } else {
                    textView.setText(spanned);
                }
                textView.setTextSize(2, 16.0f);
                textView.setMovementMethod(LinkMovementMethod.getInstance());
                textView.setLinksClickable(true);
                linearLayout2.addView(textView, new LinearLayout.LayoutParams(-1, -2));
                sectionIndex++;
            }

            Button button = new Button(activity);
            button.setText("Скачать приложение");
            button.setContentDescription("Проверяет обновление и скачивает последнюю версию приложения с GitHub");
            button.setAllCaps(false);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    WamUpdater.downloadNow(activity);
                }
            });
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, -2);
            buttonParams.topMargin = (int) ((16.0f * f) + 0.5f);
            linearLayout2.addView(button, buttonParams);

            return linearLayout2;
        } catch (Throwable th) {
            return null;
        }
    }

    private static void markAsAccessibilityHeading(TextView view) {
        view.setAccessibilityHeading(true);
        view.setScreenReaderFocusable(true);
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setHeading(true);
            }
        });
    }

    private static final class DownloadLink extends ClickableSpan {
        private final Activity activity;

        DownloadLink(Activity activity) {
            this.activity = activity;
        }

        @Override
        public void onClick(View view) {
            WamUpdater.downloadNow(this.activity);
        }

        @Override
        public void updateDrawState(TextPaint textPaint) {
            super.updateDrawState(textPaint);
            textPaint.setUnderlineText(true);
        }
    }

}
