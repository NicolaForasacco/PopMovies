package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.App;
import com.example.popmovies.utils.ResourceManager;
import com.example.popmovies.utils.ServerManager;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText nameEditText, bioEditText;
    private ImageView userImageView;
    private SQLiteHandler db;
    private PreferencesManager pref;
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

    private void userInterfaceInit(){
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        nameEditText = findViewById(R.id.editName);
        bioEditText = findViewById(R.id.editBio);
        userImageView = findViewById(R.id.editImage);

        /*userImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PermissionController.isReadStoragePermissionGranted(EditProfileActivity.this);
                loadImagefromGallery();
            }
        });*/
    }

    private void showUserDetails(){

        nameEditText.setText(user.getName());
        bioEditText.setText(user.getBio());

        /*if(user.getImage() != null)
            userImageView.setImageBitmap(DbBitmapUtility.getImage(user.getImage()));*/

        if(!user.getImageUrl().isEmpty())
            ServerManager.getImage(user.getImageUrl(), userImageView, R.drawable.avatar_placeholder);
    }

    /*private void loadImagefromGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, RESULT_LOAD_IMG);
    }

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
                newImage = BitmapFactory.decodeFile(picturePath);
                userImageView.setImageBitmap(newImage);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG).show();
        }
    }*/

    private void confirmSendChanges(){

        String newName = nameEditText.getText().toString();
        String newBio = bioEditText.getText().toString();

        if(!newName.equalsIgnoreCase(user.getName()))
            user.setName(newName);

        if(!newBio.equalsIgnoreCase(user.getBio()))
            user.setBio(newBio);

        /*if(newImage != null)
            user.setImage(DbBitmapUtility.getBytes(newImage));*/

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
                    Toast.makeText(App.getContext(), "Request error", Toast.LENGTH_LONG);
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(App.getContext(), "Json error", Toast.LENGTH_LONG);
        }

        return;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                super.onBackPressed();
                return true;
            case R.id.action_menu_done:
                confirmSendChanges();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_done, menu);
        return true;
    }
}
