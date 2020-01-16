package com.example.popmovies.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.popmovies.R;
import com.example.popmovies.model.GoogleUserItem;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.GoogleLogin;
import com.example.popmovies.utils.SSL;
import com.facebook.AccessToken;
import com.facebook.AccessTokenTracker;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.GraphRequest;
import com.facebook.GraphResponse;
import com.facebook.Profile;
import com.facebook.ProfileManager;
import com.facebook.ProfileTracker;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import com.facebook.login.widget.LoginButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {
    private GoogleLogin mGoogleLogin;
    private CallbackManager mCallbackManager;
    private AccessTokenTracker mAccessTokenTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mGoogleLogin = new GoogleLogin(this);

        findViewById(R.id.sign_in_button).setOnClickListener(this);
        findViewById(R.id.logout).setOnClickListener(this);
        findViewById(R.id.delete).setOnClickListener(this);


        mCallbackManager = CallbackManager.Factory.create();
        final LoginButton loginButton = (LoginButton) findViewById(R.id.login_button);
        loginButton.setPermissions("email", "public_profile");
        loginButton.registerCallback(mCallbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                // App code
                /*
                AccessToken accessToken = loginResult.getAccessToken();
                Log.d("facebook", accessToken.getToken());

                Profile profile = Profile.getCurrentProfile();
                if (profile == null) {
                    ProfileTracker profileTracker = new ProfileTracker() {
                        @Override
                        protected void onCurrentProfileChanged(Profile oldProfile, Profile currentProfile) {
                            Log.d("facebook", currentProfile.getProfilePictureUri(500, 500).toString());
                            Log.d("facebook", currentProfile.getName());
                            Log.d("facebook", currentProfile.getId());
                        }
                    };
                } else {
                    Log.d("facebook", profile.getProfilePictureUri(500, 500).toString());
                    Log.d("facebook", profile.getName());
                    Log.d("facebook", profile.getId());
                }
                */
                Log.d("facebook", "login successful");
            }

            @Override
            public void onCancel() {
                // App code
            }

            @Override
            public void onError(FacebookException exception) {
                // App code
            }
        });

        mAccessTokenTracker = new AccessTokenTracker() {
            @Override
            protected void onCurrentAccessTokenChanged(AccessToken oldAccessToken, AccessToken currentAccessToken) {
                if (currentAccessToken != null)
                    loadUserProfile(currentAccessToken);
                else
                    Log.d("facebook", "user logged out");
            }
        };

        checkLoginStatus();
    }

    private void checkLoginStatus() {
        if (AccessToken.getCurrentAccessToken() != null)
            loadUserProfile(AccessToken.getCurrentAccessToken());
    }

    private void loadUserProfile(final AccessToken accessToken) {
        // Codice usato per ottenere le informazioni dell'utente da facebook
        /*
        GraphRequest graphRequest = GraphRequest.newMeRequest(accessToken, new GraphRequest.GraphJSONObjectCallback() {
            @Override
            public void onCompleted(JSONObject object, GraphResponse response) {
                Log.d("facebook", "loading infos");
                try {
                    String firstName = object.getString("first_name");
                    String lastName = object.getString("last_name");
                    String email = object.getString("email");
                    String id = object.getString("id");
                    String imgUrl = "https://graph.facebook.com/" + id + "/picture?type=normal";
                    Log.d("facebook", "got data");
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        Bundle params = new Bundle();
        params.putString("fields", "first_name,last_name,email,id");
        graphRequest.setParameters(params);

        graphRequest.executeAsync();
        */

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
                params.put("facebooktoken", accessToken.getToken());
                return params;
            }
        };

        requestQueue.add(request);
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Controlla se è già loggato
        GoogleUserItem googleUser = mGoogleLogin.getLogged();
        boolean logged = googleUser != null;

        findViewById(R.id.logout).setVisibility(logged ? View.VISIBLE : View.INVISIBLE);
        findViewById(R.id.delete).setVisibility(logged ? View.VISIBLE : View.INVISIBLE);

        if (logged) {
            test(googleUser);
            // startActivity(new Intent(this, MainActivity.class));
        }

        // AccessToken accessToken = AccessToken.getCurrentAccessToken();
        // boolean isLoggedIn = accessToken != null && !accessToken.isExpired();
        // LoginManager.getInstance().logInWithReadPermissions(this, Arrays.asList("public_profile", "email"));
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.sign_in_button:
                mGoogleLogin.login();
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
        mGoogleLogin.logout().addOnCompleteListener(this, new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                findViewById(R.id.logout).setVisibility(View.INVISIBLE);
                findViewById(R.id.delete).setVisibility(View.INVISIBLE);
            }
        });
    }

    private void revokeAccess() {
        mGoogleLogin.delete().addOnCompleteListener(this, new OnCompleteListener<Void>() {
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

        if (requestCode == mGoogleLogin.REQUEST_CODE) {
            // Login con Google
            try {
                GoogleUserItem googleUser = mGoogleLogin.getLoggedFromIntent(data);
                // Loggato!
                handleSignInResult(googleUser);
            } catch (ApiException e) {
                e.printStackTrace();
                // Non loggato
                Toast toast = Toast.makeText(getApplicationContext(), "Errore", Toast.LENGTH_SHORT);
                toast.show();
            }
        } else {
            // Login con Facebook
            mCallbackManager.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void handleSignInResult(GoogleUserItem user) {
        findViewById(R.id.logout).setVisibility(View.VISIBLE);
        findViewById(R.id.delete).setVisibility(View.VISIBLE);

        mGoogleLogin.authWithServer(user);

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
