package com.blotunga.bote;

public interface GoogleApiIntegration {
    public void signIn();
    public void signOut(); //explicite is false by default
    public void signOut(boolean explicite);
    public boolean isConnected();
}
