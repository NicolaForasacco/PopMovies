package com.example.popmovies.utils;

import android.content.Context;
import android.media.Image;
import android.util.Log;
import android.widget.ImageView;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.ImageLoader;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.popmovies.R;
import com.example.popmovies.model.ReviewItem;
import com.example.popmovies.model.UserItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;

/**
 * Class managing all the server request
 */
public class ServerManager {

    private final static String BASE_URL = App.getContext().getString(R.string.server);

    private static RequestQueue mRequestQueue;

    /**
     * Get the movie details from the server
     * @param id
     * @param success
     * @param error
     */
    public static void movies(String id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        jsonRequest(BASE_URL + "/movies/" + id, success, error);
    }

    /**
     * Get the last movie trending from the server
     * @param success
     * @param error
     */
    public static void getTrending(Response.Listener<JSONObject> success, Response.ErrorListener error) {
        jsonRequest(BASE_URL + "/trending", success, error);
    }

    /**
     * Submit a query to the server to search for corresponding movies
     * @param query
     * @param page
     * @param success
     * @param error
     */
    public static void searchMovies(String query, int page, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/movies/search/" + query + '/' + page;
        jsonRequest(url, success, error);
    }

    /**
     * Submit a query to the server to search for corresponding users
     * @param query
     * @param page
     * @param success
     * @param error
     */
    public static void searchUsers(String query, int page, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/search/" + query + '/' + page;
        jsonRequest(url, success, error);

    }

    /**
     * Get the logged user details from the server
     * @param success
     * @param error
     */
    public static void me(Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/me";
        jsonRequest(url, success, error);
    }

    /**
     * Set a movie as seen and add a review in the server
     * @param id
     * @param review
     * @param success
     * @param error
     * @throws JSONException
     */
    public static void setSeen(String id, ReviewItem review, Response.Listener<JSONObject> success, Response.ErrorListener error) throws JSONException {
        String url = BASE_URL + "/movies/" + id + "/seen";
        jsonPost(url, review.toJson(), success, error);
    }

    /**
     * Update the user details in the server
     * @param userItem
     * @param success
     * @param error
     * @throws JSONException
     */
    public static void updateUser(UserItem userItem, Response.Listener<JSONObject> success, Response.ErrorListener error) throws JSONException{
        String url = BASE_URL + "/users/me";
        jsonPost(url, userItem.toJson(), success, error);
    }

    /**
     * Set a movie as not seen by the logged user
     * @param id
     * @param success
     * @param error
     */
    public static void unSeen(String id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/movies/" + id + "/unseen";
        jsonPost(url, new JSONObject(), success, error);
    }

    /**
     * Get all the reviews of a specified movie
     * @param movieId
     * @param success
     * @param error
     */
    public static void getAllReviews(String movieId, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/movies/" + movieId + "/reviews";
        jsonRequest(url, success, error);
    }

    /**
     * Get all movies seen by a specific user
     * @param id
     * @param success
     * @param error
     */
    public static void getAllSeenMovies(int id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/users/" + id + "/seen";
        jsonRequest(url, success, error);
    }

    /**
     * Get the following list of a specific user
     * @param id
     * @param success
     * @param error
     */
    public static void getFollowingList(int id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/users/" + id + "/followedList";
        jsonRequest(url, success, error);
    }

    /**
     * Get the follower list of a specific user
     * @param id
     * @param success
     * @param error
     */
    public static void getFollowerList(int id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/users/" + id + "/followerList";
        jsonRequest(url, success, error);
    }

    /**
     * Get the user details of a specific user
     * @param id
     * @param success
     * @param error
     */
    public static void user(int id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/" + id;
        jsonRequest(url, success, error);
    }

    /**
     * Put a movie in the watchlist of the logged user
     * @param id
     * @param success
     * @param error
     */
    public static void putInWatchlist(String id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/movies/" + id + "/watchlist";
        jsonPost(url, new JSONObject(), success, error);
    }

    /**
     * Delete a movie from the watchlist of the logged user
     * @param id
     * @param success
     * @param error
     */
    public static void deleteFromWatchlist(String id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/movies/" + id + "/offwatchlist";
        jsonPost(url, new JSONObject(), success, error);
    }

    public static void watchlist(Response.Listener<JSONArray> success, Response.ErrorListener error) {
        String url = BASE_URL + "/watchlist";
        arrayRequest(url, success, error);
    }

    /**
     * Set the logged user as a follower another user
     * @param id
     * @param success
     * @param error
     */
    public static void follow(int id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/" + id + "/follow";
        jsonPost(url, new JSONObject(), success, error);
    }

    /**
     * Remove the logged user from the follower list of another user
     * @param id
     * @param success
     * @param error
     */
    public static void unfollow(int id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/" + id + "/unfollow";
        jsonPost(url, new JSONObject(), success, error);
    }

    /**
     * Get the feed from the server
     * @param page
     * @param success
     * @param error
     */
    public static void feed(int page, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/feed/" + page;
        jsonRequest(url, success, error);
    }

    /**
     * Put a like on a review
     * @param movie
     * @param user
     * @param success
     * @param error
     */
    public static void like(String movie, int user, Response.Listener<String> success, Response.ErrorListener error) {
        String url = BASE_URL + "/movies/" + movie + "/reviews/" + user + "/like";
        responselessPost(url, success, error);
    }

    /**
     * Remove a like from a review
     * @param movie
     * @param user
     * @param success
     * @param error
     */
    public static void unlike(String movie, int user, Response.Listener<String> success, Response.ErrorListener error) {
        String url = BASE_URL + "/movies/" + movie + "/reviews/" + user + "/like";
        responselessDelete(url, success, error);
    }

    /**
     * Get the list of cinemas corresponding to a specified latitude and longitude
     * @param lat
     * @param log
     * @param success
     * @param error
     */
    public static void cinemas(double lat, double log, Response.Listener<JSONArray> success, Response.ErrorListener error) {
        String url = BASE_URL + "/cinemas/" + lat + "/" + log;
        arrayRequest(url, success, error);
    }

    /**
     * Get an image from an url
     * @param url
     * @param imageView
     * @param defaultImageResId
     */
    public static void getImage(String url, ImageView imageView, int defaultImageResId){
        imageView.setImageResource(defaultImageResId);
        RequestController.getInstance(App.getContext()).getImageLoader()
                .get(url, ImageLoader.getImageListener(imageView, defaultImageResId,defaultImageResId));
    }


    /**
     * Create a JsonArrayRequest
     * @param url
     * @param success
     * @param error
     */
    private static void arrayRequest(String url, Response.Listener<JSONArray> success, Response.ErrorListener error) {
        JsonArrayRequest request = new JsonArrayRequest(url, success, error) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return LoginManager.getHeaders();
            }
        };
        getRequestQueue().add(request);
    }

    /**
     * Create a POST request
     * @param url
     * @param success
     * @param error
     */
    private static void responselessPost(String url, Response.Listener<String> success, Response.ErrorListener error) {
        responselessRequest(url, Request.Method.POST, success, error);
    }

    /**
     * Create a DELETE request
     * @param url
     * @param success
     * @param error
     */
    private static void responselessDelete(String url, Response.Listener<String> success, Response.ErrorListener error) {
        responselessRequest(url, Request.Method.DELETE, success, error);
    }

    /**
     * Create a StringRequest
     * @param url
     * @param method
     * @param success
     * @param error
     */
    private static void responselessRequest(String url, int method, Response.Listener<String> success, Response.ErrorListener error) {
        StringRequest request = new StringRequest(method, url, success, error) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return LoginManager.getHeaders();
            }
        };
        getRequestQueue().add(request);
    }

    /**
     * Make a JsonRequest sending an empty json object
     * @param url
     * @param success
     * @param error
     */
    private static void jsonRequest(String url, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        json(url, null, success, error);
    }

    private static void jsonPost(String url, JSONObject json, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        json(url, json, success, error);
    }

    /**
     * Add a JsonRequest to the request queue
     * @param url url of the server
     * @param json json object to send
     * @param success success handler
     * @param error error handler
     */
    private static void json(String url, JSONObject json, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        JsonObjectRequest request = new JsonObjectRequest(url, json, success, error) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return LoginManager.getHeaders();
            }
        };
        getRequestQueue().add(request);
    }

    private static RequestQueue getRequestQueue() {
        if (mRequestQueue == null) {
            // mRequestQueue = Volley.newRequestQueue(App.getContext(), new HurlStack(null, SSL.getSocketFactory(App.getContext()))); // per getNextPageMoviesFromServer locali
            mRequestQueue = Volley.newRequestQueue(App.getContext());
        }
        return mRequestQueue;
    }

}
