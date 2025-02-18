package com.example.a_ghosty_tn;


import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

public class LandActivity extends Activity implements View.OnClickListener {

    private static final String TAG = "MainActivity::";

    private HandlerThread stream_thread, flash_thread, rssi_thread, cleft_thread, cright_thread, cup_thread, cdown_thread;
    private Handler stream_handler, flash_handler, rssi_handler, cleft_handler, cright_handler, cup_handler, cdown_handler;
    private ImageButton flash_button, Cup, Cdown, Cleft, Cright;
    private ImageView monitor;
    private TextView rssi_text;
    private final int ID_CONNECT = 200;
    private final int ID_FLASH = 201;
    private final int ID_RSSI = 202;
    private final int ID_CLEFT = 203;
    private final int ID_CRIGHT = 204;
    private final int ID_CUP = 205;
    private final int ID_CDOWN = 206;
    //Handler handler = new Handler();
    private boolean flash_on_off = false;
    String signatureValue1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_land);

        findViewById(R.id.connect).setOnClickListener(this);
        findViewById(R.id.flash).setOnClickListener(this);
        flash_button = findViewById(R.id.flash);
        monitor = findViewById(R.id.monitor);
        rssi_text = findViewById(R.id.rssi);
        Cleft = findViewById(R.id.left);
        Cright = findViewById(R.id.right);
        Cup = findViewById(R.id.up);
        Cdown = findViewById(R.id.down);

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        // Fetch the text using the key
        signatureValue1 = sharedPreferences.getString("signature1", "Default Signature");

        stream_thread = new HandlerThread("http");
        stream_thread.start();
        stream_handler = new LandActivity.HttpHandler(stream_thread.getLooper());

        flash_thread = new HandlerThread("http");
        flash_thread.start();
        flash_handler = new LandActivity.HttpHandler(flash_thread.getLooper());

        rssi_thread = new HandlerThread("http");
        rssi_thread.start();
        rssi_handler = new LandActivity.HttpHandler(rssi_thread.getLooper());

        cleft_thread = new HandlerThread("http");
        cleft_thread.start();
        cleft_handler = new LandActivity.HttpHandler(cleft_thread.getLooper());

        cright_thread = new HandlerThread("http");
        cright_thread.start();
        cright_handler = new LandActivity.HttpHandler(cright_thread.getLooper());

        cup_thread = new HandlerThread("http");
        cup_thread.start();
        cup_handler = new LandActivity.HttpHandler(cup_thread.getLooper());

        cdown_thread = new HandlerThread("http");
        cdown_thread.start();
        cdown_handler = new LandActivity.HttpHandler(cdown_thread.getLooper());

        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {

            onBackPressed();
        }
    }

   /* @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            // Device orientation is landscape
            onBackPressed();
            finish(); // Finish the current activity if necessary
        }
    }*/

    @Override
    public void onResume() {
        super.onResume();

    }

   /* @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacksAndMessages(null);

    }*/

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.connect:
                stream_handler.sendEmptyMessage(ID_CONNECT);
                rssi_handler.sendEmptyMessage(ID_RSSI);
                break;
            case R.id.flash:
                flash_handler.sendEmptyMessage(ID_FLASH);
                break;
            case R.id.left:
                cleft_handler.sendEmptyMessage(ID_CLEFT);
                break;
            case R.id.right:
                cright_handler.sendEmptyMessage(ID_CRIGHT);
                break;
            case R.id.up:
                cleft_handler.sendEmptyMessage(ID_CUP);
                break;
            case R.id.down:
                cright_handler.sendEmptyMessage(ID_CDOWN);
                break;
            default:
                break;
        }
    }

    private class HttpHandler extends Handler {
        public HttpHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case ID_CONNECT:
                    VideoStream();
                    break;
                case ID_FLASH:
                    SetFlash();
                    break;
                case ID_RSSI:
                    GetRSSI();
                    break;
                case ID_CLEFT:
                    sendCommand("left");
                    break;
                case ID_CRIGHT:
                    sendCommand("right");
                    break;
                case ID_CUP:
                    sendCommand("up");
                    break;
                case ID_CDOWN:
                    sendCommand("down");
                    break;
                default:
                    break;
            }
        }
    }

    private class FlashToggleTask extends AsyncTask<Void, Void, Boolean> {
        @Override
        protected Boolean doInBackground(Void... params) {
            try {
                String flash_url;
                if (flash_on_off) {
                    flash_url = "http://" + signatureValue1 + ":8080/led?var=flash&val=1";
                } else {
                    flash_url = "http://" + signatureValue1 + ":8080/led?var=flash&val=0";
                }

                URL url = new URL(flash_url);

                HttpURLConnection huc = (HttpURLConnection) url.openConnection();
                huc.setRequestMethod("GET");
                huc.setConnectTimeout(1000 * 5);
                huc.setReadTimeout(1000 * 5);
                huc.setDoInput(true);
                huc.connect();
                int responseCode = huc.getResponseCode();
                Log.d(TAG, "Flash Toggle Response Code: " + responseCode);

                return huc.getResponseCode() == 200;

            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                // Flash toggle was successful
                flash_on_off ^= true; // Toggle flash state
                updateFlashButtonUI(); // Update UI after toggling flash
            } else {
                // Handle failure (e.g., show a toast or log an error)
            }
        }
    }

    private void SetFlash() {
        new LandActivity.FlashToggleTask().execute();
    }


    private void sendCommand(final String command) {
        new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... voids) {
                // Send HTTP request to ESP32 CAM with the command
                // Modify the URL and method as per your ESP32 CAM's API
                String Surl = "http://" + signatureValue1 + ":8080/servo?cmd=" + command;
                try {
                    URL url = new URL(Surl);

                    HttpURLConnection huc = (HttpURLConnection) url.openConnection();
                    huc.setRequestMethod("GET");
                    huc.setConnectTimeout(1000 * 5);
                    huc.setReadTimeout(1000 * 5);
                    huc.setDoInput(true);
                    huc.connect();
                    int responseCode = huc.getResponseCode();
                    Log.d(TAG, "Servo command Response Code: " + responseCode);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return null;
            }
        }.execute();
    }


    private void GetRSSI() {
        rssi_handler.sendEmptyMessageDelayed(ID_RSSI, 500);

        String rssi_url = "http://" + signatureValue1 + ":80/RSSI";

        try {
            URL url = new URL(rssi_url);

            try {

                HttpURLConnection huc = (HttpURLConnection) url.openConnection();
                huc.setRequestMethod("GET");
                huc.setConnectTimeout(1000 * 5);
                huc.setReadTimeout(1000 * 5);
                huc.setDoInput(true);
                huc.connect();
                if (huc.getResponseCode() == 200) {
                    InputStream in = huc.getInputStream();

                    InputStreamReader isr = new InputStreamReader(in);
                    BufferedReader br = new BufferedReader(isr);
                    final String data = br.readLine();
                    if (!data.isEmpty()) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                rssi_text.setText(data);
                            }
                        });
                    }

                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
        }
    }

    private void VideoStream() {
        String stream_url = "http://" + signatureValue1 + ":81/stream";

        BufferedInputStream bis = null;
        FileOutputStream fos = null;
        try {

            URL url = new URL(stream_url);

            try {
                HttpURLConnection huc = (HttpURLConnection) url.openConnection();
                huc.setRequestMethod("GET");
                huc.setConnectTimeout(1000 * 5);
                huc.setReadTimeout(1000 * 5);
                huc.setDoInput(true);
                huc.connect();

                if (huc.getResponseCode() == 200) {
                    InputStream in = huc.getInputStream();

                    InputStreamReader isr = new InputStreamReader(in);
                    BufferedReader br = new BufferedReader(isr);

                    String data;

                    int len;
                    byte[] buffer;

                    while ((data = br.readLine()) != null) {
                        if (data.contains("Content-Type:")) {
                            data = br.readLine();

                            len = Integer.parseInt(data.split(":")[1].trim());

                            bis = new BufferedInputStream(in);
                            buffer = new byte[len];

                            int t = 0;
                            while (t < len) {
                                t += bis.read(buffer, t, len - t);
                            }

                            Bytes2ImageFile(buffer, getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/0A.jpg");

                            final Bitmap bitmap = BitmapFactory.decodeFile(getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/0A.jpg");

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    monitor.setImageBitmap(bitmap);
                                }
                            });

                        }


                    }
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        } catch (MalformedURLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (bis != null) {
                    bis.close();
                }
                if (fos != null) {
                    fos.close();
                }

                stream_handler.sendEmptyMessageDelayed(ID_CONNECT, 3000);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }

    private void Bytes2ImageFile(byte[] bytes, String fileName) {
        try {
            File file = new File(fileName);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(bytes, 0, bytes.length);
            fos.flush();
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateFlashButtonUI() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (flash_on_off) {
                    flash_button.setImageResource(R.drawable.ic_baseline_flashlight_on_24);
                } else {
                    flash_button.setImageResource(R.drawable.ic_baseline_flashlight_off_24);
                }
            }
        });
    }
}

