package com.example.tutorme;

import android.content.ContentProviderOperation;
import android.content.Intent;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class RemoteDBHandler {

    private static final String BASE_URL = "https://unbiased-lately-mole.ngrok-free.app"; // Replace with your actual endpoint
    private OkHttpClient client;

    public RemoteDBHandler() {
        client = new OkHttpClient();
    }

    // Method to get data from the remote database
    public void getData(String endpoint, final DataCallback callback) {
        String url = BASE_URL + endpoint;

        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                callback.onFailure(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    callback.onSuccess(responseData);
                } else {
                    callback.onError(response.message());
                }
            }
        });
    }

    // Callback interface to handle responses
    public interface DataCallback {
        void onSuccess(String data);
        void onError(String error);
        void onFailure(IOException e);
    }

    public void remoteLogin(String userEmail, String userPass, final DataCallback callback) {
        JSONObject json = new JSONObject();
        try {
            json.put("email", userEmail);
            json.put("pass", userPass);
        } catch (JSONException e) {
            e.printStackTrace();
            callback.onFailure(new IOException("JSON creation error"));
            return;
        }

        RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json; charset=utf-8"));
        String url = BASE_URL + "/login"; // Adjust the URL as needed

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("ngrok-skip-browser-warning", "true") // Add the Ngrok header here
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException error) {
                callback.onFailure(error);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    try {
                        JSONObject jsonResponse = new JSONObject(responseData);
                        boolean success = jsonResponse.getBoolean("success");
                        callback.onSuccess(jsonResponse.toString()); // Return the entire JSON response if needed
                    } catch (JSONException e) {
                        callback.onError("JSON parsing error");
                    }
                } else {
                    callback.onError("Invalid Email or Password");
                }
            }
        });
    }

    public void registerUser(String userEmail, String userPass, String userFName, String userLName, final DataCallback callback) {
        JSONObject json = new JSONObject();
        try {
            json.put("email", userEmail);
            json.put("pass", userPass);
            json.put("fname", userFName);
            json.put("lname", userLName);
            json.put("role", 0); // Set default role
            json.put("verified", false); // Set default verified status
        } catch (JSONException e) {
            e.printStackTrace();
            callback.onFailure(new IOException("JSON creation error"));
            return;
        }

        RequestBody body = RequestBody.create(json.toString(), MediaType.parse("application/json; charset=utf-8"));
        String url = BASE_URL + "/register"; // Adjust the URL as needed

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("ngrok-skip-browser-warning", "true")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException error) {
                callback.onFailure(error);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    callback.onSuccess(response.body().string());
                } else {
                    callback.onError("Registration failed: Email already in use");
                }
            }
        });
    }

    public void getUserProfile(String email, final DataCallback callback) {
        String url = BASE_URL + "/user_profile?email=" + email; // Adjust the URL as needed

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("ngrok-skip-browser-warning", "true")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException error) {
                callback.onFailure(error);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    callback.onSuccess(responseData);
                } else {
                    callback.onError("Failed to fetch profile: " + response.message());
                }
            }
        });
    }

}