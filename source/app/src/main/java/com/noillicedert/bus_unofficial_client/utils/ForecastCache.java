package com.noillicedert.bus_unofficial_client.utils;

import android.content.Context;
import android.util.Log;

import com.noillicedert.bus_unofficial_client.entities.StopId;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Последний успешный прогноз по остановке.
 *
 * Нужен, когда нет сети: приложение показывает сохранённые данные и честно
 * сообщает, на какое время они были получены. Кэш лежит в приватной папке
 * приложения и разбит по городам, чтобы одинаковые id остановок не смешались.
 */
public final class ForecastCache {

    private static final String DIR = "forecast_cache";
    private static final String TAG = "ForecastCache";

    private ForecastCache() {
    }

    public static void save(Context context, String cityId, StopId stopId, String body) {
        if (context == null || cityId == null || stopId == null || body == null) {
            return;
        }
        File target = file(context, cityId, stopId);
        if (target == null) {
            return;
        }
        File tmp = new File(target.getAbsolutePath() + ".tmp");
        try {
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            JSONObject wrapper = new JSONObject();
            wrapper.put("savedAt", System.currentTimeMillis());
            wrapper.put("body", body);
            FileOutputStream output = new FileOutputStream(tmp);
            try {
                output.write(wrapper.toString().getBytes(StandardCharsets.UTF_8));
                output.flush();
            } finally {
                output.close();
            }
            if (!tmp.renameTo(target)) {
                // На некоторых файловых системах rename поверх существующего
                // файла не работает. В этом случае заменяем файл вручную.
                if (target.exists()) {
                    target.delete();
                }
                if (!tmp.renameTo(target)) {
                    tmp.delete();
                }
            }
        } catch (Throwable error) {
            Log.e(TAG, "save failed " + target.getAbsolutePath(), error);
            tmp.delete();
        }
    }

    public static Entry load(Context context, String cityId, StopId stopId) {
        if (context == null || cityId == null || stopId == null) {
            return null;
        }
        File source = file(context, cityId, stopId);
        if (source == null || !source.exists()) {
            return null;
        }
        try {
            FileInputStream input = new FileInputStream(source);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            try {
                while ((read = input.read(buffer)) > 0) {
                    output.write(buffer, 0, read);
                }
            } finally {
                input.close();
            }
            JSONObject wrapper = new JSONObject(new String(output.toByteArray(), StandardCharsets.UTF_8));
            String body = wrapper.optString("body", "");
            long savedAt = wrapper.optLong("savedAt", 0L);
            if (body.length() > 0 && savedAt > 0L) {
                return new Entry(body, savedAt);
            }
        } catch (Throwable error) {
            Log.e(TAG, "load failed " + source.getAbsolutePath(), error);
        }
        return null;
    }

    private static File file(Context context, String cityId, StopId stopId) {
        try {
            File directory = new File(context.getFilesDir(), DIR);
            String name = cityId + "_" + stopId.getType() + "_" + stopId.getId();
            name = name.replaceAll("[^A-Za-z0-9_.-]", "_");
            return new File(directory, name + ".json");
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static final class Entry {
        public final String body;
        public final long savedAt;

        public Entry(String body, long savedAt) {
            this.body = body;
            this.savedAt = savedAt;
        }
    }
}
