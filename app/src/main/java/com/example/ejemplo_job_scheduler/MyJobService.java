package com.example.ejemplo_job_scheduler;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

public class MyJobService extends JobService {

    private static final String TAG = "MyJobService";
    private volatile boolean isCanceled = false;

    @Override
    public boolean onStartJob(JobParameters params) {
        Log.d(TAG, "onStartJob: iniciado (jobId=" + params.getJobId() + ")");
        showToast("Job iniciado (id=" + params.getJobId() + ")");

        // Simular trabajo en background
        new Thread(() -> {
            try {
                for (int i = 1; i <= 3; i++) {
                    if (isCanceled) {
                        Log.d(TAG, "Trabajo cancelado a mitad.");
                        showToast("Job cancelado");
                        jobFinished(params, /* needsReschedule = */ false);
                        return;
                    }
                    Log.d(TAG, "Procesando... paso " + i);
                    Thread.sleep(1000);
                }
                Log.d(TAG, "Trabajo completado");
                showToast("Job completado");
                jobFinished(params, /* needsReschedule = */ false);

            } catch (InterruptedException e) {
                Log.e(TAG, "Interrumpido", e);
                jobFinished(params, /* needsReschedule = */ true);
            }
        }).start();

        // true = hay trabajo asíncrono en curso
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        // El sistema decide detener el job (p.ej., condiciones cambiaron)
        Log.d(TAG, "onStopJob: detenido por el sistema");
        isCanceled = true;
        // true = reintentar más tarde si aún aplica
        return true;
    }

    private void showToast(String msg) {
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show()
        );
    }
}