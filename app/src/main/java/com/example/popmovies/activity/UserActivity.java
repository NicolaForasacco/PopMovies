package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.DbBitmapUtility;
import com.example.popmovies.utils.DownloadImage;

public class UserActivity extends AppCompatActivity {

    private PreferencesManager pref;
    private UserItem user;
    private TextView userName;
    private ImageView userImage;
    private ImageButton editBtn;
    private SQLiteHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        db = new SQLiteHandler(getApplicationContext());
        pref = new PreferencesManager(getApplicationContext());

        user = getIntent().getParcelableExtra("user");

        userName = findViewById(R.id.userName);
        userImage = findViewById(R.id.userImage);

        if(user.getIdUser() == pref.loggedUser()){   //l'utente che visualizza questa activity è l'utente loggato

            user = db.getUserDetails(pref.loggedUser());
            showUserDetails();

            editBtn = findViewById(R.id.editProfileBtn);
            editBtn.setVisibility(View.VISIBLE);
            editBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    Intent intent = new Intent(getApplicationContext(), EditProfileActivity.class);
                    startActivity(intent);
                }
            });
        }else{

            userName.setText(user.getName());
            new DownloadImage(userImage).execute(user.getImageUrl());
            //mostra il bottone segui o segui già
        }
    }

    void showUserDetails(){
        userName.setText(user.getName());

        if(user.getImage() != null)
            userImage.setImageBitmap(DbBitmapUtility.getImage(user.getImage()));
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
