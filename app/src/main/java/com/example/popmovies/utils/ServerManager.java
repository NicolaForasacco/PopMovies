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

public class ServerManager {

    private final static String BASE_URL = App.getContext().getString(R.string.server);

    private static RequestQueue mRequestQueue;

    public static void movies(String id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        jsonRequest(BASE_URL + "/movies/" + id, success, error);
    }

    public static void getTrending(Response.Listener<JSONObject> success, Response.ErrorListener error) {
        jsonRequest(BASE_URL + "/trending", success, error);
    }

    public static void searchMovies(String query, int page, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/movies/search/" + query + '/' + page;
        jsonRequest(url, success, error);
    }

    public static void searchUsers(String query, int page, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/search/" + query + '/' + page;
        jsonRequest(url, success, error);

    }

    public static void me(Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/me";
        jsonRequest(url, success, error);
    }

    public static void setSeen(String id, ReviewItem review, Response.Listener<JSONObject> success, Response.ErrorListener error) throws JSONException {
        String url = BASE_URL + "/movies/" + id + "/seen";
        jsonPost(url, review.toJson(), success, error);
    }

    public static void updateUser(UserItem userItem, Response.Listener<JSONObject> success, Response.ErrorListener error) throws JSONException{
        String url = BASE_URL + "/users/me";
        jsonPost(url, userItem.toJson(), success, error);
    }

    public static void unSeen(String id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/movies/" + id + "/unseen";
        jsonPost(url, new JSONObject(), success, error);
    }

    public static void getAllReviews(String movieId, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/movies/" + movieId + "/reviews";
        jsonRequest(url, success, error);
    }

    public static void getAllSeenMovies(int id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/users/" + id + "/seen";
        jsonRequest(url, success, error);
    }

    public static void getFollowingList(int id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/users/" + id + "/followedList";
        jsonRequest(url, success, error);
    }

    public static void getFollowerList(int id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/users/" + id + "/followerList";
        jsonRequest(url, success, error);
    }

    public static void user(int id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/" + id;
        jsonRequest(url, success, error);
    }

    public static void putInWatchlist(String id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/movies/" + id + "/watchlist";
        jsonPost(url, new JSONObject(), success, error);
    }

    public static void deleteFromWatchlist(String id, Response.Listener<JSONObject> success, Response.ErrorListener error){
        String url = BASE_URL + "/movies/" + id + "/offwatchlist";
        jsonPost(url, new JSONObject(), success, error);
    }

    public static void follow(int id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/" + id + "/follow";
        jsonPost(url, new JSONObject(), success, error);
    }

    public static void unfollow(int id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/users/" + id + "/unfollow";
        jsonPost(url, new JSONObject(), success, error);
    }

    public static void feed(int page, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/feed/" + page;
        jsonRequest(url, success, error);
    }

    public static void like(String movie, int user, Response.Listener<String> success, Response.ErrorListener error) {
        String url = BASE_URL + "/movies/" + movie + "/reviews/" + user + "/like";
        responselessPost(url, success, error);
    }

    public static void unlike(String movie, int user, Response.Listener<String> success, Response.ErrorListener error) {
        String url = BASE_URL + "/movies/" + movie + "/reviews/" + user + "/like";
        responselessDelete(url, success, error);
    }

    public static void cinemas(double lat, double log, Response.Listener<JSONArray> success, Response.ErrorListener error) {
        String url = BASE_URL + "/cinemas/" + lat + "/" + log;
        arrayRequest(url, success, error);
    }

    public static void getImage(String url, ImageView imageView, int defaultImageResId){
        RequestController.getInstance(App.getContext()).getImageLoader()
                .get(url, ImageLoader.getImageListener(imageView, defaultImageResId,defaultImageResId));
    }

    private static void arrayRequest(String url, Response.Listener<JSONArray> success, Response.ErrorListener error) {
        JsonArrayRequest request = new JsonArrayRequest(url, success, error) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return LoginManager.getHeaders();
            }
        };
        getRequestQueue().add(request);
    }

    private static void responselessPost(String url, Response.Listener<String> success, Response.ErrorListener error) {
        responselessRequest(url, Request.Method.POST, success, error);
    }

    private static void responselessDelete(String url, Response.Listener<String> success, Response.ErrorListener error) {
        responselessRequest(url, Request.Method.DELETE, success, error);
    }

    private static void responselessRequest(String url, int method, Response.Listener<String> success, Response.ErrorListener error) {
        StringRequest request = new StringRequest(method, url, success, error) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return LoginManager.getHeaders();
            }
        };
        getRequestQueue().add(request);
    }

    private static void jsonRequest(String url, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        json(url, null, success, error);
    }

    private static void jsonPost(String url, JSONObject json, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        json(url, json, success, error);
    }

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
            mRequestQueue = Volley.newRequestQueue(App.getContext(), new HurlStack(null, SSL.getSocketFactory(App.getContext()))); // per getNextPageMoviesFromServer locali
            // mRequestQueue = Volley.newRequestQueue(App.getContext());
        }
        return mRequestQueue;
    }

    // Non sono sicuro funzioni come voglio io ahahaahaha
    public static void cleanSearches() {
        getRequestQueue().cancelAll(new RequestQueue.RequestFilter() {
            @Override
            public boolean apply(Request<?> request) {
                return request.getUrl().contains("/search/");
            }
        });
    }

}
