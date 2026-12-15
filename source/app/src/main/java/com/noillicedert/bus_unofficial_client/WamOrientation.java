package com.noillicedert.bus_unofficial_client;

import android.app.Activity;
import android.app.Application;
import android.content.pm.ActivityInfo;
import android.os.Bundle;

/**
 * Единственное правило ориентации для всех экранов приложения:
 * следовать системной настройке пользователя (автоповорот / блокировка).
 * Своей независимой автоповороты у приложения нет.
 */
public final class WamOrientation {
    private WamOrientation() {
    }

    public static void install(Application application) {
        if (application == null) {
            return;
        }
        try {
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle bundle) {
                    if (activity == null) {
                        return;
                    }
                    try {
                        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER);
                    } catch (Throwable ignored) {
                    }
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityResumed(Activity activity) {
                }

                @Override
                public void onActivityPaused(Activity activity) {
                }

                @Override
                public void onActivityStopped(Activity activity) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle bundle) {
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                }
            });
        } catch (Throwable ignored) {
        }
    }
}
