package com.blotunga.bote.android;

import android.app.AlarmManager;
import android.app.Application;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.support.multidex.*;

import org.acra.ACRA;
import org.acra.ACRAConfiguration;
import org.acra.ReportingInteractionMode;
import org.acra.annotation.ReportsCrashes;
import org.acra.collector.CrashReportData;
import org.acra.sender.ReportSender;
import org.acra.sender.ReportSenderException;

// This is for ACRA
@ReportsCrashes(mailTo = "boteandroid@gmail.com",
                forceCloseDialogAfterToast = true,
                mode = ReportingInteractionMode.TOAST,
                resToastText = R.string.crash_toast_text)
public class BotEApp extends Application {
    class BotEReportSender implements ReportSender {
        @Override
        public void send(Context context, CrashReportData errorContent) throws ReportSenderException {
            Intent me = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());

            PendingIntent pi = PendingIntent.getActivity(context, 0, me, Intent.FLAG_ACTIVITY_NEW_TASK);

            AlarmManager mgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            mgr.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 2000, pi);
            Log.d("CrashReportSender", "-->> set to Restart Application after 2 sec...");
        }
    }

    @Override
    public void onCreate() {
        ACRA.init(this);
        ACRA.getErrorReporter().addReportSender(new BotEReportSender());
        super.onCreate();
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }
}
