package com.noillicedert.bus_unofficial_client;

import android.app.job.JobParameters;
import android.app.job.JobService;

/** Фоновая задача ежедневного обновления маршрутов. */
public class WamRoutesJobService extends JobService {

    @Override
    public boolean onStartJob(final JobParameters params) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    WamRoutesUpdater.update(WamRoutesJobService.this);
                } finally {
                    jobFinished(params, false);
                }
            }
        }, "wam-routes-update").start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }
}
