package com.dominik.testapplication;

/**
 * Created by dominik on 19.09.17.
 */

public class Position {

    private long timestamp;
    private double longitude;
    private double latitude;

    public Position() {
        timestamp = 0L;
        longitude = 0.0;
        latitude = 0.0;
    }

    public Position(long timestamp, double longitude, double latitude) {
        this.timestamp = timestamp;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }
}
