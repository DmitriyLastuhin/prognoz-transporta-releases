package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.widget.Toast;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import org.json.JSONObject;
/* loaded from: classes.dex */
public final class WamUpdater {
    public static final String ACTION_RESULT = "com.noillicedert.bus_unofficial_client.UPDATE_RESULT";
    private static final long DAY_MS = 86400000;
    private static final String MANIFEST_URL =
            "https://gitflic.ru/project/lastuhin/prognoz-transporta-releases/blob/raw?branch=main&file=version.json";
    private static final String PREFS = "wam_updater";
    private static final String RELEASES_PAGE =
            "https://gitflic.ru/project/lastuhin/prognoz-transporta-releases/blob/raw?branch=main&file=bus-update.apk";
    private static final long RETRY_MS = 259200000;
    private static final int PROBE_BYTES = 65536;
    private static WeakReference<View> anchor;
    public static String lastFile;
    private static volatile boolean running;
    private static WeakReference<Activity> visible;

    public static void announce(String str) {
        Activity activity;
        Window window;
        View decorView;
        View view;
        try {
            WeakReference<View> weakReference = anchor;
            if (weakReference != null && (view = weakReference.get()) != null && !view.isShown()) {
                view.announceForAccessibility(str);
                return;
            }
            WeakReference<Activity> weakReference2 = visible;
            if (weakReference2 == null || (activity = weakReference2.get()) == null || (window = activity.getWindow()) == null || (decorView = window.getDecorView()) == null) {
                return;
            }
            decorView.announceForAccessibility(str);
        } catch (Throwable th) {
        }
    }

    private static void launchApp(Context context) {
        try {
            Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (launchIntentForPackage != null) {
                launchIntentForPackage.addFlags(268435456);
                context.startActivity(launchIntentForPackage);
            }
        } catch (Throwable th) {
        }
    }

    public static void setAnchor(View view) {
        anchor = new WeakReference<>(view);
    }

    public static void stampChecked(Context context) {
        try {
            prefs(context).edit().putLong("last_check", System.currentTimeMillis()).apply();
        } catch (Throwable th) {
        }
    }

    private WamUpdater() {
    }

    public static void onResume(Activity activity) {
        visible = new WeakReference<>(activity);
        WamPackageReplacedReceiver.cancelOpenNotification(activity);
        WamInstaller.resume(activity);
        resumePending(activity);
        maybeDaily(activity);
    }

    public static void onPause(Activity activity) {
        if ((visible == null ? null : visible.get()) == activity) {
            visible = new WeakReference<>(null);
        }
    }

    public static void checkNow(Activity activity) {
        visible = new WeakReference<>(activity);
        start(activity.getApplicationContext(), true);
    }

    /**
     * Скачать последнюю версию принудительно, даже если она уже установлена:
     * это кнопка «Скачать приложение» в справке. Источник всё так же выбирается
     * по скорости.
     */
    public static void downloadNow(Activity activity) {
        visible = new WeakReference<>(activity);
        start(activity.getApplicationContext(), true, true);
    }

    private static void maybeDaily(Activity activity) {
        try {
            Context applicationContext = activity.getApplicationContext();
            if (System.currentTimeMillis() - prefs(applicationContext).getLong("last_check", 0L) < DAY_MS) {
                return;
            }
            start(applicationContext, false);
        } catch (Throwable th) {
        }
    }

    private static void start(Context context, boolean z) {
        start(context, z, false);
    }

    private static void start(Context context, boolean z, boolean force) {
        synchronized (WamUpdater.class) {
            if (running) {
                if (z) {
                    toast(context, "Проверка обновлений уже идёт");
                }
                return;
            }
            running = true;
            Thread thread = new Thread(new Worker(context, z, force), "wam-update");
            thread.setDaemon(true);
            thread.start();
        }
    }

    private static void resumePending(Activity activity) {
        try {
            SharedPreferences prefs = prefs(activity.getApplicationContext());
            String string = prefs.getString("pending_apk", "");
            if (string.length() == 0) {
                return;
            }
            new File(string).delete();
            prefs.edit().remove("pending_apk").apply();
        } catch (Throwable th) {
        }
    }

    private static boolean isNewer(Context context, File file) {
        try {
            PackageManager packageManager = context.getPackageManager();
            PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(file.getAbsolutePath(), 64);
            PackageInfo packageInfo = packageManager.getPackageInfo(context.getPackageName(), 64);
            if (packageArchiveInfo != null && packageArchiveInfo.versionCode > packageInfo.versionCode) {
                if (sameSignature(packageArchiveInfo, packageInfo)) {
                    return true;
                }
            }
            return false;
        } catch (Throwable th) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void install(Activity activity, File file) {
        Context applicationContext = activity.getApplicationContext();
        toast(applicationContext, "Открываю скачивание обновления…");
        Intent intent = new Intent("android.intent.action.VIEW", Uri.parse(RELEASES_PAGE));
        intent.addFlags(268435456);
        applicationContext.startActivity(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void postInstall(final File file) {
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.noillicedert.bus_unofficial_client.WamUpdater.1
            @Override // java.lang.Runnable
            public void run() {
                Activity activity = WamUpdater.visible == null ? null : (Activity) WamUpdater.visible.get();
                if (activity != null && !activity.isFinishing()) {
                    WamUpdater.install(activity, file);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class Worker implements Runnable {
        private final Context ctx;
        private final boolean manual;
        private final boolean forceDownload;

        Worker(Context context, boolean z) {
            this(context, z, false);
        }

        Worker(Context context, boolean z, boolean force) {
            this.ctx = context;
            this.manual = z;
            this.forceDownload = force;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                work();
                synchronized (WamUpdater.class) {
                    WamUpdater.running = false;
                }
            } catch (Throwable th) {
                try {
                    if (this.manual) {
                        WamUpdater.toast(this.ctx, "Не удалось проверить обновления");
                    }
                    synchronized (WamUpdater.class) {
                        WamUpdater.running = false;
                    }
                } catch (Throwable th2) {
                    synchronized (WamUpdater.class) {
                        WamUpdater.running = false;
                        throw th2;
                    }
                }
            }
        }

        private void work() throws Exception {
            SharedPreferences prefs = WamUpdater.prefs(this.ctx);
            if (this.manual) {
                WamUpdater.toast(this.ctx, "Проверяю обновления…");
            }
            JSONObject manifest = new JSONObject(WamUpdater.httpGet(WamUpdater.MANIFEST_URL));
            String optString = manifest.optString("sha256", "");
            String optString2 = manifest.optString("apk", "");
            int remoteVersionCode = manifest.optInt("versionCode", 0);
            WamUpdater.lastFile = optString2;
            if (optString.length() == 0 || optString2.length() == 0) {
                throw new Exception("нет данных о файле");
            }
            PackageInfo currentPackage = this.ctx.getPackageManager()
                    .getPackageInfo(this.ctx.getPackageName(), 64);
            if (!this.forceDownload && remoteVersionCode > 0 && remoteVersionCode <= currentPackage.versionCode) {
                if (this.manual) {
                    WamUpdater.toast(this.ctx, "Обновлений нет");
                }
                WamUpdater.stampChecked(this.ctx);
                return;
            }
            String sha256 = WamUpdater.sha256(this.ctx.getPackageCodePath());
            long currentTimeMillis = System.currentTimeMillis();
            if (!this.forceDownload && optString.equalsIgnoreCase(sha256)) {
                prefs.edit().putString("last_sha", optString).putLong("last_sha_at", currentTimeMillis).apply();
                if (this.manual) {
                    WamUpdater.toast(this.ctx, "Обновлений нет");
                }
                WamUpdater.stampChecked(this.ctx);
            } else if (!this.manual && optString.equals(prefs.getString("last_sha", "")) && currentTimeMillis - prefs.getLong("last_sha_at", 0L) < WamUpdater.RETRY_MS) {
                WamUpdater.stampChecked(this.ctx);
            } else {
                if (this.manual) {
                    WamUpdater.toast(this.ctx, "Скачиваю обновление…");
                }
                File file = new File(this.ctx.getCacheDir(), "wam-update.apk");
                String yandexUrl = null;
                String yandexPublic = manifest.optString("yandex_public", "");
                String yandexPath = manifest.optString("yandex_path", "");
                if (yandexPublic.length() > 0 && yandexPath.length() > 0) {
                    try {
                        yandexUrl = WamUpdater.resolveYandex(yandexPublic, yandexPath);
                    } catch (Throwable ignored) {
                        yandexUrl = null;
                    }
                }
                String downloadUrl = WamUpdater.chooseFaster(optString2, yandexUrl);
                if (this.manual) {
                    WamUpdater.toast(this.ctx, downloadUrl.equals(optString2)
                            ? "Скачиваю с GitFlic…" : "Скачиваю с Яндекс Диска…");
                }
                String download = null;
                try {
                    download = WamUpdater.download(downloadUrl, file, true);
                } catch (Throwable ignored) {
                    file.delete();
                }
                if (download == null || !optString.equalsIgnoreCase(download)) {
                    String fallback = downloadUrl.equals(optString2) ? yandexUrl : optString2;
                    if (fallback != null && fallback.length() > 0) {
                        file.delete();
                        download = WamUpdater.download(fallback, file);
                    }
                }
                prefs.edit().putString("last_sha", optString).putLong("last_sha_at", currentTimeMillis).apply();
                if (download == null || !optString.equalsIgnoreCase(download)) {
                    file.delete();
                    throw new Exception("контрольная сумма не совпала");
                }
                PackageManager packageManager = this.ctx.getPackageManager();
                PackageInfo packageArchiveInfo = packageManager.getPackageArchiveInfo(file.getAbsolutePath(), 64);
                PackageInfo packageInfo = packageManager.getPackageInfo(this.ctx.getPackageName(), 64);
                if (packageArchiveInfo == null || !WamUpdater.sameSignature(packageArchiveInfo, packageInfo)) {
                    file.delete();
                    if (this.manual) {
                        WamUpdater.toast(this.ctx, "Обновление подписано другим ключом");
                    }
                    WamUpdater.stampChecked(this.ctx);
                } else if (this.forceDownload
                        ? packageArchiveInfo.versionCode < packageInfo.versionCode
                        : packageArchiveInfo.versionCode <= packageInfo.versionCode) {
                    file.delete();
                    if (this.manual) {
                        WamUpdater.toast(this.ctx, this.forceDownload
                                ? "Установленная версия новее" : "Обновлений нет");
                    }
                    WamUpdater.stampChecked(this.ctx);
                } else {
                    if (this.manual) {
                        WamInstaller.install(this.ctx, file);
                    } else {
                        WamUpdater.postInstall(file);
                    }
                    WamUpdater.stampChecked(this.ctx);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean sameSignature(PackageInfo packageInfo, PackageInfo packageInfo2) {
        Signature[] signatureArr = packageInfo.signatures;
        Signature[] signatureArr2 = packageInfo2.signatures;
        if (signatureArr == null || signatureArr2 == null || signatureArr.length == 0 || signatureArr2.length == 0) {
            return false;
        }
        return signatureArr[0].equals(signatureArr2[0]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String httpGet(String str) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        try {
            httpURLConnection.setConnectTimeout(20000);
            httpURLConnection.setReadTimeout(20000);
            httpURLConnection.setRequestProperty("User-Agent", "bus-updater");
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode != 200) {
                throw new Exception("HTTP " + responseCode);
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[8192];
            while (true) {
                int read = inputStream.read(bArr);
                if (read > 0) {
                    byteArrayOutputStream.write(bArr, 0, read);
                } else {
                    inputStream.close();
                    return new String(byteArrayOutputStream.toByteArray(), "UTF-8");
                }
            }
        } finally {
            httpURLConnection.disconnect();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String resolveYandex(String publicUrl, String path) throws Exception {
        String api = "https://cloud-api.yandex.net/v1/disk/public/resources/download"
                + "?public_key=" + Uri.encode(publicUrl)
                + "&path=" + Uri.encode(path);
        JSONObject json = new JSONObject(httpGet(api));
        String href = json.optString("href", "");
        if (href.length() == 0) {
            throw new Exception("Yandex: нет ссылки на скачивание");
        }
        return href;
    }

    private static String chooseFaster(String gitUrl, String yandexUrl) {
        if (yandexUrl == null || yandexUrl.length() == 0) {
            return gitUrl;
        }
        long yandexSpeed = probeSpeed(yandexUrl);
        long gitSpeed = probeSpeed(gitUrl);
        if (yandexSpeed > 0 && gitSpeed > 0) {
            return yandexSpeed > gitSpeed ? yandexUrl : gitUrl;
        }
        if (yandexSpeed > 0) {
            return yandexUrl;
        }
        return gitUrl;
    }

    private static long probeSpeed(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setRequestProperty("User-Agent", "bus-updater");
            connection.setRequestProperty("Range", "bytes=0-" + (PROBE_BYTES - 1));
            int responseCode = connection.getResponseCode();
            if (responseCode != 200 && responseCode != 206) {
                return -1L;
            }
            InputStream input = connection.getInputStream();
            byte[] buffer = new byte[32768];
            long total = 0L;
            long start = System.nanoTime();
            while (total < PROBE_BYTES) {
                int read = input.read(buffer, 0, (int) Math.min(buffer.length, PROBE_BYTES - total));
                if (read <= 0) {
                    break;
                }
                total += read;
            }
            long elapsed = System.nanoTime() - start;
            input.close();
            if (total < 32768L || elapsed <= 0L) {
                return -1L;
            }
            return total * 1000000000L / elapsed;
        } catch (Throwable ignored) {
            return -1L;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String download(String str, File file) throws Exception {
        return download(str, file, false);
    }

    private static String download(String str, File file, boolean abortSlow) throws Exception {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        try {
            httpURLConnection.setConnectTimeout(20000);
            httpURLConnection.setReadTimeout(60000);
            httpURLConnection.setRequestProperty("User-Agent", "bus-updater");
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode != 200) {
                throw new Exception("HTTP " + responseCode);
            }
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            BufferedInputStream bufferedInputStream = new BufferedInputStream(httpURLConnection.getInputStream());
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            byte[] bArr = new byte[65536];
            long total = 0L;
            long started = System.nanoTime();
            while (true) {
                int read = bufferedInputStream.read(bArr);
                if (read > 0) {
                    fileOutputStream.write(bArr, 0, read);
                    messageDigest.update(bArr, 0, read);
                    total += read;
                    if (abortSlow && total >= 524288L
                            && System.nanoTime() - started > 5000000000L) {
                        throw new Exception("источник оказался медленным");
                    }
                } else {
                    fileOutputStream.flush();
                    fileOutputStream.close();
                    bufferedInputStream.close();
                    return hex(messageDigest.digest());
                }
            }
        } finally {
            httpURLConnection.disconnect();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String sha256(String str) throws Exception {
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        FileInputStream fileInputStream = new FileInputStream(str);
        byte[] bArr = new byte[65536];
        while (true) {
            int read = fileInputStream.read(bArr);
            if (read > 0) {
                messageDigest.update(bArr, 0, read);
            } else {
                fileInputStream.close();
                return hex(messageDigest.digest());
            }
        }
    }

    private static String hex(byte[] bArr) {
        StringBuilder sb = new StringBuilder(bArr.length * 2);
        for (byte b : bArr) {
            int i = b & 255;
            if (i < 16) {
                sb.append('0');
            }
            sb.append(Integer.toHexString(i));
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void toast(final Context context, final String str) {
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.noillicedert.bus_unofficial_client.WamUpdater.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Toast.makeText(context, str, 1).show();
                    WamUpdater.announce(str);
                } catch (Throwable th) {
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, 0);
    }
}
