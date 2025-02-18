package com.example.a_ghosty_tn;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.PreferenceManager;

import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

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
import java.util.Objects;



/**
 * A simple {@link Fragment} subclass.
 * Use the {@link CameraFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class CameraFragment extends Fragment implements View.OnClickListener{

    private static final String TAG = "CameraFragment::";

    private HandlerThread stream_thread, flash_thread, rssi_thread, fetch_image_thread;
    private Handler stream_handler, flash_handler, rssi_handler, fetch_image_handler;
    private Button flash_button;
    private ImageView monitor;
   // private SwitchMaterial camOne,camTwo;
    private TextView rssi_text;
    //private ImageButton imgSettins;
    String signatureValue1;
    private final int ID_CONNECT = 200;
    private final int ID_FLASH = 201;
    private final int ID_RSSI = 202;
    private final int ID_FETCH_IMAGE = 203;
    private boolean flash_on_off = false;
    private boolean isStreaming = false;
    private HttpURLConnection huc;
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private Bitmap fetchedImage;
    Button fetchImageButton;
    FirebaseStorage storage = FirebaseStorage.getInstance();
    StorageReference storageRef = storage.getReference();
    FirebaseAuth firebaseAuth;
    FirebaseFirestore Fstore;
    public CameraFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment CameraFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static CameraFragment newInstance(String param1, String param2) {
        CameraFragment fragment = new CameraFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }




    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_camera, container, false);
        Fstore = FirebaseFirestore.getInstance();
        view.findViewById(R.id.connect).setOnClickListener(this);
        view.findViewById(R.id.flash).setOnClickListener(this);
        view.findViewById(R.id.fetch_image_button).setOnClickListener(this);
        flash_button = view.findViewById(R.id.flash);
        monitor = view.findViewById(R.id.monitor);

        //imgSettins = view.findViewById(R.id.settings);
        rssi_text = view.findViewById(R.id.rssi);
        firebaseAuth = FirebaseAuth.getInstance();
        //ip_text = findViewById(R.id.ip);

        //ip_text.setText("put your url of your cam here");

        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(getContext());

        // Fetch the text using the key
        signatureValue1 = sharedPreferences.getString("signature1", "Default Signature");


        stream_thread = new HandlerThread("http");
        stream_thread.start();
        stream_handler = new HttpHandler(stream_thread.getLooper());

        flash_thread = new HandlerThread("http");
        flash_thread.start();
        flash_handler = new HttpHandler(flash_thread.getLooper());

        rssi_thread = new HandlerThread("http");
        rssi_thread.start();
        rssi_handler = new HttpHandler(rssi_thread.getLooper());

        fetch_image_thread = new HandlerThread("fetch_image_thread");
        fetch_image_thread.start();
        fetch_image_handler = new HttpHandler(fetch_image_thread.getLooper());

        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {

            Intent intent = new Intent(getContext(),LandActivity.class);
            startActivity(intent);
        }

        return view;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.connect:
                if (!isStreaming) {
                    stream_handler.sendEmptyMessage(ID_CONNECT);
                    rssi_handler.sendEmptyMessage(ID_RSSI);
                }
                break;
            case R.id.flash:
                flash_handler.sendEmptyMessage(ID_FLASH);
                break;
            case R.id.fetch_image_button:
                fetch_image_handler.sendEmptyMessage(ID_FETCH_IMAGE);
                break;
            default:
                break;
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        stopStreaming();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isStreaming) {
            stream_handler.sendEmptyMessage(ID_CONNECT);
            rssi_handler.sendEmptyMessage(ID_RSSI);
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
                case ID_FETCH_IMAGE:
                    fetchImage();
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
        new FlashToggleTask().execute();
    }

    private void GetRSSI() {
        rssi_handler.sendEmptyMessageDelayed(ID_RSSI,500);

        String rssi_url = "http://" + signatureValue1+ ":80/RSSI";;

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
                        getActivity().runOnUiThread(new Runnable() {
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
        }catch (MalformedURLException e) {
            e.printStackTrace();
        }
    }





    private void VideoStream() {
        if(!isAdded()){
            return;
        }
        String stream_url = "http://" + signatureValue1 + ":81/stream";
        BufferedInputStream bis = null;
        FileOutputStream fos = null;
        try {
            URL url = new URL(stream_url);
            try {
                huc = (HttpURLConnection) url.openConnection();
                huc.setRequestMethod("GET");
                huc.setConnectTimeout(1000 * 5);
                huc.setReadTimeout(1000 * 5);
                huc.setDoInput(true);
                huc.connect();
                if (huc.getResponseCode() == 200) {
                    isStreaming = true;
                    InputStream in = huc.getInputStream();
                    InputStreamReader isr = new InputStreamReader(in);
                    BufferedReader br = new BufferedReader(isr);
                    String data;
                    int len;
                    byte[] buffer;
                    while ((data = br.readLine()) != null && isStreaming) {
                        if (data.contains("Content-Type:")) {
                            data = br.readLine();
                            len = Integer.parseInt(data.split(":")[1].trim());
                            bis = new BufferedInputStream(in);
                            buffer = new byte[len];
                            int t = 0;
                            while (t < len) {
                                t += bis.read(buffer, t, len - t);
                            }
                            // Null check before calling getActivity()
                            bytes2ImageFile(buffer, requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/0A.jpg");
                            final Bitmap bitmap = BitmapFactory.decodeFile(requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES) + "/0A.jpg");
                            getActivity().runOnUiThread(new Runnable() {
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



    private void bytes2ImageFile(byte[] bytes, String fileName)
    {
        try
        {
            File file = new File(fileName);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(bytes, 0, bytes.length);
            fos.flush();
            fos.close();
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private void fetchImage() {
        String imageUrl = "http://" + signatureValue1 + ":8080/capture"; // Use the correct endpoint
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.connect();

            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                InputStream inputStream = connection.getInputStream();
                Bitmap image = BitmapFactory.decodeStream(inputStream);
                connection.disconnect();

                if (image != null) {
                    // Save the Bitmap to a file with a unique filename
                    Uri imageUri = saveBitmapToFile(image);

                    if (imageUri != null) {
                        final StorageReference fileRef = storageRef.child("users/" + firebaseAuth.getCurrentUser().getUid() + "/stream_" + System.currentTimeMillis() + ".jpg");
                        fileRef.putFile(imageUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                            @Override
                            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                                fileRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                    @Override
                                    public void onSuccess(Uri uri) {
                                        // Handle the successful upload and get the download URL
                                    }
                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {
                                        Log.e("TASWIRRAA:::", e.getMessage());
                                    }
                                });
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Log.e("TASWIRRAA:::", e.getMessage());
                            }
                        });

                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                monitor.setImageBitmap(image);
                            }
                        });
                    } else {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(getContext(), "Failed to save image file", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } else {
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(getContext(), "Failed to fetch image", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            } else {
                connection.disconnect();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Uri saveBitmapToFile(Bitmap bitmap) {
        try {
            // Create a temporary file
            File tempFile = File.createTempFile("stream", ".jpg", getContext().getCacheDir());
            FileOutputStream out = new FileOutputStream(tempFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();
            return Uri.fromFile(tempFile);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }


    private void updateFlashButtonUI() {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (flash_on_off) {
                    flash_button.setText("Flash On");
                    flash_button.setBackground(ContextCompat.getDrawable(getContext(),R.drawable.round_btn_flash_on));
                } else {
                    flash_button.setText("Flash Off");
                    flash_button.setBackground(ContextCompat.getDrawable(getContext(),R.drawable.round_btn_flash_off));
                }
            }
        });
    }

    private void stopStreaming() {
        if (isStreaming && huc != null) {
            stream_handler.removeMessages(ID_CONNECT); // Remove any pending connect messages
            huc.disconnect(); // Disconnect HttpURLConnection
            isStreaming = false; // Reset streaming flag
            monitor.setImageBitmap(null); // Clear the ImageView
        }
    }





}