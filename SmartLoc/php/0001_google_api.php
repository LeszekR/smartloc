<?php

$klucz = "AIzaSyAtD3NOFgdMSa0fXIMeadMSsf-4yeOjubk";

$adres = "http://maps.googleapis.com/maps/api/js";
$geometria = "&sensor=false&v=3&libraries=geometry";

echo file_get_contents($adres . "?key=" . $klucz . $geometria);
