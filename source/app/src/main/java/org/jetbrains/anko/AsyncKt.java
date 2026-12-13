package org.jetbrains.anko;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;

/**
 * Замена функций Anko doAsync/uiThread.
 *
 * Библиотека Anko больше не публикуется, а приложению нужны только две вещи:
 * выполнить блок в фоновом потоке и вернуться в главный поток.
 */
public final class AsyncKt {

    private static final String TAG = "WamAsync";

    private static final ExecutorService POOL = Executors.newCachedThreadPool();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private AsyncKt() {
    }

    public static <T> void doAsync$default(
            final T receiver,
            final Function1<? super Throwable, Unit> exceptionHandler,
            final Function1<? super AnkoAsyncContext<T>, Unit> task,
            int mask,
            Object marker) {
        POOL.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    task.invoke(new AnkoAsyncContext<>(receiver));
                } catch (Throwable error) {
                    Log.e(TAG, "doAsync: задача завершилась ошибкой", error);
                    if (exceptionHandler != null) {
                        try {
                            exceptionHandler.invoke(error);
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        });
    }

    public static <T> void uiThread(
            final AnkoAsyncContext<T> context,
            final Function1<? super T, Unit> block) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    block.invoke(context.getRef());
                } catch (Throwable error) {
                    Log.e(TAG, "uiThread: ошибка в главном потоке", error);
                }
            }
        });
    }
}
