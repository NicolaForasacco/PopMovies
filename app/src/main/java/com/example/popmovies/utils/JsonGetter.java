package com.example.popmovies.utils;

import android.os.AsyncTask;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

/*
* Classe per ottenere i dati necessari dal server in formato Json
*
* @author niccolomarcon
* */
public class JsonGetter extends AsyncTask<String, String, JSONObject> {
    @Override
    protected JSONObject doInBackground(String... strings) {
        JSONObject response = null;

        try {
            URL url = new URL(strings[0]);
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.connect();

            InputStream stream = connection.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream));

            StringBuffer buffer = new StringBuffer();
            String strResponse = reader.readLine();

            while (strResponse != null) {
                buffer.append(strResponse + '\n');
                strResponse = reader.readLine();
            }

            response = new JSONObject(buffer.toString());

            connection.disconnect();
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return response;
    }
}
