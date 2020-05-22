package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.DbBitmapUtility;
import com.example.popmovies.utils.LocationNotificationManager;
import com.example.popmovies.utils.PermissionController;
import com.example.popmovies.utils.ServerManager;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;

public class EditProfileActivity extends AppCompatActivity implements ActivityCompat.OnRequestPermissionsResultCallback {

    private TextInputEditText nameEditText, bioEditText;
    private ConstraintLayout progressCircle;
    private ImageView userImageView;
    private SQLiteHandler db;
    private PreferencesManager pref;

    /**
     * Logged user
     */
    private UserItem user;

    private static int RESULT_LOAD_IMG = 1;
    private Bitmap newImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        db = new SQLiteHandler(getApplicationContext());
        pref = new PreferencesManager(getApplicationContext());

        user = db.getUserDetails(pref.loggedUser());

        userInterfaceInit();
        showUserDetails();
    }

    /**
     * Setup of the interface elements of the current activity
     */
    private void userInterfaceInit(){
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        nameEditText = findViewById(R.id.editName);
        bioEditText = findViewById(R.id.editBio);
        userImageView = findViewById(R.id.editImage);
        progressCircle = findViewById(R.id.progressCircle);

        userImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (PermissionController.isReadStoragePermissionGranted())
                    loadImagefromGallery();
                else
                    PermissionController.askReadStoragePermission(EditProfileActivity.this);
            }
        });
    }

    /**
     * Show the info of the logged user
     */
    private void showUserDetails(){

        nameEditText.setText(user.getName());
        bioEditText.setText(user.getBio());

        if(user.getImage() != null)
            userImageView.setImageBitmap(DbBitmapUtility.getImage(user.getImage()));

        if(!user.getImageUrl().isEmpty())
            ServerManager.getImage(user.getImageUrl(), userImageView, R.drawable.avatar_placeholder);
    }

    /**
     * Open phone gallery to let user choose an image
     */
    private void loadImagefromGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, RESULT_LOAD_IMG);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (PermissionController.isReadStoragePermissionGranted())
            loadImagefromGallery();
    }

    /**
     * Callback for when the user has chosen an image from the gallery
     * @param requestCode
     * @param resultCode
     * @param data
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            if (requestCode == RESULT_LOAD_IMG && resultCode == RESULT_OK && null != data) {
                Uri selectedImage = data.getData();
                String[] filePathColumn = { MediaStore.Images.Media.DATA };

                Cursor cursor = getContentResolver().query(selectedImage,
                        filePathColumn, null, null, null);
                cursor.moveToFirst();

                int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
                String picturePath = cursor.getString(columnIndex);
                cursor.close();

                if (new File(picturePath).length() / Math.pow(2, 20) < 5) {
                    newImage = BitmapFactory.decodeFile(picturePath);
                    userImageView.setImageBitmap(newImage);
                } else {
                    Toast.makeText(this, "Image too large, max size 5MB", Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            App.showGeneralErrorMessage(getCurrentFocus());
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                super.onBackPressed();
                return true;
            case R.id.action_menu_done:
                new UpdateTask().execute();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_done, menu);
        return true;
    }

    /**
     * Show the progress circle
     */
    private void showProgress() {
        progressCircle.setVisibility(View.VISIBLE);
        Animation animation = new AlphaAnimation(0f, 1f);
        animation.setDuration(200);
        progressCircle.startAnimation(animation);
    }

    /**
     * Hide the progress circle
     */
    private void hideProgress() {
        Animation animation = new AlphaAnimation(1f, 0f);
        animation.setDuration(200);
        progressCircle.startAnimation(animation);
        progressCircle.setVisibility(View.GONE);
    }

    /**
     * AsyncTask that send the user details to the server and update the client db
     */
    private class UpdateTask extends AsyncTask<Void, Void, Void> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgress();
        }

        @Override
        protected Void doInBackground(Void... voids) {
            String newName = nameEditText.getText().toString();
            String newBio = bioEditText.getText().toString();

            if(!newName.equalsIgnoreCase(user.getName()))
                user.setName(newName);

            if(!newBio.equalsIgnoreCase(user.getBio()))
                user.setBio(newBio);

            if(newImage != null)
                user.setImage(DbBitmapUtility.getBytes(newImage));

            try {
                ServerManager.updateUser(user, new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            user = new UserItem(response);
                        }catch (JSONException e){}

                        db.updateUserDetails(user);
                        finish();
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        App.showGeneralErrorMessage(getCurrentFocus());
                        hideProgress();
                    }
                });
            } catch (JSONException e) {
                e.printStackTrace();
                App.showGeneralErrorMessage(getCurrentFocus());
                hideProgress();
            }

            return null;
        }
    }
}
