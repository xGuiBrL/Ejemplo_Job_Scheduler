package com.example.ejemplo_job_scheduler;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int JOB_ID_DEMO = 1001;

    private TextView tvStatus;
    private JobScheduler jobScheduler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        tvStatus = findViewById(R.id.tvStatus);

        jobScheduler = (JobScheduler) getSystemService(Context.JOB_SCHEDULER_SERVICE);

        Button btnSchedule = findViewById(R.id.btnSchedule);
        Button btnCancel   = findViewById(R.id.btnCancel);

        btnSchedule.setOnClickListener(v -> scheduleDemoJob());
        btnCancel.setOnClickListener(v -> cancelJob());
    }

    private void scheduleDemoJob() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ComponentName componentName = new ComponentName(this, MyJobService.class);
            JobInfo.Builder builder = new JobInfo.Builder(JOB_ID_DEMO, componentName);

            builder.setMinimumLatency(1_000L);      // al menos 1 segundo
            builder.setOverrideDeadline(5_000L);    // como máximo 5 segundos

            // Restricciones
            // builder.setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED); // Solo Wi-Fi
            // builder.setRequiresCharging(true);                              // Solo si está cargando
            // builder.setRequiresDeviceIdle(true);                            // Solo en reposo

            // Sobrevivencia a reinicios
            // builder.setPersisted(true);  // Requiere RECEIVE_BOOT_COMPLETED y lógica adicional

            int result = jobScheduler.schedule(builder.build());
            if (result == JobScheduler.RESULT_SUCCESS) {
                tvStatus.setText("Estado: Job programado (id=" + JOB_ID_DEMO + ")");
            } else {
                tvStatus.setText("Estado: Falló al programar el Job");
            }
        } else {
            tvStatus.setText("Estado: JobScheduler requiere Android 5.0+");
        }
    }

    private void cancelJob() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            jobScheduler.cancel(JOB_ID_DEMO);
            tvStatus.setText("Estado: Job cancelado");
        }
    }
}