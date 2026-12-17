package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.content.Intent;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.noillicedert.bus_unofficial_client.activities.HelpActivity;
/* loaded from: classes.dex */
public final class WamHelp {
    public static final int MENU_ID = 2131392378;

    private static final String DOWNLOAD_URL =
            "https://gitflic.ru/project/lastuhin/prognoz-transporta-releases/blob/raw?branch=main&file=bus-update.apk";

    private static final String[] SECTIONS = {
        "<b>Коротко о приложении</b><br/>«Прогноз транспорта» показывает, какой транспорт подойдёт к выбранной остановке и через сколько минут. Приложение создано в первую очередь для незрячих и слабовидящих людей: экраны, прогнозы и объявления рассчитаны на работу с TalkBack.",
        "<b>Первый запуск</b><br/>1. Выберите город в списке городов.<br/>2. Когда приложение попросит, разрешите уведомления и доступ к местоположению. Местоположение нужно для ближайших остановок и поездки, уведомления — для объявлений на заблокированном экране и напоминаний.<br/>3. На главном экране откройте вкладку «Открыть ближайшие остановки» или через «Меню» выберите «Поиск остановок».<br/>4. Найдите остановку и откройте её. Откроется прогноз: маршруты, тип транспорта и время прибытия.<br/><br/>На главном экране есть вкладки «Открыть ближайшие остановки» и «Открыть избранные остановки». Если разрешена геолокация, при запуске может сразу открыться ближайшая остановка.",
        "<b>Остановки и прогноз</b><br/>Вкладка «Список» показывает маршруты и время прибытия, вкладка «Карта» — транспорт и остановки на карте.<br/><br/>Добавить остановку в избранное можно из строки ближайшей остановки или из результатов поиска. На строке есть действие TalkBack «Добавить остановку … в избранное»; после добавления оно называется «Убрать остановку … из избранного». Чтобы перейти к действию TalkBack на строке, смахните одним пальцем вверх или вниз.<br/><br/>В избранных остановках на строке доступны действия «Переименовать остановку …», «Выбрать остановку … для действий» — чтобы выбрать несколько остановок — и «Удалить остановку … из избранного».<br/><br/>Чтобы следить за одной остановкой, откройте её прогноз и включите «Автообновление» в меню прогноза. Если при этом заблокировать экран, приложение продолжит обновлять данные и объявлять «Подъезжает» и «Уехал». Пока экран заблокирован, в уведомлении остаётся последняя фраза; после разблокировки фоновый режим отключается.<br/><br/>Для маршрута доступно напоминание на 15, 30 или 60 минут. В строке маршрута есть действие «Напоминание о маршруте …». Если рейсов несколько, там же есть действия «Показать все рейсы маршрута …» или, когда они раскрыты, «Скрыть все рейсы маршрута …». Приложение раз в минуту сообщает, где ближайшая машина этого маршрута. Нужно разрешение на уведомления.<br/><br/>Если нужны только определённые маршруты, создайте список в разделе «Списки маршрутов» и отфильтруйте прогноз по нему. На строке списка доступны действия «Изменить название списка …» и «Удалить список …».",
        "<b>Поездка</b><br/>Откройте остановку и выберите «Начать поездку». Приложение определяет ваше местоположение и объявляет, какие остановки приближаются и когда выходить. Экран можно погасить: объявления продолжают работать.<br/><br/>В уведомлении доступны «Следующая» (повторить информацию о следующей остановке), «Повторить» (последнее объявление) и «Остановить». На экране поездки есть «Следующая остановка», «Повторить объявление» и кнопка, которая называется «Начать поездку», пока поездка не идёт, и «Остановить поездку», когда она идёт.<br/><br/>Настройки объявлений находятся в «Настройках» → «Объявление остановок»: объявлять расстояние, дистанция приближения, объявлять проезд остановки, только избранные остановки и вибрация.<br/><br/>Синтезатор речи, скорость речи и проверка голоса находятся в «Настройках» → «Специальные возможности».",
        "<b>Поездка до конкретной остановки</b><br/>1. Найдите нужную остановку в поиске, избранном или списке ближайших.<br/>2. Откройте её прогноз.<br/>3. Выберите «Поездка до этой остановки».<br/><br/>Приложение предложит прямой маршрут, вариант с одной пересадкой или поездку по расстоянию. В пути оно сообщает, сколько остановок осталось до вашей, и подсказывает, где делать пересадку. Если подходящего маршрута нет, останется вариант по расстоянию: объявления прозвучат примерно за 500, 150 и 60 метров до цели. Для планирования поездки нужен интернет.",
        "<b>Города и поиск</b><br/>Город выбирается из списка городов. Маршруты текущего города обновляются автоматически раз в сутки. Если вы оказались в другом скачанном городе, приложение может предложить переключиться только с вашего согласия.<br/><br/>Поиск идёт по базе текущего города. В ней могут быть остановки общих маршрутов, расположенные в соседнем городе. Гостевой город выбирают в «Настройках» → «Город и поиск»; избранное и списки маршрутов у каждого города свои.<br/><br/>Лишний скачанный город можно удалить там же. Вместе с ним удалятся его избранное и списки маршрутов. Текущий, основной и гостевой город удалить нельзя.",
        "<b>Настройки и доступность</b><br/>В боковом меню и в «Настройках» → «Специальные возможности» есть переключатель «Режим для слабовидящих». Включите его: увеличится шрифт, кнопки станут крупнее, цвета — контрастнее. В настройках можно выбрать светлый или тёмный фон.<br/><br/>В «Настройках» → «Общие» выбираются тема, интервал автообновления, размер номера маршрута на карте и автообновление транспорта.",
        "<b>Если нет интернета</b><br/>Последний успешный прогноз по остановке сохраняется на устройстве на 5 минут. Если связи нет, TalkBack прочитает сохранённые данные и предупредит, что они не свежие. Когда прогноз старше 5 минут, время прибытия не показывается.",
        "<b>Обновление приложения</b><br/>Приложение раз в день проверяет обновления при запуске. Откройте «О приложении» и выберите «Проверить обновления». Новый APK скачивается, после чего открывается системный установщик; избранные остановки, настройки и лицензия сохраняются.<br/><br/>Android может попросить разрешение на установку из этого приложения, а при установке предупредить через Google Play Защиту. Это обычное поведение для APK вне магазина. Постоянная ссылка: <a href=\"https://gitflic.ru/project/lastuhin/prognoz-transporta-releases/blob/raw?branch=main&amp;file=bus-update.apk\">скачать приложение</a>.",
        "<b>Лицензия и пробный период</b><br/>Первые 5 дней приложение работает бесплатно и без ограничений. Стоимость лицензии: 1 месяц — 500 ₽, 1 год — 1500 ₽, бессрочно — 3000 ₽.<br/><br/>Чтобы купить лицензию, откройте «Поддержка» и свяжитесь с разработчиком: укажите срок и ID устройства. ID можно посмотреть в окне «Лицензия», а в «О приложении» есть элемент «Скопировать ID устройства». В ответ вы получите код из восьми символов. Введите его в «О приложении» → «Лицензия» и выберите «Активировать».<br/><br/>Пока пробный период действует, окно «Пробный период» показывается при каждом запуске: выберите «Продолжить». После окончания срока без активированного кода приложение работать не будет.",
        "<b>Поддержка</b><br/>Ошибки, вопросы, пожелания и вопросы лицензии — в разделе «Поддержка». Откройте его и свяжитесь с разработчиком: способы связи есть на этом экране. При обращении представьтесь, укажите модель телефона, версию Android и версию программы и кратко опишите суть проблемы.",
        "<b>Правовая информация</b><br/>«Прогноз транспорта» — неофициальное приложение, не связанное с перевозчиками, администрациями городов и поставщиками данных. Данные используются только для отображения пользователю; права на них принадлежат правообладателям. Лицензионный платёж относится к использованию приложения и его поддержке. Информация предоставляется «как есть»: её точность и доступность зависят от источника. Границы городов: © OpenStreetMap contributors, ODbL."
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
            for (String str : SECTIONS) {
                TextView textView = new TextView(activity);
                Spanned spanned = Html.fromHtml(str);
                if (str.contains(DOWNLOAD_URL)) {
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
                textView.setPadding(0, 0, 0, (int) ((16.0f * f) + 0.5f));
                linearLayout2.addView(textView, new LinearLayout.LayoutParams(-1, -2));
            }

            Button button = new Button(activity);
            button.setText("Скачать приложение");
            button.setContentDescription("Проверяет обновление и скачивает последнюю версию APK с более быстрого источника");
            button.setAllCaps(false);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    WamUpdater.downloadNow(activity);
                }
            });
            linearLayout2.addView(button, new LinearLayout.LayoutParams(-1, -2));

            Button buttonSupport = new Button(activity);
            buttonSupport.setText("Открыть поддержку");
            buttonSupport.setContentDescription("Открывает раздел поддержки с контактами разработчика");
            buttonSupport.setAllCaps(false);
            buttonSupport.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    WamSupport.show(activity);
                }
            });
            linearLayout2.addView(buttonSupport, new LinearLayout.LayoutParams(-1, -2));

            return linearLayout2;
        } catch (Throwable th) {
            return null;
        }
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
