package com.example.a_ghosty_tn;

public class Robot {
    private  String ID;
    private String name;
    private String status;



    public Robot(String ID, String name, String status) {
        this.ID = ID;
        this.name = name;
        this.status = status;

    }

    public String getID(){
        return ID;
    }

    public String getName() {
        return name;
    }

    public String getStatus() {
        return status;
    }


}

