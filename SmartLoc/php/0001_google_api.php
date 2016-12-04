<?php

function dajGoogleApi() {
    $klucz = "AIzaSyAtD3NOFgdMSa0fXIMeadMSsf-4yeOjubk";
    $adres = "http://maps.googleapis.com/maps/api/js";
    
    echo "<script>";
    echo file_get_contents($adres . "?key=" . $klucz);
    echo "</script>";
}
