package com.example.a_ghosty_tn;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.StrictMode;
import android.util.Log;

import androidx.annotation.NonNull;

import com.android.volley.AuthFailureError;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class FCMsend extends Activity {
    private static final String FCM_TOKEN_PREF = "FCM_TOKEN";
    private static final String FCM_TOKEN_KEY = "fcm";
    private static String BASE_URL = "https://fcm.googleapis.com/fcm/send";
    private static String SERVER_KEY = "Key=AAAAyT-F44g:APA91bEuGVxCqlyDIkbVJ2ol4z63p8jDWWU71py6gDJ3kE-W7VdU3d_umMhzMMajO8V0Qn27KouLGOiaOTZO9TEZwPSE_EGCksTHN59FKhhdCbEtFTQor_8s1eXI9tFDHZdr5a86MnX5";
    /*public static void sendFCM(Context context,String token,String title,String msg){
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);
        RequestQueue queue = Volley.newRequestQueue(context);

        try{
            JSONObject json = new JSONObject();
            json.put("to",token);
            JSONObject notification = new JSONObject();
            notification.put("title",title);
            notification.put("msg",msg);
            json.put("notification",notification);
            JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, BASE_URL, json, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    System.out.println("FCM::"+response);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            }){
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String,String> params = new HashMap<>();
                    params.put("content-Type","application/json");
                    params.put("Authorization",SERVER_KEY);
                    return params;
                }
            };
            queue.add(jsonObjectRequest);
        }catch (Exception e){
            e.printStackTrace();
        }

    }*/


    public static void callNotif(String fcmToken,String title, String message) {


        try{
            JSONObject jsonObject  = new JSONObject();

            JSONObject notificationObj = new JSONObject();
            notificationObj.put("title",title);
            notificationObj.put("body",message);

            JSONObject dataObj = new JSONObject();
            if(title.equals("Fire Detected")) {
                dataObj.put("type", "fire_detected");
            }
            if(title.equals("Gas Detected")){
                dataObj.put("type", "gaz_detected");
            }
            //dataObj.put("type1","gaz_detected");

            jsonObject.put("data",dataObj);
            jsonObject.put("notification",notificationObj);
            jsonObject.put("to",fcmToken);

            callApi(jsonObject);


        }catch (Exception e){

        }
    }

    public static void callApi(JSONObject jsonObject) {
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        OkHttpClient client = new OkHttpClient();
        String url = "https://fcm.googleapis.com/fcm/send";
        RequestBody body = RequestBody.create(jsonObject.toString(), JSON);
        okhttp3.Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("Authorization", "Bearer AAAAyT-F44g:APA91bEuGVxCqlyDIkbVJ2ol4z63p8jDWWU71py6gDJ3kE-W7VdU3d_umMhzMMajO8V0Qn27KouLGOiaOTZO9TEZwPSE_EGCksTHN59FKhhdCbEtFTQor_8s1eXI9tFDHZdr5a86MnX5")
                .build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {

            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    // Handle the successful response
                    Log.d("FCM", "Notification sent successfully");
                } else {
                    // Handle the error response
                    Log.e("FCM", "Error sending notification: " + response.code() + " - " + response.message());
                }

            }
        });
    }
}
