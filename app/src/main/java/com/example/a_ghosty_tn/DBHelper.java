package com.example.a_ghosty_tn;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;

public class DBHelper extends SQLiteOpenHelper {
    public static final String DBNAME ="login-test";
    public static final String TABLE_NAME="users";
    public static final String Table_Column_0_ID = "id";
    public static final String Table_Column_1_Name="username";
    public static final String Table_Column_2_Password="password";
    public static final String Table_Column_3_Email="email";
    public static final String Table_Column_4_Photo="photo";
    public static final String Table_Column_5_State="state";

    private Context context;
    public DBHelper(Context context) {
        super(context,DBNAME,null,1);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
                + Table_Column_0_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                + Table_Column_1_Name + " VARCHAR, "
                + Table_Column_2_Password + " VARCHAR, "
                + Table_Column_3_Email +" VARCHAR, "
                + Table_Column_4_Photo + " BLOB, "
                + Table_Column_5_State + " VARCHAR)";
        db.execSQL(CREATE_TABLE);
        }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("drop Table if exists users");
        onCreate(db);
    }

    private byte[] getBytesFromBitmap(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }

    public boolean insertData(String username, String password, String email, Bitmap photoBitmap, String state){
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(Table_Column_1_Name,username);
        contentValues.put(Table_Column_2_Password,password);
        contentValues.put(Table_Column_3_Email,email);
        byte[] photoBytes = getBytesFromBitmap(photoBitmap);
        contentValues.put(Table_Column_4_Photo, photoBytes);
        contentValues.put(Table_Column_5_State,state);
        long result = MyDB.insert(TABLE_NAME,null,contentValues);
        if(result == -1)
            return false;
        else
            return true;
    }


    public boolean checkUsername(String username) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("select * from users where username=?",new String[]{username} );
        if(cursor.getCount()>0)
            return true;
        else
            return false;

    }
    public boolean checkEmail(String email) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("select * from users where email=?",new String[]{email} );
        if(cursor.getCount()>0)
            return true;
        else
            return false;

    }

    public boolean checkUsernamePassword(String username,String password){
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("select * from users where username=? and password=? ",new String[]{username,password});
        if(cursor.getCount()>0){
            return true;
        }else
            return false;
    }

    public Cursor readStateData(){
        String state = context.getResources().getStringArray(R.array.Account_option)[2];
        String query = " SELECT * FROM "+TABLE_NAME+ " WHERE " + Table_Column_5_State+ " = ?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        if(db!=null)
            cursor = db.rawQuery(query,new String[]{state});
        return cursor;
    }

    public Cursor readData(String username){
        String query = " SELECT * FROM "+TABLE_NAME+ " WHERE " + Table_Column_1_Name + " = ?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        if(db!=null)
            cursor = db.rawQuery(query, new String[]{username});
        return cursor;
    }

    void updateData(String row_id, String name, String email, Bitmap image){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(Table_Column_1_Name,name);
        cv.put(Table_Column_3_Email,email);
        byte[] imageBytes = getBytesFromBitmap(image);
        cv.put(Table_Column_4_Photo, imageBytes);
        long res = db.update(TABLE_NAME,cv,"id=?",new String[]{row_id});
        if (res == -1){
            Toast.makeText(context, "FAILED TO UPDATE", Toast.LENGTH_SHORT).show();
        }
        else
            Toast.makeText(context, "UPDATED SUCCESSFULLY", Toast.LENGTH_SHORT).show();

    }


    void deleteData(String row_id){
        SQLiteDatabase db = this.getWritableDatabase();
        long res = db.delete(TABLE_NAME,"_ID=?",new String[]{row_id});
        if (res == -1){
            Toast.makeText(context, "FAILED TO DELETE", Toast.LENGTH_SHORT).show();
        }
        else
            Toast.makeText(context, "DELETED SUCCESSFULLY", Toast.LENGTH_SHORT).show();
    }


    void deleteAllData(){
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(" DELETE FROM "+TABLE_NAME);
    }
    void deleteAllStateData(){
        String state = context.getResources().getStringArray(R.array.Account_option)[2];
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, Table_Column_5_State + "=?", new String[]{state});
    }


}