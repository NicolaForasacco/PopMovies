package com.example.popmovies.helper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;

import java.util.ArrayList;

public class SQLiteHandler extends SQLiteOpenHelper {

    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "PopMoviesDb";

    //I nomi dati ai campi delle tabelle direi di metterli tutti in strings.xml e inizializzarli nel costruttore
    private static String USERS_TABLE, KEY_USER_ID, KEY_NAME, KEY_EMAIL, KEY_IMAGE, KEY_THUMBNAIL;

    //TODO tutto da fare o testare

    public SQLiteHandler(Context context) {
        super(context, DATABASE_NAME,null, DATABASE_VERSION);

        USERS_TABLE = context.getResources().getString(R.string.KeyUserTable);
        KEY_USER_ID = context.getResources().getString(R.string.KeyUserId);
        KEY_NAME = context.getResources().getString(R.string.KeyUserName);
        KEY_EMAIL = context.getResources().getString(R.string.KeyUserEmail);
        KEY_IMAGE = context.getResources().getString(R.string.KeyUserImage);
        KEY_THUMBNAIL = context.getResources().getString(R.string.KeyUserThumbnail);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {

        String CREATE_USERS_TABLE = "CREATE TABLE " + USERS_TABLE + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY,"
                + KEY_NAME + " TEXT,"
                + KEY_EMAIL + " TEXT UNIQUE,"
                + KEY_IMAGE + " BLOB ,"
                + KEY_THUMBNAIL + " BLOB "+ ")";

        sqLiteDatabase.execSQL(CREATE_USERS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS" + USERS_TABLE);
        onCreate(sqLiteDatabase);
    }

    public boolean UserExist(String email){

        SQLiteDatabase db = getWritableDatabase();

        String selection = KEY_EMAIL + "=?";
        String[] selectionArgs = {String.valueOf(email)};
        Cursor cursor = db.query(USERS_TABLE,null, selection, selectionArgs, null,null,null );

        if(cursor.getCount() <= 0)
            return false;
        else
            return true;
    }

    public boolean addUser(int idUsers, String name, String email) {

        SQLiteDatabase db = getWritableDatabase();

        if(!UserExist(email)) {

            ContentValues values = new ContentValues();

            values.put(KEY_USER_ID, idUsers);
            values.put(KEY_EMAIL, email);
            values.put(KEY_NAME, name);

            db.insert(USERS_TABLE,null, values);
            db.close();
            return true;
        }else
            return false;
    }

    public boolean updateUserDetails(UserItem user){

        if(UserExist(user.getEmail())) {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();

            values.put(KEY_NAME, user.getName());
            values.put(KEY_IMAGE, user.getImage());
            values.put(KEY_THUMBNAIL, user.getThumbnail());

            db.update(USERS_TABLE, values, KEY_USER_ID + "=?", new String[]{Integer.toString(user.getIdUser())});

            db.close();
            return true;
        }else
            return false;
    }

    public UserItem getUserDetails(int idUser){
        SQLiteDatabase db = getReadableDatabase();

        String selection = KEY_USER_ID + " = ?";
        String[] selectionArgs = { String.valueOf(idUser) };

        Cursor cursor = db.query(USERS_TABLE,null, selection, selectionArgs,null,null,null);

        cursor.moveToFirst();
        if(cursor.getCount() > 0) {

            UserItem user = new UserItem();
            user.setName(cursor.getString(cursor.getColumnIndex(KEY_NAME)));
            user.setIdUser(idUser);
            user.setImage(cursor.getString(cursor.getColumnIndex(KEY_IMAGE)));
            user.setThumbnail(cursor.getString(cursor.getColumnIndex(KEY_THUMBNAIL)));
            user.setEmail(cursor.getString(cursor.getColumnIndex(KEY_EMAIL)));

            return user;
        }
        db.close();
        return null;

    }

    public ArrayList<MovieItem> getWatchList(int idUser){
        //TODO
        ArrayList<MovieItem> movies = new ArrayList<MovieItem>();

        movies.add(new MovieItem(1,"test1", "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg", "director1"));
        movies.add(new MovieItem(2,"test2","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director2"));
        movies.add(new MovieItem(3,"test3","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director3"));
        movies.add(new MovieItem(4,"test4","https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg","director4"));

        return movies;
    }

    public boolean removeFromWatchList(int movieId){
        //TODO
        return false;
    }
}
