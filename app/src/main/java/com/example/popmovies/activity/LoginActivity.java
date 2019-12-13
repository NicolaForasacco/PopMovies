package com.example.popmovies.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.textclassifier.TextLinks;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.popmovies.R;
import com.example.popmovies.model.GoogleUserItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.GoogleLogin;
import com.example.popmovies.utils.SSL;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import org.json.JSONObject;

import java.io.InputStream;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.CookieStore;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.util.HashMap;
import java.util.Map;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {
    private GoogleLogin googleLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        googleLogin = new GoogleLogin(this);

        findViewById(R.id.sign_in_button).setOnClickListener(this);
        findViewById(R.id.logout).setOnClickListener(this);
        findViewById(R.id.delete).setOnClickListener(this);
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Controlla se è già loggato
        GoogleUserItem googleUser = googleLogin.getLogged();
        boolean logged = googleUser != null;

        findViewById(R.id.logout).setVisibility(logged ? View.VISIBLE : View.INVISIBLE);
        findViewById(R.id.delete).setVisibility(logged ? View.VISIBLE : View.INVISIBLE);

        if (logged) {
            test(googleUser);
            // startActivity(new Intent(this, MainActivity.class));
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.sign_in_button:
                googleLogin.login();
                break;
            case R.id.logout:
                logout();
                break;
            case R.id.delete:
                revokeAccess();
                break;
        }
    }

    private void logout() {
        googleLogin.logout().addOnCompleteListener(this, new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                findViewById(R.id.logout).setVisibility(View.INVISIBLE);
                findViewById(R.id.delete).setVisibility(View.INVISIBLE);
            }
        });
    }

    private void revokeAccess() {
        googleLogin.delete().addOnCompleteListener(this, new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                // Delete the user info from the server
                findViewById(R.id.logout).setVisibility(View.INVISIBLE);
                findViewById(R.id.delete).setVisibility(View.INVISIBLE);
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == googleLogin.REQUEST_CODE) {
            try {
                GoogleUserItem googleUser = googleLogin.getLoggedFromIntent(data);
                // Loggato!
                handleSignInResult(googleUser);
            } catch (ApiException e) {
                e.printStackTrace();
                // Non loggato
                Toast toast = Toast.makeText(getApplicationContext(), "Errore", Toast.LENGTH_SHORT);
                toast.show();
            }
        }
    }

    private void handleSignInResult(GoogleUserItem user) {
        findViewById(R.id.logout).setVisibility(View.VISIBLE);
        findViewById(R.id.delete).setVisibility(View.VISIBLE);

        googleLogin.authWithServer(user);

        // startActivity(new Intent(this, MainActivity.class));
        test(user);
    }

    private void test(final UserItem user) {
        RequestQueue requestQueue = Volley.newRequestQueue(this, new HurlStack(null, SSL.getSocketFactory(this)));
        String url = "https://localhost:8000/movies/tt2278388";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d("volley", response.toString());
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Log.d("volley", error.getMessage());
                int i = 0;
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

        requestQueue.add(request);
    }
}
