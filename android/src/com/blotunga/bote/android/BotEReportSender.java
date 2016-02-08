package com.blotunga.bote.android;

import org.acra.collector.CrashReportData;
import org.acra.config.ACRAConfiguration;
import org.acra.sender.ReportSender;
import org.acra.sender.ReportSenderException;
import org.acra.sender.ReportSenderFactory;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BotEReportSender implements ReportSender, ReportSenderFactory {
    @Override
    public void send(Context context, CrashReportData errorContent) throws ReportSenderException {
        Intent me = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());

        PendingIntent pi = PendingIntent.getActivity(context, 0, me, Intent.FLAG_ACTIVITY_NEW_TASK);

        AlarmManager mgr = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        mgr.set(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 5000, pi);
        Log.e("CrashReportSender", "-->> set to Restart Application after 5 sec...");
    }

    @Override
    public ReportSender create(Context arg0, ACRAConfiguration arg1) {
        return new BotEReportSender();
    }
}
