package com.blotunga.bote.android;

import com.blotunga.bote.GoogleApiIntegration;
import com.google.android.gms.common.api.GoogleApiClient;

public class AndroidGoogleApiIntegrator implements GoogleApiIntegration {
    private GoogleApiClient mGoogleApiClient;
    private boolean mSignInClicked = false;

    public AndroidGoogleApiIntegrator(GoogleApiClient client) {
        this.mGoogleApiClient = client;
    }

    @Override
    public void signIn() {
        mGoogleApiClient.connect();
        mSignInClicked = true;
    }

    @Override
    public void signOut() {
        mGoogleApiClient.disconnect();
    }

    public boolean isSignInClicked() {
        return mSignInClicked;
    }

    public void setSignInClicked(boolean val) {
        mSignInClicked = val;
    }
}
