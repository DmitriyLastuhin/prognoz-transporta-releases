package com.noillicedert.bus_unofficial_client;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.util.Log;
import com.noillicedert.bus_unofficial_client.WamDebug;
import java.lang.Thread;
/* loaded from: classes.dex */
public final class WamCrashHandler implements Thread.UncaughtExceptionHandler {
    private final Context ctx;
    private final Thread.UncaughtExceptionHandler prev;

    public WamCrashHandler(Context context, Thread.UncaughtExceptionHandler uncaughtExceptionHandler) {
        this.ctx = context;
        this.prev = uncaughtExceptionHandler;
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public void uncaughtException(Thread thread, Throwable th) {
        try {
            String str = "Сбой: " + WamDebug.describe(th);
            Log.e(WamDebug.TAG, str);
            WamDebug.copy(this.ctx, str);
            Context context = this.ctx;
            HandlerThread handlerThread = new HandlerThread("wam-toast");
            handlerThread.start();
            Looper looper = handlerThread.getLooper();
            if (looper != null) {
                new Handler(looper).post(new WamDebug.ToastTask(context, str));
            }
            Thread.sleep(4000L);
        } catch (Throwable unused) {
        }
        Thread.UncaughtExceptionHandler uncaughtExceptionHandler = this.prev;
        if (uncaughtExceptionHandler != null) {
            uncaughtExceptionHandler.uncaughtException(thread, th);
        }
    }
}
