package com.blotunga.bote.android;

import android.app.Application;
import android.content.Context;
import android.support.multidex.*;

import org.acra.ACRA;
import org.acra.ReportingInteractionMode;
import org.acra.annotation.ReportsCrashes;

//This is for ACRA
@ReportsCrashes(mailTo = "boteandroid@gmail.com",
           forceCloseDialogAfterToast = true,
           mode = ReportingInteractionMode.TOAST,
           resToastText = R.string.crash_toast_text,
           reportSenderFactoryClasses = {com.blotunga.bote.android.BotEReportSender.class, org.acra.sender.DefaultReportSenderFactory.class})
public class BotEApp extends Application {
    @Override
    public void onCreate() {
        ACRA.init(this);
        super.onCreate();
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }
}
