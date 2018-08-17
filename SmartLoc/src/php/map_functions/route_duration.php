<?php

//------------------------------------------------------------------------------
function newRouteDuration($samochod_id) {

    // one truck may be assigned to more orders than one
    $orders = selTruckOrders($samochod_id);

    if ($orders) {
        $lastPosition = selLastPosition($samochod_id);

        foreach ($orders as $ord) {
            $nextStop = selNextStop($ord['nr_zlec_naszego']);
            $time = getRouteDuration($lastPosition, $nextStop);

            // substract time that passed since recording of the last position
//            $time -= (time() - $lastPosition['ost_poz_c']);
            // update expected time to the next order point in database
            if ($time > -1) {
                updRouteDuration($time, $ord['nr_zlec_naszego']);
            }
        }
    }
}

//------------------------------------------------------------------------------
function getRealDriverTime($time, $distance) {
    return $time;
}

//------------------------------------------------------------------------------
/* getRouteDuration - returns time in seconds needed to drive from $from to $to
 * from/to - arrays with two fields - lat and lng
 * realDriverTime - boolean flat enabling the use of getRealDriverTime
 */
function getRouteDuration($from, $to, $realDriverTime = false) {
    $results = getRawRouteData($from, $to);

    $leg = $results->route->leg;
    if ($leg == null) {
        return -1;
    }    

    $time = $leg->duration->value;

    if ($realDriverTime) {
        $distance = $leg->distance->value;
        return getRealDriverTime($time, $distance);
    }
    return $time;
}

//------------------------------------------------------------------------------
function getRawRouteData($from, $to) {
    $url = 'http://maps.googleapis.com/maps/api/directions/xml';
    $url .= '?origin=' . $from['lat'] . ',' . $from['lng'];
    $url .= '&destination=' . $to['lat'] . ',' . $to['lng'];
    $url .= '&sensor=false';

    $s = curl_init();

    curl_setopt($s, CURLOPT_URL, $url);
    curl_setopt($s, CURLOPT_RETURNTRANSFER, true);

    $routeData = curl_exec($s);
    $status = curl_getinfo($s, CURLINFO_HTTP_CODE);
    curl_close($s);

    return new SimpleXMLElement($routeData);
}
