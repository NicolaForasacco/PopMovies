package com.example.popmovies.helper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.popmovies.R;
import com.example.popmovies.model.MovieItem;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;

import java.util.ArrayList;

/**
 * Helper class to manage the local db
 */
public class SQLiteHandler extends SQLiteOpenHelper {

    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "PopMoviesDb";

    private static String USERS_TABLE,
            KEY_USER_ID,
            KEY_NAME,
            KEY_EMAIL,
            KEY_IMAGE,
            KEY_IMAGE_URL,
            KEY_BIO,

            MOVIES_TABLE,
            KEY_MOVIE_ID,
            KEY_MOVIE_TITLE,
            KEY_MOVIE_YEAR,
            KEY_MOVIE_RUNTIME,
            KEY_MOVIE_DIRECTOR,
            KEY_MOVIE_POSTER_URL,

            WATCHLIST_TABLE,

            SEEN_TABLE,
            KEY_POPSCORE,
            KEY_REVIEW,
            KEY_LIKES;

    /**
     * Constructor which initialize the key constants with the corresponding strings in the string.xml file
     * @param context
     */
    public SQLiteHandler(Context context) {
        super(context, DATABASE_NAME,null, DATABASE_VERSION);

        USERS_TABLE = context.getString(R.string.KeyUserTable);
        KEY_USER_ID = context.getString(R.string.KeyUserId);
        KEY_NAME = context.getString(R.string.KeyUserName);
        KEY_EMAIL = context.getString(R.string.KeyUserEmail);
        KEY_IMAGE = context.getString(R.string.KeyUserImage);
        KEY_IMAGE_URL = context.getString(R.string.KeyUserImageUrl);
        KEY_BIO = context.getString(R.string.KeyUserBio);

        MOVIES_TABLE = context.getString(R.string.KeyMovieTable);
        KEY_MOVIE_ID = context.getString(R.string.KeyMovieId);
        KEY_MOVIE_TITLE = context.getString(R.string.KeyMovieTitle);
        KEY_MOVIE_YEAR = context.getString(R.string.KeyMovieYear);
        KEY_MOVIE_RUNTIME = context.getString(R.string.KeyMovieRunTime);
        KEY_MOVIE_POSTER_URL = context.getString(R.string.KeyMoviePosterUrl);
        KEY_MOVIE_DIRECTOR = context.getString(R.string.KeyMovieDirector);

        WATCHLIST_TABLE = context.getString(R.string.KeyWatchlistTable);

        SEEN_TABLE = context.getString(R.string.KeySeenTable);
        KEY_POPSCORE = context.getString(R.string.KeyPopScore);
        KEY_REVIEW = context.getString(R.string.KeyReview);
        KEY_LIKES = context.getString(R.string.KeyLikes);
    }

    /**
     * Creation of the db tables
     * @param sqLiteDatabase
     */
    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {

        String CREATE_USERS_TABLE = "CREATE TABLE " + USERS_TABLE + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY, "
                + KEY_NAME + " TEXT, "
                + KEY_EMAIL + " TEXT UNIQUE, "
                + KEY_IMAGE_URL + " TEXT, "
                + KEY_BIO + " TEXT, "
                + KEY_IMAGE + " BLOB "+ ")";

        String CREATE_MOVIE_TABLE = "CREATE TABLE " + MOVIES_TABLE + "("
                + KEY_MOVIE_ID + " TEXT PRIMARY KEY, "
                + KEY_MOVIE_TITLE + " TEXT, "
                + KEY_MOVIE_YEAR + " INTEGER, "
                + KEY_MOVIE_RUNTIME + " INTEGER, "
                + KEY_MOVIE_POSTER_URL + " TEXT, "
                + KEY_MOVIE_DIRECTOR + " TEXT " + ")";

        String CREATE_WATCHLIST_TABLE = "CREATE TABLE " + WATCHLIST_TABLE + "("
                + KEY_USER_ID + " INTEGER, "
                + KEY_MOVIE_ID + " TEXT, "
                + " FOREIGN KEY "+"("+KEY_USER_ID+")"+" REFERENCES "+USERS_TABLE+"("+KEY_USER_ID+"),"
                + " FOREIGN KEY "+"("+KEY_MOVIE_ID+")"+" REFERENCES "+MOVIES_TABLE+"("+KEY_MOVIE_ID+"),"
                + " PRIMARY KEY "+"("+KEY_USER_ID+","+KEY_MOVIE_ID+")" + ")";

        String CREATE_SEEN_TABLE = "CREATE TABLE " + SEEN_TABLE + "("
                + KEY_USER_ID + " INTEGER, "
                + KEY_MOVIE_ID + " TEXT, "
                + KEY_POPSCORE + " INTEGER, "
                + KEY_REVIEW + " TEXT, "
                + KEY_LIKES + " INTEGER, "
                + " FOREIGN KEY "+"("+KEY_USER_ID+")"+" REFERENCES "+USERS_TABLE+"("+KEY_USER_ID+"),"
                + " FOREIGN KEY "+"("+KEY_MOVIE_ID+")"+" REFERENCES "+MOVIES_TABLE+"("+KEY_MOVIE_ID+"),"
                + " PRIMARY KEY "+"("+KEY_USER_ID+","+KEY_MOVIE_ID+")" + ")";


        sqLiteDatabase.execSQL(CREATE_USERS_TABLE);
        sqLiteDatabase.execSQL(CREATE_MOVIE_TABLE);
        sqLiteDatabase.execSQL(CREATE_WATCHLIST_TABLE);
        sqLiteDatabase.execSQL(CREATE_SEEN_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS" + USERS_TABLE);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS" + MOVIES_TABLE);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS" + WATCHLIST_TABLE);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS" + SEEN_TABLE);

        onCreate(sqLiteDatabase);
    }

    /**
     * Check if a user in the db exist with the passed email
     * @param email
     * @return
     */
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

    /**
     * Check if a movie with the specified id exist in the db
     * @param movieId
     * @return
     */
    public boolean MovieExist(String movieId){
        SQLiteDatabase db = getWritableDatabase();

        String selection = KEY_MOVIE_ID + "=?";
        String[] selectionArgs = {String.valueOf(movieId)};
        Cursor cursor = db.query(MOVIES_TABLE,null, selection, selectionArgs, null,null,null );

        if(cursor.getCount() <= 0)
            return false;
        else
            return true;
    }

    /**
     * Add a user to the db
     * @param user
     * @return
     */
    public boolean addUser(UserItem user) {

        SQLiteDatabase db = getWritableDatabase();

        if(!UserExist(user.getEmail())) {

            ContentValues values = new ContentValues();

            values.put(KEY_USER_ID, user.getIdUser());
            values.put(KEY_EMAIL, user.getEmail());
            values.put(KEY_NAME, user.getName());
            values.put(KEY_BIO, user.getBio());

            /*if(user.getImage()!= null)
                values.put(KEY_IMAGE, user.getImage());*/

            if(!user.getImageUrl().isEmpty())
                values.put(KEY_IMAGE_URL, user.getImageUrl());

            db.insert(USERS_TABLE,null, values);
            db.close();
            return true;
        }else
            return false;
    }

    /**
     * Add a movie to the db
     * @param movie
     * @return
     */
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

    /**
     * Update the user details already existing in the db
     * @param user
     * @return
     */
    public boolean updateUserDetails(UserItem user){

        if(UserExist(user.getEmail())) {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();

            values.put(KEY_NAME, user.getName());
            values.put(KEY_BIO, user.getBio());

            /*if(user.getImage()!= null)
                values.put(KEY_IMAGE, user.getImage());*/

            if(!user.getImageUrl().isEmpty())
                values.put(KEY_IMAGE_URL, user.getImageUrl());

            db.update(USERS_TABLE, values, KEY_USER_ID + "=?", new String[]{Integer.toString(user.getIdUser())});

            db.close();
            return true;
        }else
            return false;
    }

    /**
     * Update the movie details already existing in the db
     * @param movie
     * @return
     */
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

            db.update(MOVIES_TABLE, values, KEY_MOVIE_ID + "=?", new String[]{movie.getId()});

            db.close();
            return true;
        }else
            return false;
    }

    /**
     * Get the user details from the db
     * @param idUser
     * @return
     */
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
            user.setImageUrl(cursor.getString(cursor.getColumnIndex(KEY_IMAGE_URL)));
            user.setEmail(cursor.getString(cursor.getColumnIndex(KEY_EMAIL)));
            user.setBio(cursor.getString(cursor.getColumnIndex(KEY_BIO)));

            db.close();
            return user;
        }
        db.close();
        return null;

    }

    /**
     * Get the movie details from the db
     * @param idMovie
     * @return
     */
    public MovieItem getMovieDetails(String idMovie){
        SQLiteDatabase db = getReadableDatabase();

        String selection = KEY_MOVIE_ID + " = ?";
        String[] selectionArgs = { String.valueOf(idMovie) };

        Cursor cursor = db.query(MOVIES_TABLE,null, selection, selectionArgs,null,null,null);

        cursor.moveToFirst();
        if(cursor.getCount() > 0) {

            MovieItem movie = new MovieItem("1", "test1", "https://i.ebayimg.com/images/g/vI0AAOSwJcZWcbTH/s-l1600.jpg", "director1", null);

            movie.setId(idMovie);
            movie.setTitle(cursor.getString(cursor.getColumnIndex(KEY_MOVIE_TITLE)));
            movie.setRuntime(cursor.getInt(cursor.getColumnIndex(KEY_MOVIE_RUNTIME)));
            movie.setYear(cursor.getInt(cursor.getColumnIndex(KEY_MOVIE_YEAR)));
            movie.setDirector(cursor.getString(cursor.getColumnIndex(KEY_MOVIE_DIRECTOR)));
            movie.setPosterUrl(cursor.getString(cursor.getColumnIndexOrThrow(KEY_MOVIE_POSTER_URL)));

            db.close();
            return movie;
        }
        db.close();
        return null;
    }

    /**
     * Get the watchlist of the user
     * @param idUser
     * @return
     */
    public ArrayList<MovieItem> getWatchList(int idUser){

        ArrayList<MovieItem> movies = new ArrayList<MovieItem>();
        SQLiteDatabase db = getReadableDatabase();

        String selection = KEY_USER_ID + " =?";
        String[] selectionArgs = {String.valueOf(idUser)};
        Cursor cursor = db.query(WATCHLIST_TABLE, null, selection,selectionArgs,null,null,null);

        while (cursor.moveToNext()){
            MovieItem movie = getMovieDetails(cursor.getString(cursor.getColumnIndex(KEY_MOVIE_ID)));
            movie.setInWatchList(true);
            movies.add(movie);
        }

        db.close();
        return movies;
    }

    /**
     * Add a movie to the watchlist of the user
     * @param idUser
     * @param idMovie
     * @return
     */
    public boolean addMovieToWatchList(int idUser, String idMovie){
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

    /**
     * Remove a movie from the watchlist of the user
     * @param idUser
     * @param idMovie
     * @return
     */
    public boolean removeFromWatchList(int idUser, String idMovie){

        SQLiteDatabase db = getWritableDatabase();
        String selection = KEY_USER_ID + "=? AND " + KEY_MOVIE_ID + "=?";
        // String[] selectionArgs = {Integer.toString(idUser), Integer.toString(idUser, idMovie)};
        String[] selectionArgs = {Integer.toString(idUser), idMovie};
        db.delete(WATCHLIST_TABLE, selection, selectionArgs);
        db.close();
        return false;
    }

    /**
     * Check if a movie is in the watchlist of the user
     * @param idUser
     * @param idMovie
     * @return
     */
    public boolean isMovieInWatchList(int idUser, String idMovie){

        SQLiteDatabase db = getReadableDatabase();

        String selection = KEY_USER_ID + " =?" + " AND " + KEY_MOVIE_ID + "=?";
        String[] selectionArgs = {String.valueOf(idUser), String.valueOf(idMovie)};
        Cursor cursor = db.query(WATCHLIST_TABLE, null, selection, selectionArgs,null,null,null);

        if (cursor.getCount() > 0)
            return true;
        else
            return false;
    }

    /**
     * Set a movie as seen and add the corresponding review made by the user
     * @param review
     * @return
     */
    public boolean addReview(ReviewItem review){

        if(MovieExist(review.getMovie().getId())){

            SQLiteDatabase db = getReadableDatabase();

            ContentValues values = new ContentValues();
            values.put(KEY_USER_ID, review.getUser().getIdUser());
            values.put(KEY_MOVIE_ID, review.getMovie().getId());
            values.put(KEY_REVIEW, review.getReview());
            values.put(KEY_POPSCORE, review.getPopScore().getId());
            values.put(KEY_LIKES, review.getLikes());

            db.insert(SEEN_TABLE,null, values);

            db.close();
            return true;
        }else
            return  false;
    }

    /**
     * Get the review made by the user on a movie
     * @param idUser
     * @param idMovie
     * @return
     */
    public ReviewItem getReview(int idUser, String idMovie){

        SQLiteDatabase db = getReadableDatabase();

        String selection = KEY_USER_ID + "=?" + " AND " + KEY_MOVIE_ID + "=?";
        String[] selectionArgs = {String.valueOf(idUser), idMovie};
        Cursor cursor = db.query(SEEN_TABLE, null, selection, selectionArgs,null,null,null);

        cursor.moveToFirst();
        if (cursor.getCount() > 0) {
            MovieItem movie = getMovieDetails(idMovie);
            UserItem user = getUserDetails(idUser);

            ReviewItem reviewItem = new ReviewItem(user,
                    movie,
                    cursor.getString(cursor.getColumnIndex(KEY_REVIEW)),
                    ReviewItem.PopScore.of(cursor.getInt(cursor.getColumnIndex(KEY_POPSCORE))),
                    cursor.getInt(cursor.getColumnIndex(KEY_LIKES)));

            db.close();
            return reviewItem;
        }

        db.close();
        return null;
    }

    /**
     * Check if a movie was seen by the user
     * @param idUser
     * @param idMovie
     * @return
     */
    public boolean isMovieSeen(int idUser, String idMovie){

        SQLiteDatabase db = getReadableDatabase();

        String selection = KEY_USER_ID + " =?" + " AND " + KEY_MOVIE_ID + "=?";
        String[] selectionArgs = {String.valueOf(idUser), idMovie};
        Cursor cursor = db.query(SEEN_TABLE, null, selection, selectionArgs,null,null,null);

        if (cursor.getCount() > 0)
            return true;
        else
            return false;
    }

    /**
     * Update a specific review
     * @param review
     * @return
     */
    public boolean updateReview(ReviewItem review){

        if(MovieExist(review.getMovie().getId())) {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();

            values.put(KEY_USER_ID, review.getUser().getIdUser());
            values.put(KEY_MOVIE_ID, review.getMovie().getId());
            values.put(KEY_REVIEW, review.getReview());
            values.put(KEY_POPSCORE, review.getPopScore().getId());
            values.put(KEY_LIKES, review.getLikes());

            String selection = KEY_USER_ID + " =?" + " AND " + KEY_MOVIE_ID + "=?";
            String[] selectionArgs = new String[]{String.valueOf(review.getUser().getIdUser()), review.getMovie().getId()};
            db.update(SEEN_TABLE, values, selection, selectionArgs);

            db.close();
            return true;
        }else
            return false;
    }

    /**
     * Remove the review from the db
     * @param reviewItem
     * @return
     */
    public boolean removeReview(ReviewItem reviewItem){
        SQLiteDatabase db = getWritableDatabase();
        String selection = KEY_USER_ID + "=? AND " + KEY_MOVIE_ID + "=?";
        // String[] selectionArgs = {Integer.toString(idUser), Integer.toString(idUser, idMovie)};
        String[] selectionArgs = {Integer.toString(reviewItem.getUser().getIdUser()), reviewItem.getMovie().getId()};
        db.delete(SEEN_TABLE, selection, selectionArgs);
        db.close();
        return false;
    }

    /**
     * Remove the review from the db
     * @param movieId
     * @param userId
     * @return
     */
    public boolean removeReview(String movieId, int userId){
        SQLiteDatabase db = getWritableDatabase();
        String selection = KEY_USER_ID + "=? AND " + KEY_MOVIE_ID + "=?";
        // String[] selectionArgs = {Integer.toString(idUser), Integer.toString(idUser, idMovie)};
        String[] selectionArgs = {Integer.toString(userId), movieId};
        db.delete(SEEN_TABLE, selection, selectionArgs);
        db.close();
        return false;
    }
}
