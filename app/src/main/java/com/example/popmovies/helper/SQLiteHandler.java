package com.example.popmovies.helper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.renderscript.Sampler;

import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.UserItem;

import java.util.ArrayList;

public class SQLiteHandler extends SQLiteOpenHelper {

    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "PopMoviesDb";

    //I nomi dati ai campi delle tabelle sono tutti in strings.xml e inizializzati nel costruttore
    private static String USERS_TABLE,
            KEY_USER_ID,
            KEY_NAME,
            KEY_EMAIL,
            KEY_IMAGE,
            MOVIES_TABLE,
            KEY_MOVIE_ID,
            KEY_MOVIE_TITLE,
            KEY_MOVIE_YEAR,
            KEY_MOVIE_RUNTIME,
            KEY_MOVIE_DIRECTOR,
            KEY_MOVIE_POSTER_URL,
            WATCHLIST_TABLE;

    public SQLiteHandler(Context context) {
        super(context, DATABASE_NAME,null, DATABASE_VERSION);

        USERS_TABLE = context.getString(R.string.KeyUserTable);
        KEY_USER_ID = context.getString(R.string.KeyUserId);
        KEY_NAME = context.getString(R.string.KeyUserName);
        KEY_EMAIL = context.getString(R.string.KeyUserEmail);
        KEY_IMAGE = context.getString(R.string.KeyUserImage);
        MOVIES_TABLE = context.getString(R.string.KeyMovieTable);
        KEY_MOVIE_ID = context.getString(R.string.KeyMovieId);
        KEY_MOVIE_TITLE = context.getString(R.string.KeyMovieTitle);
        KEY_MOVIE_YEAR = context.getString(R.string.KeyMovieYear);
        KEY_MOVIE_RUNTIME = context.getString(R.string.KeyMovieRunTime);
        KEY_MOVIE_POSTER_URL = context.getString(R.string.KeyMoviePosterUrl);
        KEY_MOVIE_DIRECTOR = context.getString(R.string.KeyMovieDirector);
        WATCHLIST_TABLE = context.getString(R.string.KeyWatchlistTable);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {

        String CREATE_USERS_TABLE = "CREATE TABLE " + USERS_TABLE + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY,"
                + KEY_NAME + " TEXT,"
                + KEY_EMAIL + " TEXT UNIQUE,"
                + KEY_IMAGE + " BLOB "+ ")";

        String CREATE_MOVIE_TABLE = "CREATE TABLE " + MOVIES_TABLE + "("
                + KEY_MOVIE_ID + " INTEGER PRIMARY KEY, "
                + KEY_MOVIE_TITLE + " TEXT, "
                + KEY_MOVIE_YEAR + " INTEGER, "
                + KEY_MOVIE_RUNTIME + " INTEGER, "
                + KEY_MOVIE_POSTER_URL + " TEXT, "
                + KEY_MOVIE_DIRECTOR + " TEXT " + ")";

        String CREATE_WATCHLIST_TABLE = "CREATE TABLE " + WATCHLIST_TABLE + "("
                + KEY_USER_ID + " INTEGER, "
                + KEY_MOVIE_ID + " INTEGER, "
                + " FOREIGN KEY "+"("+KEY_USER_ID+")"+" REFERENCES "+USERS_TABLE+"("+KEY_USER_ID+"),"
                + " FOREIGN KEY "+"("+KEY_MOVIE_ID+")"+" REFERENCES "+MOVIES_TABLE+"("+KEY_MOVIE_ID+"),"
                + " PRIMARY KEY "+"("+KEY_USER_ID+","+KEY_MOVIE_ID+")" + ")";


        sqLiteDatabase.execSQL(CREATE_USERS_TABLE);
        sqLiteDatabase.execSQL(CREATE_MOVIE_TABLE);
        sqLiteDatabase.execSQL(CREATE_WATCHLIST_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS" + USERS_TABLE);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS" + MOVIES_TABLE);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS" + WATCHLIST_TABLE);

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

    public boolean MovieExist(int movieId){
        SQLiteDatabase db = getWritableDatabase();

        String selection = KEY_MOVIE_ID + "=?";
        String[] selectionArgs = {String.valueOf(movieId)};
        Cursor cursor = db.query(MOVIES_TABLE,null, selection, selectionArgs, null,null,null );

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

    public boolean addMovie(MovieItem movie) {

        if(!MovieExist(movie.getId())){

            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();

            values.put(KEY_MOVIE_ID, movie.getId());
            values.put(KEY_MOVIE_TITLE, movie.getTitle());
            values.put(KEY_MOVIE_YEAR, movie.getYear());
            values.put(KEY_MOVIE_RUNTIME, movie.getRuntime());
            values.put(KEY_MOVIE_DIRECTOR, movie.getDirector());
            values.put(KEY_MOVIE_POSTER_URL, movie.getPosterUrl());

            db.insert(MOVIES_TABLE,null, values);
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

            db.update(USERS_TABLE, values, KEY_USER_ID + "=?", new String[]{Integer.toString(user.getIdUser())});

            db.close();
            return true;
        }else
            return false;
    }

    public boolean updateMovieDetails(MovieItem movie){

        if(MovieExist(movie.getId())) {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();

            values.put(KEY_MOVIE_ID, movie.getId());
            values.put(KEY_MOVIE_TITLE, movie.getTitle());
            values.put(KEY_MOVIE_YEAR, movie.getYear());
            values.put(KEY_MOVIE_RUNTIME, movie.getRuntime());
            values.put(KEY_MOVIE_DIRECTOR, movie.getDirector());
            values.put(KEY_MOVIE_POSTER_URL, movie.getPosterUrl());

            db.update(MOVIES_TABLE, values, KEY_MOVIE_ID + "=?", new String[]{Integer.toString(movie.getId())});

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
            user.setImage(cursor.getBlob(cursor.getColumnIndex(KEY_IMAGE)));
            user.setEmail(cursor.getString(cursor.getColumnIndex(KEY_EMAIL)));

            return user;
        }
        db.close();
        return null;

    }

    public MovieItem getMovieDetails(int idMovie){
        SQLiteDatabase db = getReadableDatabase();

        String selection = KEY_MOVIE_ID + " = ?";
        String[] selectionArgs = { String.valueOf(idMovie) };

        Cursor cursor = db.query(MOVIES_TABLE,null, selection, selectionArgs,null,null,null);

        cursor.moveToFirst();
        if(cursor.getCount() > 0) {

            MovieItem movie = new MovieItem();

            movie.setId(idMovie);
            movie.setTitle(cursor.getString(cursor.getColumnIndex(KEY_MOVIE_TITLE)));
            movie.setRuntime(cursor.getInt(cursor.getColumnIndex(KEY_MOVIE_RUNTIME)));
            movie.setYear(cursor.getInt(cursor.getColumnIndex(KEY_MOVIE_YEAR)));
            movie.setDirector(cursor.getString(cursor.getColumnIndex(KEY_MOVIE_DIRECTOR)));
            movie.setPosterUrl(cursor.getString(cursor.getColumnIndexOrThrow(KEY_MOVIE_POSTER_URL)));

            return movie;
        }
        db.close();
        return null;
    }

    public ArrayList<MovieItem> getWatchList(int idUser){

        ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
        SQLiteDatabase db = getReadableDatabase();

        String selection = KEY_USER_ID + " =?";
        String[] selectionArgs = {String.valueOf(idUser)};
        Cursor cursor = db.query(WATCHLIST_TABLE, null, selection,selectionArgs,null,null,null);

        while (cursor.moveToNext()){
            MovieItem movie = getMovieDetails(cursor.getInt(cursor.getColumnIndex(KEY_MOVIE_ID)));
            movie.setInWatchList(true);
            movies.add(movie);
        }

        return movies;
    }

    public boolean addMovieToWatchList(int idUser, int idMovie){
        if(MovieExist(idMovie)){

            SQLiteDatabase db = getReadableDatabase();

            ContentValues values = new ContentValues();
            values.put(KEY_USER_ID, idUser);
            values.put(KEY_MOVIE_ID, idMovie);

            db.insert(WATCHLIST_TABLE,null, values);
            db.close();

            return true;
        }else
            return  false;
    }

    public boolean removeFromWatchList(int idUser, int idMovie){

        SQLiteDatabase db = getWritableDatabase();
        String selection = KEY_USER_ID + "=? AND " + KEY_MOVIE_ID + "=?";
        String[] selectionArgs = {Integer.toString(idUser), Integer.toString(idUser, idMovie)};
        db.delete(WATCHLIST_TABLE, selection, selectionArgs);

        return false;
    }

    public boolean isMovieInWatchList(int idUser, int idMovie){

        SQLiteDatabase db = getReadableDatabase();

        String selection = KEY_USER_ID + " =?" + " AND " + KEY_MOVIE_ID + "=?";
        String[] selectionArgs = {String.valueOf(idUser), String.valueOf(idMovie)};
        Cursor cursor = db.query(WATCHLIST_TABLE, null, selection, selectionArgs,null,null,null);

        if (cursor.getCount() > 0)
            return true;
        else
            return false;
    }

    //TODO aggiungere tabella per review e film visto?
}
