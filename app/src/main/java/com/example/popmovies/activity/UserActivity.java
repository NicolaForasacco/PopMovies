package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.os.Parcelable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.popmovies.R;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.DownloadImage;

public class UserActivity extends AppCompatActivity {

    private UserItem user;
    private TextView userName;
    private ImageView userImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        user = getIntent().getParcelableExtra("user");

        userName = findViewById(R.id.userName);
        userImage = findViewById(R.id.userImage);

        userName.setText(user.getName());
        new DownloadImage(userImage).execute(user.getImage());
    }
}
