package com.example.popmovies.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.popmovies.R;
import com.example.popmovies.helper.PreferencesManager;
import com.example.popmovies.helper.SQLiteHandler;
import com.example.popmovies.model.UserItem;
import com.example.popmovies.utils.DbBitmapUtility;
import com.example.popmovies.utils.PermissionController;
import com.google.android.material.textfield.TextInputEditText;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText editName;
    private ImageView imageView;

    private static int RESULT_LOAD_IMG = 1;
    private SQLiteHandler db;
    private PreferencesManager pref;
    private UserItem user;
    private Bitmap newImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        db = new SQLiteHandler(getApplicationContext());
        pref = new PreferencesManager(getApplicationContext());

        user = db.getUserDetails(pref.loggedUser());

        componentInit();
        showUserDetails();
    }

    private void componentInit(){
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        editName = findViewById(R.id.editName);
        imageView = findViewById(R.id.editImage);

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                PermissionController.isReadStoragePermissionGranted(EditProfileActivity.this);
                loadImagefromGallery();
            }
        });
    }

    private void showUserDetails(){

        editName.setText(user.getName());

        if(user.getImage() != null)
            imageView.setImageBitmap(DbBitmapUtility.getImage(user.getImage()));
    }

    private void loadImagefromGallery() {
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
                imageView.setImageBitmap(newImage);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG).show();
        }
    }

    private void confirmSendChanges(){

        String newName = editName.getText().toString();

        if(!newName.equalsIgnoreCase(user.getName()))
            user.setName(newName);
        if(newImage != null)
            user.setImage(DbBitmapUtility.getBytes(newImage));

        //TODO inviare dati al server e mostrare messaggio di errore se serve

        db.updateUserDetails(user);
        finish();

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
