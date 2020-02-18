package com.example.popmovies.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.LoginManager;
import com.example.popmovies.utils.ServerManager;
import com.facebook.AccessToken;
import com.facebook.AccessTokenTracker;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginResult;
import com.facebook.login.widget.LoginButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {
    private CallbackManager mCallbackManager;
    private PreferencesManager pref;
    private SQLiteHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        findViewById(R.id.sign_in_button).setOnClickListener(this);
        findViewById(R.id.logout).setOnClickListener(this);
        findViewById(R.id.delete).setOnClickListener(this);

        mCallbackManager = CallbackManager.Factory.create();
        final LoginButton loginButton = (LoginButton) findViewById(R.id.login_button);
        loginButton.setPermissions("email", "public_profile");
        loginButton.registerCallback(mCallbackManager, null);

        pref = new PreferencesManager(getApplicationContext());
        db = new SQLiteHandler(getApplicationContext());
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (LoginManager.logged())
            next();

        boolean logged = LoginManager.googleLogged();
        findViewById(R.id.logout).setVisibility(logged ? View.VISIBLE : View.INVISIBLE);
        findViewById(R.id.delete).setVisibility(logged ? View.VISIBLE : View.INVISIBLE);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.sign_in_button:
                LoginManager.googleLogin(this);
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
        LoginManager.googleLogout().addOnCompleteListener(this, new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                findViewById(R.id.logout).setVisibility(View.INVISIBLE);
                findViewById(R.id.delete).setVisibility(View.INVISIBLE);
            }
        });
    }

    private void revokeAccess() {
        LoginManager.googleDelete().addOnCompleteListener(this, new OnCompleteListener<Void>() {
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
        mCallbackManager.onActivityResult(requestCode, resultCode, data);

        if (LoginManager.logged())
            next();
        else
            Toast.makeText(getApplicationContext(), "Errore", Toast.LENGTH_SHORT).show();
    }

    private void next() {
        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    UserItem user = new UserItem(response);
                    pref.setLogin(user.getIdUser(),true);
                    db.addUser(user);
                    startActivity(new Intent(App.getContext(), MainActivity.class));
                    finish();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        };

        Response.ErrorListener error = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(App.getContext(), "Something went wrong", Toast.LENGTH_LONG);
            }
        };

        ServerManager.me(success, error);
    }
}
