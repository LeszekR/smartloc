<?php


$key = 'AIzaSyBft-RRY2hQZ2XlX6vwhv7poBUuS0jfFXs';

$data = array(
	'to' => '/topics/deliveries',
	'data' => array(
		'message' => '',
	)
);

$s = curl_init(); 

curl_setopt($s, CURLOPT_URL, 'https://fcm.googleapis.com/fcm/send'); 
curl_setopt($s, CURLOPT_HTTPHEADER, array('Content-Type:application/json', 'Authorization:key='.$key));
curl_setopt($s, CURLOPT_RETURNTRANSFER, true); 

curl_setopt($s, CURLOPT_POST, true); 
curl_setopt($s, CURLOPT_POSTFIELDS, json_encode($data)); 

$output = curl_exec($s); 
$status = curl_getinfo($s,CURLINFO_HTTP_CODE); 
curl_close($s); 

$response = json_decode($output);
echo $response->message_id;
