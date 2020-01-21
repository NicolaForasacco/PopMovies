package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.toolbox.ImageLoader;
import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.DbBitmapUtility;
import com.example.popmovies.utils.RequestController;

public class UserActivity extends AppCompatActivity {

    private PreferencesManager pref;
    private UserItem user;
    private TextView userName;
    private ImageView userImage;
    private Button editBtn;
    private SQLiteHandler db;
    private Button followBtn;
    private boolean following = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = new SQLiteHandler(getApplicationContext());
        pref = new PreferencesManager(getApplicationContext());

        user = getIntent().getParcelableExtra("user");

        userName = findViewById(R.id.userName);
        userImage = findViewById(R.id.userImage);

        editBtn = findViewById(R.id.editProfileBtn);
        followBtn = findViewById(R.id.followUser);

        if(user.getIdUser() == pref.loggedUser()){   //l'utente che visualizza questa activity è l'utente loggato

            user = db.getUserDetails(pref.loggedUser());
            showUserDetails();


            editBtn.setVisibility(View.VISIBLE);
            editBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    Intent intent = new Intent(getApplicationContext(), EditProfileActivity.class);
                    startActivity(intent);
                }
            });
        }else{

            //mostra il bottone segui o segui già
            userName.setText(user.getName());
            RequestController.getInstance(getApplicationContext()).getImageLoader()
                    .get(user.getImageUrl(),
                            ImageLoader.getImageListener(userImage, R.drawable.tomatoes, R.drawable.tomatoes));
            //TODO ricevere dati dal server sull'utente corrente

            showFollowBtn(following);

            followBtn.setOnClickListener(new View.OnClickListener() {

                @Override
                public void onClick(View view) {

                    //TODO inviare al server la richiesta di follow unfollow
                    following = !following;
                    showFollowBtn(following);
                }
            });

        }
    }

    private void showFollowBtn(boolean following){

        followBtn.setVisibility(View.VISIBLE);

        if(!following) {
            followBtn.setBackgroundColor(ContextCompat.getColor(getApplicationContext(),R.color.colorPrimary));
            followBtn.setTextColor(Color.WHITE);
            followBtn.setText("Follow");
        }
        else {
            followBtn.setBackgroundColor(Color.WHITE);
            followBtn.setTextColor(Color.BLACK);
            followBtn.setText("Following");
        }
    }

    void showUserDetails(){
        userName.setText(user.getName());

        if(user.getImage() != null)
            userImage.setImageBitmap(DbBitmapUtility.getImage(user.getImage()));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                super.onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if(user.getIdUser() == pref.loggedUser()) {
            user = db.getUserDetails(pref.loggedUser());
            showUserDetails();
        }
    }
}
