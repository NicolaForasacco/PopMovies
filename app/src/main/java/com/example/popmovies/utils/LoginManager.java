package com.example.popmovies.utils;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.facebook.AccessToken;
import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInApi;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInResult;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.OptionalPendingResult;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;

import java.security.acl.AclEntry;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class LoginManager {

    public final static int REQUEST_CODE = 9001; // Codice per l'Intent

    private static GoogleSignInOptions mGoogleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(App.getContext().getString(R.string.server_client_id))
            .build();

    public static Map<String, String> getHeaders() {
        Map<String, String> headers = fbLogged() ? fbHeaders() : googleHeaders();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
            headers.put("language", Locale.getDefault().toLanguageTag());
        else
            headers.put("language", Locale.getDefault().getISO3Language().substring(0, 2));

        return headers;
    }

    private static Map<String, String> googleHeaders() {
        GoogleSignInAccount googleSIA = GoogleSignIn.getLastSignedInAccount(App.getContext());

        if (googleSIA.isExpired())
            refreshGoogleToken();

        Map<String, String> params = new HashMap<String, String>();
        params.put("idtoken", googleSIA.getIdToken());
        return params;
    }

    private static Map<String, String> fbHeaders() {
        AccessToken accessToken = AccessToken.getCurrentAccessToken();
        Map<String, String> params = new HashMap<String, String>();
        params.put("facebooktoken", accessToken.getToken());
        return params;
    }

    public static boolean logged() {
        return fbLogged() || googleLogged();
    }

    public static boolean googleLogged() {
        return  GoogleSignIn.getLastSignedInAccount(App.getContext()) != null;
    }

    private static boolean fbLogged() {
        return AccessToken.getCurrentAccessToken() != null;
    }

    public static Task<Void> googleLogout() {
        return GoogleSignIn.getClient(App.getContext(), mGoogleSignInOptions).signOut();
    }

    public static Task<Void> googleDelete() {
        return GoogleSignIn.getClient(App.getContext(), mGoogleSignInOptions).revokeAccess();
    }

    public static void googleLogin(Activity activity) {
        // Configuro il login con Google per avere informazioni di base e l'indirizzo email
        GoogleSignInClient googleSignInClient = GoogleSignIn.getClient(activity, mGoogleSignInOptions);
        Intent signInIntent = googleSignInClient.getSignInIntent();
        activity.startActivityForResult(signInIntent, REQUEST_CODE);
    }

    public static void logout(OnCompleteListener onCompleteListener) {
        new PreferencesManager(App.getContext()).logout();

        if (googleLogged())
            googleLogout().addOnCompleteListener(onCompleteListener);

        if (fbLogged()) {
            fbLogout();
            onCompleteListener.onComplete(null);
        }
    }

    private static void fbLogout() {
        com.facebook.login.LoginManager manager = com.facebook.login.LoginManager.getInstance();
        manager.logOut();
    }

    private static void refreshGoogleToken() {
        GoogleApiClient googleApiClient = new GoogleApiClient.Builder(App.getContext())
                .addApi(Auth.GOOGLE_SIGN_IN_API, mGoogleSignInOptions)
                .build();
        ConnectionResult result = googleApiClient.blockingConnect();
        OptionalPendingResult<GoogleSignInResult> res = Auth.GoogleSignInApi.silentSignIn(googleApiClient);
        res.await();
        if (res.isDone())
            try {
                res.get();
            } catch (IllegalStateException e) {
                Log.e("LOGIN", e.getMessage());
            }
    }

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
            }
        });

        Bundle params = new Bundle();
        params.putString("fields", "first_name,last_name,email,id");
        graphRequest.setParameters(params);

        graphRequest.executeAsync();
        */
}
