package com.noillicedert.bus_unofficial_client;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
/* loaded from: classes.dex */
public final class WamDebug {
    public static final String TAG = "WAM";

    /* loaded from: classes.dex */
    public static final class ToastTask implements Runnable {
        private final Context ctx;
        private final String msg;

        public ToastTask(Context context, String str) {
            this.ctx = context;
            this.msg = str;
        }

        @Override // java.lang.Runnable
        public void run() {
            try {
                Toast.makeText(this.ctx, this.msg, 1).show();
            } catch (Throwable unused) {
            }
        }
    }

    private WamDebug() {
    }

    public static void copy(Context context, String str) {
        if (context == null || str == null) {
            return;
        }
        try {
            ClipboardManager clipboardManager = (ClipboardManager) context.getSystemService("clipboard");
            if (clipboardManager != null) {
                clipboardManager.setPrimaryClip(ClipData.newPlainText("Ошибка Bus", str));
            }
        } catch (Throwable unused) {
        }
    }

    public static String describe(Throwable th) {
        if (th == null) {
            return "null throwable";
        }
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(th.getClass().getSimpleName());
            sb.append(": ");
            sb.append(th.getMessage());
            StackTraceElement[] stackTrace = th.getStackTrace();
            if (stackTrace != null) {
                int length = stackTrace.length;
                for (int i = 0; i < length && i < 3; i++) {
                    sb.append(" @ ");
                    StackTraceElement stackTraceElement = stackTrace[i];
                    sb.append(stackTraceElement.getMethodName());
                    sb.append(":");
                    sb.append(stackTraceElement.getLineNumber());
                }
            }
            String sb2 = sb.toString();
            return sb2.length() > 500 ? sb2.substring(0, 500) : sb2;
        } catch (Throwable unused) {
            return "unprintable throwable";
        }
    }

    public static void install(Context context) {
        try {
            Thread.setDefaultUncaughtExceptionHandler(new WamCrashHandler(context, Thread.getDefaultUncaughtExceptionHandler()));
        } catch (Throwable unused) {
        }
    }

    public static void toast(Context context, String str) {
        if (context == null) {
            return;
        }
        if (str == null) {
            str = "(no message)";
        }
        copy(context, str);
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper != null) {
                new Handler(mainLooper).post(new ToastTask(context, str));
            }
        } catch (Throwable unused) {
        }
    }
}
