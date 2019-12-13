package com.example.popmovies.utils;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.popmovies.R;
import com.example.popmovies.model.GoogleUserItem;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

import java.util.HashMap;
import java.util.Map;

public class GoogleLogin {

    private GoogleSignInClient mGoogleSignInClient; // Oggetto per utilizzare le API di Google per il login
    private Activity mActivity; // Necessaria all'API
    private final String TAG = "GoogleLogin";

    public final int REQUEST_CODE = 9001; // Codice per l'Intent

    public GoogleLogin(Activity activity) {
        // Configuro il login con Google per avere informazioni di base e l'indirizzo email
        GoogleSignInOptions googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestIdToken(activity.getString(R.string.server_client_id))
                .build();

        mActivity = activity;
        mGoogleSignInClient = GoogleSignIn.getClient(mActivity, googleSignInOptions);
    }

    public GoogleUserItem getLogged() {
        GoogleSignInAccount googleSIA = GoogleSignIn.getLastSignedInAccount(mActivity);

        if (googleSIA != null)
            return fromGSIA(googleSIA);
        else
            return null;
    }

    public void login() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        mActivity.startActivityForResult(signInIntent, REQUEST_CODE);
    }

    public Task<Void> logout() {
        return mGoogleSignInClient.signOut();
    }

    public Task<Void> delete() {
        return mGoogleSignInClient.revokeAccess();
    }

    public GoogleUserItem getLoggedFromIntent(Intent data) throws ApiException {
        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
        GoogleSignInAccount googleSIA = task.getResult(ApiException.class);
        return fromGSIA(googleSIA);
    }

    // Crea un GoogleUserItem a partire da un GoogleSignInAccount
    private GoogleUserItem fromGSIA(GoogleSignInAccount gsia) {
        // TODO o forse è meglio tirarlo su dal DB?
        String name = gsia.getDisplayName();
        String imageUrl = String.valueOf(gsia.getPhotoUrl());

        // TODO forse non ha senso farlo ora
        byte[] image = "".getBytes();
        // new DownloadImage(image).execute(imageUrl);

        // DEBUG
        Log.d(TAG, name);
        Log.d(TAG, gsia.getEmail());
        Log.d(TAG, gsia.getId());
        Log.d(TAG, imageUrl);
        Log.d(TAG, gsia.getIdToken());

        return new GoogleUserItem(-1, name, imageUrl, image, gsia);
    }

    public void authWithServer(final GoogleUserItem user) {
        RequestQueue requestQueue = Volley.newRequestQueue(mActivity, new HurlStack(null, SSL.getSocketFactory(mActivity)));
        String url = mActivity.getString(R.string.server) + mActivity.getString(R.string.google_sign_in_endpoint);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                // DEBUG
                Log.d("volley", response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("volley", error.getMessage());
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String,String> params = new HashMap<String, String>();
                for (int i = 0; i < user.headersNumber(); i++)
                    params.put(user.getHeaderName(i), user.getHeaderValue(i));
                return params;
            }
        };

        requestQueue.add(stringRequest);
    }
}
