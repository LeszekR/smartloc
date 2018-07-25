package com.dominik.testapplication;

/**
 * Klasa reprezentująca zczytywaną pozycję.
 * @author Dominik Kreński
 * @version 1.0
 * @since 19-09-2017
 */
public class Position {

    private long timestamp;
    private double longitude;
    private double latitude;

    /**
     * Inicjalizuje nową pozycję wartościami 0.
     */
    public Position() {
        timestamp = 0L;
        longitude = 0.0;
        latitude = 0.0;
    }

    /**
     * Inicjalizuje nową pozycję podanymi wartościami
     * @param timestamp czas systemowy (Unix timestamp)
     * @param longitude długość geograficzna
     * @param latitude szerokość geograficzna
     */
    public Position(long timestamp, double longitude, double latitude) {
        this.timestamp = timestamp;
        this.longitude = longitude;
        this.latitude = latitude;
    }

    /**
     * Ustawienie czasu systemowego.
     * @param timestamp czas systemowy
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Ustawienie długości geograficznej
     * @param longitude długość geograficzna
     */
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    /**
     * Ustawienie szerokości geograficznej
     * @param latitude szerokość geograficzna
     */
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    /**
     * Pobranie czasu systemowego.
     * @return long czas systemowy
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Pobranie długości geograficznej
     * @return double długość geograficzna
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Pobranie szerokości geograficznej
     * @return double szerokość geograficzna
     */
    public double getLatitude() {
        return latitude;
    }
}
