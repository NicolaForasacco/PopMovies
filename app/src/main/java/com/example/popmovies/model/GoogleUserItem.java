package com.example.popmovies.model;

import com.google.android.gms.auth.api.signin.GoogleSignInAccount;

public class GoogleUserItem extends UserItem {

    private GoogleSignInAccount mGoogleSIA;
    private String[] mHeaderNames;
    private String[] mHeaderValues;

    public GoogleUserItem(int idUser, String name, String imageUrl, byte[] image, GoogleSignInAccount googleSIA) {
        super(idUser, name, imageUrl, image);
        mGoogleSIA = googleSIA;
    }

    @Override
    public int headersNumber() {
        return 1;
    }

    @Override
    public String getHeaderValue(int i) {
        return mGoogleSIA.getIdToken();
    }

    @Override
    public String getHeaderName(int i) {
        return "idtoken"; // TODO spostarlo in strings.xml?
    }
}
