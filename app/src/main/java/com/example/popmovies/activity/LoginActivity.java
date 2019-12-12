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
    private GoogleSignInClient mGoogleSignInClient;
    private final int REQUEST_CODE = 9001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Configuro il login con Google per avere informazioni di base e l'indirizzo email
        GoogleSignInOptions googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestIdToken(getString(R.string.server_client_id))
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, googleSignInOptions);

        findViewById(R.id.sign_in_button).setOnClickListener(this);
        findViewById(R.id.logout).setOnClickListener(this);
        findViewById(R.id.delete).setOnClickListener(this);
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Controlla se è già loggato
        GoogleSignInAccount googleSIA = GoogleSignIn.getLastSignedInAccount(this);
        boolean logged = googleSIA != null;

        findViewById(R.id.logout).setVisibility(logged ? View.VISIBLE : View.INVISIBLE);
        findViewById(R.id.delete).setVisibility(logged ? View.VISIBLE : View.INVISIBLE);

        if (logged) {
            Log.d("google", googleSIA.getDisplayName());
            Log.d("google", googleSIA.getEmail());
            Log.d("google", googleSIA.getId());
            Log.d("google", String.valueOf(googleSIA.getPhotoUrl()));
            Log.d("google", googleSIA.getIdToken());
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.sign_in_button:
                Intent signInIntent = mGoogleSignInClient.getSignInIntent();
                startActivityForResult(signInIntent, REQUEST_CODE);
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
        mGoogleSignInClient.signOut().addOnCompleteListener(this, new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                findViewById(R.id.logout).setVisibility(View.INVISIBLE);
                findViewById(R.id.delete).setVisibility(View.INVISIBLE);
            }
        });
    }

    private void revokeAccess() {
        mGoogleSignInClient.revokeAccess().addOnCompleteListener(this, new OnCompleteListener<Void>() {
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

        if (requestCode == REQUEST_CODE) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleSignInResult(task);
        }
    }

    private void handleSignInResult(Task<GoogleSignInAccount> task) {
        try {
            GoogleSignInAccount googleSIA = task.getResult(ApiException.class);

            // Loggato!

            Log.d("google", googleSIA.getDisplayName());
            Log.d("google", googleSIA.getEmail());
            Log.d("google", googleSIA.getId());
            Log.d("google", String.valueOf(googleSIA.getPhotoUrl()));
            Log.d("google", googleSIA.getIdToken());

            findViewById(R.id.logout).setVisibility(View.VISIBLE);
            findViewById(R.id.delete).setVisibility(View.VISIBLE);

            googleAuthWithServer(googleSIA.getIdToken());

            // startActivity(new Intent(this, MainActivity.class));
            test(googleSIA.getIdToken());
        } catch (ApiException e) {
            e.printStackTrace();
            // Non loggato
            Toast toast = Toast.makeText(getApplicationContext(), "Errore", Toast.LENGTH_SHORT);
            toast.show();
        }
    }

    private void googleAuthWithServer(final String idToken) {
        RequestQueue requestQueue = Volley.newRequestQueue(this, new HurlStack(null, getSocketFactory()));
        String url = "https://localhost:8000/googlesignin";

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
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
                params.put("idtoken", Uri.encode(idToken));
                return params;
            }
        };

        requestQueue.add(stringRequest);
    }

    // Per permettere di usare un certificato non firmato da una CA
    // http://matematicainformatica.altervista.org/volley-android-https-self-signed-certificate/
    private SSLSocketFactory getSocketFactory() {
        CertificateFactory certificateFactory = null;
        try {
            certificateFactory = CertificateFactory.getInstance("X.509");
            InputStream caInputStream = getResources().openRawResource(R.raw.selfsigned);
            Certificate certificate = null;
            try {
                certificate = certificateFactory.generateCertificate(caInputStream);
            } catch (Exception e) {
                Log.e("volley", e.getMessage());
            } finally {
                caInputStream.close();
            }

            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load(null, null);
            keyStore.setCertificateEntry("ca", certificate);

            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(keyStore);

            HostnameVerifier hostnameVerifier = new HostnameVerifier() {
                @Override
                public boolean verify(String hostname, SSLSession session) {
                    // return hostname.equals("127.0.0.1");
                    return true; // TODO intanto bypasso il controllo dell'hostname
                }
            };

            HttpsURLConnection.setDefaultHostnameVerifier(hostnameVerifier);
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, tmf.getTrustManagers(), null);
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());

            return sslContext.getSocketFactory();
        } catch (Exception e) {
            Log.e("volley", e.getMessage());
        }

        return null;
    }

    private void test(final String idToken) {
        RequestQueue requestQueue = Volley.newRequestQueue(this, new HurlStack(null, getSocketFactory()));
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
                params.put("idtoken",Uri.encode(idToken));
                return params;
            }
        };

        requestQueue.add(request);
    }
}
