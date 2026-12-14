package com.noillicedert.bus_unofficial_client;

import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Установка скачанного APK.
 *
 * Основной путь — PackageInstaller: системный установщик открывается сразу,
 * без файлового менеджера и без «найдите файл в Загрузках». Если системный
 * установщик недоступен, остаётся старый запасной путь через Downloads.
 */
public final class WamInstaller {
    static final String ACTION_INSTALL_RESULT = "com.noillicedert.bus_unofficial_client.INSTALL_RESULT";
    private static final String FILE_NAME = "bus-update.apk";
    private static final String MIME = "application/vnd.android.package-archive";
    private static final String PAGE =
            "https://gitflic.ru/project/lastuhin/prognoz-transporta-releases/blob/raw?branch=main&file=bus-update.apk";
    private static final String PENDING = "pending_install_apk";
    private static final String PREFS = "wam_updater";

    private WamInstaller() {
    }

    public static void install(Context context, final File file) {
        final Context applicationContext = context.getApplicationContext();
        boolean allowed = Build.VERSION.SDK_INT < 26 || Api26.allowed(applicationContext);
        if (!allowed) {
            prefs(applicationContext).edit().putString(PENDING, file.getAbsolutePath()).apply();
            toast(applicationContext, "Разрешите установку обновления из этого приложения");
            Api26.openSettings(applicationContext);
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean started = false;
                try {
                    started = installWithPackageInstaller(applicationContext, file);
                } catch (Throwable ignored) {
                }
                if (started) {
                    return;
                }
                if (Build.VERSION.SDK_INT >= 29) {
                    try {
                        Uri published = Api29.publish(applicationContext, file);
                        if (published != null) {
                            toast(applicationContext, "Открываю установщик");
                            openFile(applicationContext, published);
                            return;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                openPage(applicationContext);
            }
        }, "wam-install").start();
    }

    /**
     * Создаёт сессию PackageInstaller и сразу показывает системный экран
     * подтверждения обновления. Никакого файлового менеджера.
     */
    private static boolean installWithPackageInstaller(Context context, File file) throws Exception {
        PackageInstaller installer = context.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(context.getPackageName());
        params.setSize(file.length());
        params.setOriginatingUri(Uri.parse(PAGE));
        int sessionId = installer.createSession(params);
        PackageInstaller.Session session = installer.openSession(sessionId);
        try {
            InputStream input = new FileInputStream(file);
            OutputStream output = session.openWrite("bus-update.apk", 0L, file.length());
            try {
                byte[] buffer = new byte[65536];
                int read;
                while ((read = input.read(buffer)) > 0) {
                    output.write(buffer, 0, read);
                }
                output.flush();
                session.fsync(output);
            } finally {
                output.close();
                input.close();
            }
            Intent result = new Intent(context, WamInstallReceiver.class)
                    .setAction(ACTION_INSTALL_RESULT);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) {
                // Системный установщик дописывает в результат статус и Intent
                // подтверждения, поэтому на Android 12+ PendingIntent должен
                // быть изменяемым.
                flags |= PendingIntent.FLAG_MUTABLE;
            }
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context, sessionId, result, flags);
            session.commit(pendingIntent.getIntentSender());
            return true;
        } finally {
            try {
                session.close();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void resume(Context context) {
        Context applicationContext = context.getApplicationContext();
        try {
            SharedPreferences preferences = prefs(applicationContext);
            String path = preferences.getString(PENDING, "");
            if (path == null || path.length() == 0) {
                return;
            }
            File file = new File(path);
            if (!file.exists() || file.length() == 0) {
                preferences.edit().remove(PENDING).apply();
                return;
            }
            if (Build.VERSION.SDK_INT >= 26 && !Api26.allowed(applicationContext)) {
                toast(applicationContext, "Установка не разрешена. Разрешите установку из этого приложения и повторите проверку");
                return;
            }
            preferences.edit().remove(PENDING).apply();
            install(applicationContext, file);
        } catch (Throwable ignored) {
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, 0);
    }

    /* Запасной путь для устройств, где PackageInstaller почему-то не сработал. */

    static void openDownloads(Context context) {
        Intent intent = new Intent("android.intent.action.VIEW_DOWNLOADS");
        intent.addFlags(268435456);
        tryOpen(context, intent, new String[]{"com.sec.android.app.myfiles", "com.google.android.apps.nbu.files", "com.android.documentsui", "com.google.android.documentsui", "com.android.providers.downloads.ui", "com.android.providers.downloads"}, 0);
    }

    static void openFile(Context context, Uri uri) {
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.addFlags(268435456);
        intent.addFlags(1);
        intent.setDataAndType(uri, MIME);
        tryOpen(context, intent, new String[]{"com.sec.android.app.myfiles", "com.google.android.apps.nbu.files", "com.android.documentsui", "com.google.android.documentsui", "com.mi.android.globalFileexplorer", "com.android.fileexplorer", "com.huawei.hidisk", "com.coloros.filemanager", "com.oneplus.filemanager"}, 0);
    }

    static void tryOpen(Context context, Intent intent, String[] strArr, int i) {
        if (i < strArr.length) {
            intent.setPackage(strArr[i]);
            new Handler(Looper.getMainLooper()).post(new Open(context, intent, strArr, i));
            return;
        }
        intent.setPackage(null);
        if (intent.getData() != null) {
            openDownloads(context);
        } else {
            launch(context, intent);
        }
    }

    private static final class Open implements Runnable {
        final Context context;
        final Intent intent;
        final String[] packages;
        final int index;

        Open(Context context, Intent intent, String[] packages, int index) {
            this.context = context;
            this.intent = intent;
            this.packages = packages;
            this.index = index;
        }

        @Override
        public void run() {
            try {
                this.context.startActivity(this.intent);
            } catch (Exception e) {
                WamInstaller.tryOpen(this.context, this.intent, this.packages, this.index + 1);
            }
        }
    }

    static void openPage(Context context) {
        try {
            Intent intent = new Intent("android.intent.action.VIEW");
            intent.setData(Uri.parse(PAGE));
            intent.addFlags(268435456);
            launch(context, intent);
        } catch (Throwable th) {
        }
    }

    static void launch(final Context context, final Intent intent) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    context.startActivity(intent);
                } catch (Throwable th) {
                }
            }
        });
    }

    static void toast(final Context context, final String str) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(context, str, 1).show();
                } catch (Throwable th) {
                }
            }
        });
    }

    private static final class Api29 {
        private Api29() {
        }

        static Uri publish(Context context, File file) throws Exception {
            cleanup(context);
            ContentValues contentValues = new ContentValues();
            contentValues.put("_display_name", WamInstaller.FILE_NAME);
            contentValues.put("mime_type", WamInstaller.MIME);
            contentValues.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
            contentValues.put("is_pending", (Integer) 0);
            Uri insert = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
            if (insert == null) {
                return null;
            }
            try (FileInputStream fileInputStream = new FileInputStream(file)) {
                OutputStream outputStream = context.getContentResolver().openOutputStream(insert);
                if (outputStream == null) {
                    return null;
                }
                try {
                    byte[] bArr = new byte[65536];
                    int read;
                    while ((read = fileInputStream.read(bArr)) > 0) {
                        outputStream.write(bArr, 0, read);
                    }
                    outputStream.flush();
                } finally {
                    try {
                        outputStream.close();
                    } catch (Throwable th) {
                    }
                }
            } catch (Throwable th) {
                return null;
            }
            ContentValues contentValues2 = new ContentValues();
            contentValues2.put("is_pending", (Integer) 0);
            context.getContentResolver().update(insert, contentValues2, null, null);
            return insert;
        }

        private static void cleanup(Context context) {
            try {
                context.getContentResolver().delete(MediaStore.Downloads.EXTERNAL_CONTENT_URI, "_display_name LIKE ?", new String[]{"bus-update%"});
            } catch (Throwable th) {
            }
        }
    }

    static final class Api26 {
        private Api26() {
        }

        static boolean allowed(Context context) {
            try {
                return context.getPackageManager().canRequestPackageInstalls();
            } catch (Throwable th) {
                return false;
            }
        }

        static void openSettings(Context context) {
            try {
                Intent intent = new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES", Uri.parse("package:" + context.getPackageName()));
                intent.addFlags(268435456);
                WamInstaller.launch(context, intent);
            } catch (Throwable th) {
            }
        }
    }
}
