package com.noillicedert.bus_unofficial_client;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.util.Log;

/** Планирует ежедневное обновление маршрутов через JobScheduler. */
public final class WamRoutesScheduler {

    private static final int JOB_ID = 7301;
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final long FLEX_MS = 60L * 60L * 1000L;

    private WamRoutesScheduler() {
    }

    public static void schedule(Context context) {
        try {
            JobScheduler scheduler = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (scheduler == null) {
                return;
            }
            if (isScheduled(scheduler)) {
                return;
            }
            JobInfo.Builder builder = new JobInfo.Builder(
                    JOB_ID, new ComponentName(context, WamRoutesJobService.class))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPersisted(true);
            if (Build.VERSION.SDK_INT >= 24) {
                builder.setPeriodic(DAY_MS, FLEX_MS);
            } else {
                builder.setPeriodic(DAY_MS);
            }
            scheduler.schedule(builder.build());
        } catch (Throwable th) {
            Log.w("WamRoutesScheduler", "не удалось запланировать обновление", th);
        }
    }

    private static boolean isScheduled(JobScheduler scheduler) {
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                return scheduler.getPendingJob(JOB_ID) != null;
            }
            for (JobInfo info : scheduler.getAllPendingJobs()) {
                if (info.getId() == JOB_ID) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }
}
