package com.example.popmovies.utils;

import android.content.Context;
import android.media.Image;
import android.util.Log;
import android.widget.ImageView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.ImageLoader;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.popmovies.R;

import org.json.JSONObject;

import java.util.Map;

public class ServerManager {

    private final static String BASE_URL = App.getContext().getString(R.string.server);

    public static void movies(String id, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        jsonRequest(BASE_URL + "/movies/" + id, success, error);
    }

    public static void search(String query, int page, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        String url = BASE_URL + "/search/" + query + '/' + page;
        jsonRequest(url, success, error);
    }

    public static void getImage(String url, ImageView imageView, int defaultImageResId){
        RequestController.getInstance(App.getContext()).getImageLoader()
                .get(url, ImageLoader.getImageListener(imageView, defaultImageResId,defaultImageResId));
    }

    private static void jsonRequest(String url, Response.Listener<JSONObject> success, Response.ErrorListener error) {
        // RequestQueue requestQueue = Volley.newRequestQueue(App.getContext(), new HurlStack(null, SSL.getSocketFactory(App.getContext()))); // per test locali
        RequestQueue requestQueue = Volley.newRequestQueue(App.getContext());
        JsonObjectRequest request = new JsonObjectRequest(url, null, success, error) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                return LoginManager.getHeaders();
            }
        };
        requestQueue.add(request);
    }

}
