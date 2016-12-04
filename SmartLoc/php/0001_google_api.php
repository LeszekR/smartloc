<?php

function dajGoogleApi() {
    $klucz = "AIzaSyAtD3NOFgdMSa0fXIMeadMSsf-4yeOjubk";
    $adres = "https://maps.googleapis.com/maps/api/js";
    
    echo "<script>";
    echo file_get_contents($adres . "?key=" . $klucz);
    echo "</script>";
}

function dajMarkerClusterer() {
    $adres = "https://developers.google.com/maps/documentation/javascript/examples/markerclusterer/markerclusterer.js";
    echo "<script>";
    echo file_get_contents($adres);
    echo "</script>";
}