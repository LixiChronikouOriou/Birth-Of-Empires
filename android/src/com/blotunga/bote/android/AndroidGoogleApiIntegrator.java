package com.blotunga.bote.android;

import com.blotunga.bote.GoogleApiIntegration;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.games.Games;

public class AndroidGoogleApiIntegrator implements GoogleApiIntegration {
    private GoogleApiClient mGoogleApiClient;
    private boolean mInSignInFlow = false;
    private boolean mExplicitSignOut = false;
    
    public AndroidGoogleApiIntegrator(GoogleApiClient client) {
        this.mGoogleApiClient = client;
    }

    @Override
    public void signIn() {
        if(mGoogleApiClient != null && !mInSignInFlow)
            mGoogleApiClient.connect();
    }

    @Override
    public void signOut() {
        signOut(false);
    }

    @Override
    public void signOut(boolean explicite) {
        if (mGoogleApiClient != null && mGoogleApiClient.isConnected()) {
            mExplicitSignOut = true;
            Games.signOut(mGoogleApiClient);
            mGoogleApiClient.disconnect();
        }
    }

    public boolean isSignInFlow() {
        return mInSignInFlow;
    }

    public boolean isExplicitSignOut() {
        return mExplicitSignOut;
    }

    public void setInSignInFlow(boolean val) {
        mInSignInFlow = val;
    }

    @Override
    public boolean isConnected() {
        return mGoogleApiClient != null && mGoogleApiClient.isConnected();
    }
}
