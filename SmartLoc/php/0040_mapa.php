<?php

function getRealDriverTime($time, $distance){
	return $time;
}

/* getRouteDuration - returns time in seconds needed to drive from $from to $to
 * from/to - arrays with two fields - lat and lng
 * realDriverTime - boolean flat enabling the use of getRealDriverTime
 */

function getRouteDuration($from, $to, $realDriverTime=false){
    $results = getRawRouteData($from, $to);
    
	$time = $results->route->leg->duration->value;

	if ($realDriverTime){
		$distance = $results->route->leg->distance->value;
		return getRealDriverTime($time, $distance);
	}
	return $time;
}

function getRawRouteData($from, $to){
	$url = 'http://maps.googleapis.com/maps/api/directions/xml';
	$url .= '?origin='.$from['lat'].','.$from['lng'];
	$url .= '&destination='.$to['lat'].','.$to['lng'];
	$url .= '&sensor=false';
	
    $s = curl_init();

    curl_setopt($s, CURLOPT_URL, $url);
    curl_setopt($s, CURLOPT_RETURNTRANSFER, true);

    $routeData = curl_exec($s);
    $status = curl_getinfo($s, CURLINFO_HTTP_CODE);
    curl_close($s);
    
    return new SimpleXMLElement($routeData);
}

echo getRouteDuration(array('lat'=>'52.2207407', 'lng'=>'20.9588839'), array('lat'=>'52.1417079', 'lng'=>'21.2885052'));
