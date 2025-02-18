package com.example.a_ghosty_tn;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ThermalFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ThermalFragment extends Fragment {
    private static final String TAG = "Bluetooth";
    private BluetoothAdapter btAdapter = null;
    private static final int REQUEST_ENABLE_BT = 1;
    private OutputStream outStream = null;
    private BluetoothSocket btSocket = null;
    private InputStream inStream = null;
    // Insert your bluetooth devices MAC address
    //private static String address = "C8:F0:9E:F2:DC:AE";
    String signatureValue1;
    //private static String address = "98:D3:31:50:20:83";
    // Well known SPP UUID
    private static final UUID MY_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    public static byte[] DataTable = new byte[68];
    private Context mContext;
    private boolean BT_Connect = false;
    private boolean enabled = false;
    private CanvasView customCanvas;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public ThermalFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment ThermalFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static ThermalFragment newInstance(String param1, String param2) {
        ThermalFragment fragment = new ThermalFragment();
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
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context; // Store the context reference when the fragment is attached
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mContext = null; // Release the context reference when the fragment is detached
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        if (getActivity() != null) {
            getActivity().setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }

        View view =  inflater.inflate(R.layout.fragment_thermal, container, false);
        new MyThread().start();
        customCanvas = (CanvasView) view.findViewById(R.id.signature_canvas);
        btAdapter = BluetoothAdapter.getDefaultAdapter();
        checkBTState();
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(getContext());
        signatureValue1 = sharedPreferences.getString("signature2", "Default Signature");
        Button button1 = view.findViewById(R.id.button1);
        Button button2 = view.findViewById(R.id.button2);
        Button button3 = view.findViewById(R.id.button3);
        Button button4 = view.findViewById(R.id.button4);

        // Set OnClickListener for buttons
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendData("b");
            }
        });

        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendData("c");
            }
        });

        button3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               sendData("d");
            }
        });

        button4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendData("e");
            }
        });

        return view;

    }


    @Override
    public void onResume() {
        super.onResume();
        mContext=getContext();
        if (BT_Connect && mContext!=null) {
            Start_BT();
        }

    }


    @Override
    public void onPause() {
        super.onPause();

        stopBT();

    }


    private class MyThread extends Thread {
        @Override
        public void run() {
            while (!Thread.currentThread().isInterrupted()) {
                if (enabled && BT_Connect) {
                    filltable();
                    customCanvas.postInvalidate();
                    updateTextViews(); // Move UI update logic here
                } else {
                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException e1) {
                        e1.printStackTrace();
                    }
                    Start_BT();
                }
            }
        }

        private void updateTextViews() {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (getView() != null) {
                        TextView t1 = getView().findViewById(R.id.textView1);
                        TextView t2 = getView().findViewById(R.id.textView2);
                        if (t1 != null && t2 != null) {
                            t1.setText(String.valueOf(DataTable[64]) + " �C");
                            t2.setText(String.valueOf(DataTable[65]) + " �C");
                        }
                    }
                }
            });
        }
    }

    private void stopBT() {
        BT_Connect = false;
        Log.d(TAG, "...Stopping Bluetooth operations...");
        if (outStream != null) {
            try {
                outStream.flush();
            } catch (IOException e) {
                errorExit("Fatal Error", "Failed to flush output stream: " + e.getMessage());
            }
        }
        try {
            btSocket.close();
        } catch (IOException e) {
            errorExit("Fatal Error", "Failed to close socket: " + e.getMessage());
        }
    }


    private void Start_BT() {

        if (mContext == null) {
            Log.e(TAG, "Context is null");
            return;
        }

        // BLUETOOTH
        Log.d(TAG, "...Start_BT - Attempting client connect...");

        // Set up a pointer to the remote node using it's address.

        if (ActivityCompat.checkSelfPermission(getContext(), android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        Set<BluetoothDevice> pairedDevices = btAdapter.getBondedDevices();
        if (pairedDevices.size() > 0) {
            for (BluetoothDevice device : pairedDevices) {
                if (ActivityCompat.checkSelfPermission(getContext(), android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                String devicename = device.getName();
                String macAddress = device.getAddress();
                if (devicename.equals("Thermo Camera")) signatureValue1 = macAddress;
            }
        }

        BluetoothDevice device = btAdapter.getRemoteDevice(signatureValue1);


        // Two things are needed to make a connection:
        //   A MAC address, which we got above.
        //   A Service ID or UUID.  In this case we are using the
        //     UUID for SPP.


        try {
            btSocket = device.createInsecureRfcommSocketToServiceRecord(MY_UUID);
        } catch (IOException e) {
            errorExit("Fatal Error", "In onResume() and socket create failed: " + e.getMessage() + ".");
        }

        // Discovery is resource intensive.  Make sure it isn't going on
        // when you attempt to connect and pass your message.
        btAdapter.cancelDiscovery();

        // Establish the connection.  This will block until it connects.
        Log.d(TAG, "...Connecting to Remote...");


        try {
            btSocket.connect();
            Log.d(TAG, "...Connection established and data link opened...");
        } catch (IOException e) {
            try {
                btSocket.close();
            } catch (IOException e2) {
                errorExit("Fatal Error", "In onResume() and unable to close socket during connection failure" + e2.getMessage() + ".");
            }
            //Toast.makeText(this,"Bluetooth device not found!", Toast.LENGTH_SHORT).show();
            //finish();
            return;
        }

        // Create a data stream so we can talk to server.
        Log.d(TAG, "...Creating Socket...");
        BT_Connect = true;

        try {
            outStream = btSocket.getOutputStream();
        } catch (IOException e) {
            errorExit("Fatal Error", "In onResume() and output stream creation failed:" + e.getMessage() + ".");
        }

        try {
            inStream = btSocket.getInputStream();
        } catch (IOException e) {
            errorExit("Fatal Error", "In onResume() and input stream creation failed:" + e.getMessage() + ".");
        }

        try {
            while (inStream.available() != 0) {
                try {
                    inStream.read();
                } catch (IOException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        enabled = true;

    }

    /*@Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }*/

    private void filltable() {

        int timeout = 0;
        int maxTimeout = 100; // leads to a timeout of 3 seconds
        int j = 0;
        boolean dataOK = true;


        sendData("a");

        try {
            while ((inStream.available()) == 0 && timeout < maxTimeout) {
                timeout++;
                // throws interrupted exception
                try {
                    Thread.sleep(10); //250
                } catch (InterruptedException e1) {
                    onPause();
                    e1.printStackTrace();
                }
            }
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }


        try {
            Thread.sleep(70); //100
        } catch (InterruptedException e1) {
            e1.printStackTrace();
        }


        for (j = 0; j < 68; j++) {
            try {
                if (inStream.available() > 0) {
                    DataTable[j] = (byte) inStream.read();
                } else {
                    Log.d(TAG, String.valueOf(j) + " adat j�tt meg a 68-b�l!");
                    if (j == 0) {
                        BT_Connect = false;
                        //onPause();
                    }
                    dataOK = false;
                }
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

        }


        if (!dataOK) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e1) {
                e1.printStackTrace();
            }
            try {
                while (inStream.available() > 0) j = inStream.read();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }


    }


    private void checkBTState() {
        // Check for Bluetooth support and then check to make sure it is turned on

        // Emulator doesn't support Bluetooth and will return null
        if (btAdapter == null) {
            errorExit("Fatal Error", "Bluetooth Not supported. Aborting.");
        } else {
            if (btAdapter.isEnabled()) {
                Log.d(TAG, "...Bluetooth is enabled...");
            } else {
                //Prompt user to turn on Bluetooth
                @SuppressWarnings("static-access")
                Intent enableBtIntent = new Intent(btAdapter.ACTION_REQUEST_ENABLE);
                if (ActivityCompat.checkSelfPermission(getContext(), android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            }
        }
    }


    private void errorExit(String title, String message){
        new Handler(Looper.getMainLooper()).post(() -> {
            Toast.makeText(requireActivity().getBaseContext(), title + " - " + message, Toast.LENGTH_SHORT).show();
            requireActivity().finish();
        });
    }


    public void sendData(String message) {
        if (outStream == null) {
            Log.e(TAG, "OutputStream is null. Cannot send data.");
            return;
        }
        byte[] msgBuffer = message.getBytes();

        //Log.d(TAG, "...Sending data: " + message + "...");

        try {
            outStream.write(msgBuffer);
        } catch (IOException e) {
            String msg = "In onResume() and an exception occurred during write: " + e.getMessage();
            if (signatureValue1.equals("00:00:00:00:00:00"))
                msg = msg + ".\n\nUpdate your server address from 00:00:00:00:00:00 to the correct address on line 37 in the java code";
            msg = msg +  ".\n\nCheck that the SPP UUID: " + MY_UUID.toString() + " exists on server.\n\n";

            errorExit("Fatal Error", msg);
        }

    }


    public static byte get_point(int s){
        return (DataTable[s]);
    }

    public static byte[] get_pixs() {
        return (DataTable);
    }


}