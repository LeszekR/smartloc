<?php

$klucz = "AIzaSyAtD3NOFgdMSa0fXIMeadMSsf-4yeOjubk";

//$picPath = "http://maps.googleapis.com/maps/api/js";
$picPath = "https://maps.googleapis.com/maps/api/js";
$geometria = "&sensor=false&v=3&libraries=geometry";

echo file_get_contents($picPath . "?key=" . $klucz . $geometria);
?>