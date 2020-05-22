package com.example.popmovies.activity;

import android.content.Intent;
import android.os.Bundle;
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
import com.example.popmovies.utils.MyFirebaseMessagingService;
import com.example.popmovies.utils.ServerManager;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginResult;
import com.facebook.login.widget.LoginButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity showing the google and facebook login buttons
 */
public class LoginActivity extends AppCompatActivity implements View.OnClickListener {
    private CallbackManager mCallbackManager;
    private PreferencesManager pref;
    private SQLiteHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        findViewById(R.id.googleLoginButton).setOnClickListener(this);
        findViewById(R.id.facebookLoginButton).setOnClickListener(this);

        mCallbackManager = CallbackManager.Factory.create();

        /*com.facebook.login.LoginManager.getInstance().registerCallback(mCallbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                if(LoginManager.logged())
                    next();
            }

            @Override
            public void onCancel() {
                Toast.makeText(LoginActivity.this, "Login cancellato", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(FacebookException error) {
                Toast.makeText(LoginActivity.this, "Errore con il login", Toast.LENGTH_LONG).show();
            }
        });*/

        pref = new PreferencesManager(getApplicationContext());
        db = new SQLiteHandler(getApplicationContext());

        getSupportActionBar().hide();
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (LoginManager.logged())
            next();

        boolean logged = LoginManager.googleLogged();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.googleLoginButton:
                LoginManager.googleLogin(this);
                break;
            case R.id.facebookLoginButton:
                com.facebook.login.LoginManager.getInstance().logInWithReadPermissions(this, Arrays.asList("email", "public_profile"));
                break;
        }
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

    /**
     * Request to the server to confirm the user login and start of the Main Activity
     */
    private void next() {
        Response.Listener<JSONObject> success = new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    UserItem user = new UserItem(response);
                    pref.setLogin(user.getIdUser(),true);
                    db.addUser(user);
                    MyFirebaseMessagingService.requestToken();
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
                App.showGeneralErrorMessage(getCurrentFocus());
            }
        };

        ServerManager.me(success, error);
    }
}
