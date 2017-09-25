var routeMap;
var routeMapMarkerManager;

var directionsService;
var routeViewPolyline = null;
var remainingRouteViewPolyline = null;


//------------------------------------------------------------------------------
function makeRouteMap() {
    if (routeMap !== undefined)
        return;

    routeMap = createMap($("#trasa_mapa"));
    routeMapMarkerManager = new MarkerManager(routeMap);

    routeMapMarkerManager.addEventListener("selected", setRouteMarkerSelection);
    routeMapMarkerManager.addEventListener("deselected", unsetRouteMarkerSelection);

    routeMapMarkerManager.addEventListener("mouseenter", showRoutePointDataWindow, "marker");
//    routeMapMarkerManager.addEventListener("click", showRoutePointDataWindow, "marker");
    routeMapMarkerManager.addEventListener("mouseout", hideRoutePointDataWindow, "marker");
    routeMapMarkerManager.addEventListener("rightclick", showAddrStatusWindow, "marker");

    routeMapMarkerManager.addEventListenerGrup("mouseenter", showRoutePointsGroupDataWindow);
    routeMapMarkerManager.addEventListenerGrup("click", showRoutePointsGroupDataWindow);
    routeMapMarkerManager.addEventListenerGrup("mouseout", hideRoutePointDataWindow);

    routeMapMarkerManager.makeGroupLayer("route", groupsIconsData.route);

    directionsService = new google.maps.DirectionsService();
}

//------------------------------------------------------------------------------
function drawRouteMap() {
    makeRouteMap();
    drawRoute();
    centerRouteMap();
    $("#wiadom_lista").click(unselectAllMessages);
}

//------------------------------------------------------------------------------
function drawRoute() {
    routeMapMarkerManager.deleteAll();

    clearRoutePolyline();

    if (routeData['adresy'] !== "") {
        routeData['adresy'].sort(sortAddress);
        drawRoutePolyline();

        for (var a in routeData['adresy'])
            newRouteAddrMarker(routeData['adresy'][a]);

        routeMapMarkerManager.centerAllMarkers();
    }
}

//------------------------------------------------------------------------------
function clearRoutePolyline() {
    if (routeViewPolyline !== null)
        routeViewPolyline.setMap(null);

    if (remainingRouteViewPolyline !== null)
        remainingRouteViewPolyline.setMap(null);
}

//------------------------------------------------------------------------------
function drawRoutePolyline() {
    if (routeData['pozycje'].length === 0 && routeData['adresy'].length === 0)
        return;
    var coveredRoute = drawCoveredRoute();
    drawRemainingRoute(coveredRoute);
}

//------------------------------------------------------------------------------
// Draws polyline of the route part ALREADY COVERED by the truck
function drawCoveredRoute() {
    var route = [];
    var latLng;

// TODO: odkomentować jeśli z jakichś przyczyn dane nie będą prawidłowo posortowane
// Obecnie sortowanie wykonuje SQL do bazy i w takiej kolejności pozycje i adresy powinny
// wylądować tu w tablicach.
// 
//    routeData['pozycje'].sort(sortPositByTime);
    for (i in routeData['pozycje']) {
        latLng = getLatLngObject(routeData['pozycje'][i]);
        if (latLng !== null)
            route[route.length] = latLng;
    }

    if (route.length > 0) {
        routeViewPolyline = new google.maps.Polyline({
            path: route,
            geodesic: true,
            strokeColor: routePrzejKolor,
            strokeOpacity: routePrzejPrzezrocz,
            strokeWeight: routePrzejGrubosc
        });
        routeViewPolyline.setMap(routeMap);
    }
    return route;
}

//------------------------------------------------------------------------------
// Draws polyline of the route part NOT COVERED yet by the truck
function drawRemainingRoute(coveredRoute) {

    var adrs = routeData['adresy'];

// TODO: odkomentować jeśli z jakichś przyczyn dane nie będą prawidłowo posortowane
// Obecnie sortowanie wykonuje SQL do bazy i w takiej kolejności pozycje i adresy powinny
// wylądować tu w tablicach.
// 
    //    adrs.sort(addressSortFunction);

    // gathering of:
    // - the remaining part of the route
    // - the last known truck location (or if unknown - the beginning of the route)
    var lastVisited;
    var remainingAdrs = [];

    for (i in adrs)
        if (getAddressStatus(adrs[i]) === "visited")
            lastVisited = i;
        else
            remainingAdrs[remainingAdrs.length] = getLatLngObject(adrs[i]);


    // there is no address left to visit - the route has been completed
    if (remainingAdrs.length === 0)
        return;
    


    // settting the beginning of the remaining route polyline
    var lastKnownPosition;

    if (coveredRoute.length > 0)
        lastKnownPosition = coveredRoute[coveredRoute.length - 1];

    else if (remainingAdrs.length === 1)
        return;

    else if (lastVisited === remainingAdrs.length - 1)
        return;

    else if (lastVisited !== undefined) {
        lastKnownPosition = getLatLngObject(remainingAdrs[lastVisited]);
        remainingAdrs.splice(0, lastVisited + 1);
    }
    else {
        lastKnownPosition = remainingAdrs[0];
        remainingAdrs.splice(0, 1);
    }



    // drawing the polyline on the map
    var waypoints = [];
    if (remainingAdrs.length > 1)
        for (var i = 0; i < remainingAdrs.length - 1; i++)
            waypoints[i] = {
                location: remainingAdrs[i],
                stopover: true,
            };

    var data = {
        origin: lastKnownPosition,
        waypoints: waypoints,
        destination: remainingAdrs[remainingAdrs.length - 1],
        travelMode: 'DRIVING'
    };

    directionsService.route(data, function (result) {
        if (result.routes[0] !== undefined) {
            remainingRouteViewPolyline = new google.maps.Polyline({
                path: result.routes[0].overview_path,
                geodesic: true,
                strokeColor: routeNiePrzejKolor,
                strokeOpacity: routeNiePrzejPrzezrocz,
                strokeWeight: routeNiePrzejGrubosc
            });

            remainingRouteViewPolyline.setMap(routeMap);
        }
        else
            remainingRouteViewPolyline = null;
    });
}

//------------------------------------------------------------------------------
function centerRouteMap() {
    var bounds = new google.maps.LatLngBounds();

    var message, locationId, location, address;
//    var minLat, minLng, maxLat, maxLng;

    for (var w in routeData['wiadomosci']) {
        message = routeData['wiadomosci'][w];

        locationId = getMessageLocationId(message);
        if (locationId === null)
            continue;

        location = getLocationObject(locationId);
        if (location === null)
            continue;

        bounds.extend(location);
    }


    for (var a in routeData['adresy']) {
        address = routeData['adresy'][a];

        location = getLatLngObject(address);
        if (location === null)
            continue;

        bounds.extend(location);
    }


    for (var i in routeData['pozycje']) {
        var location = getLatLngObject(routeData['pozycje'][i]);
        if (location === null)
            continue;

        bounds.extend(location);
    }

//    routeMap.fitBounds(bounds);
    setMapBounds(routeMap, bounds);
}

//------------------------------------------------------------------------------
function messageSender(message) {
    return (message.do_kier == "1" ? "spedytor" : "kierowca");
}

//------------------------------------------------------------------------------
function getMessageStatus(message) {
    if (message.c_poz !== "")
        return "przeczytana";

    if (message.o_poz !== "")
        return "odebrana";

    return "nadana";
}

//------------------------------------------------------------------------------
function getAddressType(adres) {
    return (adres.zal_rozl === "zal" ? "loading" : "unloading");
}

//------------------------------------------------------------------------------
function getAddressStatus(address) {
    return (address.status === "t" ? "visited" : "before");
}

//------------------------------------------------------------------------------
function getMessageLocationId(message) {
    if (message.do_kier == "1") {
        if (message.c_poz != "")
            return message.c_poz;

        if (message.o_poz != "")
            return message.o_poz;
    }
    return message.n_poz;
}

//------------------------------------------------------------------------------
function setRouteMarkerSelection(marker) {
    if (marker.getData().typ != "message") {
        return;
    }
    marker.getDomNode().addClass("wybrany");
    przewinDoElementu(marker.getDomNode(), $("#wiadom_lista"));
    routeMapMarkerManager.centerOnMarker(marker);
}

//------------------------------------------------------------------------------
function unsetRouteMarkerSelection(marker) {
    if (marker.getData().typ != "message") {
        return;
    }
    marker.getDomNode().removeClass("wybrany");
}

//------------------------------------------------------------------------------
function unselectAllMessages(e) {
    if ($(e.target).is("#wiadom_lista")) {
        routeMapMarkerManager.deselectAll();
    }
}

//------------------------------------------------------------------------------
function showRoutePointDataWindow(marker) {
    var data = prepareRouteData([marker]);

    var delay;
    if (marker.getData().typ == "message")
        delay = czas_opozn_dymkow_mapy_wiad;
    else
        delay = czas_opozn_dymkow_mapy_adres;

//    routeMapMarkerManager.showMarkerInformation(marker, data, delay);

    var tooltipWindow = tworzOknoDaneTrasy(data);
    routeMapMarkerManager.showMarkerInformation(marker, tooltipWindow, delay);
}

//------------------------------------------------------------------------------
function showRoutePointsGroupDataWindow(grupa) {
    var data = prepareRouteData(grupa.getAllMarkers());
    var tooltipWindow = tworzOknoDaneTrasy(data);
    routeMapMarkerManager.showMarkerInformation(grupa, tooltipWindow, czas_opozn_dymkow_mapy_wiad);
}

//------------------------------------------------------------------------------
function hideRoutePointDataWindow() {
    routeMapMarkerManager.hideMarkerInformation();
}

//------------------------------------------------------------------------------
function prepareRouteData(markers) {
    var data = [];
    var marker;

    for (var i in markers) {
        marker = markers[i];

        if (marker.getData().typ == "message")
            data[i] = marker.getData().message;
        else
            data[i] = marker.getData().adres;

        data[i].typ = marker.getData().typ;
    }

    return data;
//    return tworzOknoDaneTrasy(data);
}

//------------------------------------------------------------------------------
function sortPositByTime(a, b) {
    if (a.t != b.t)
        return parseInt(a.t) - parseInt(b.t);

    return parseInt(a.id) - parseInt(b.id);
}

//------------------------------------------------------------------------------
function sortAddress(a, b) {
    if (a.zal_rozl !== b.zal_rozl)
        return a.zal_rozl === 'zal' ? -1 : 1;
    return parseInt(a.kolejn) - parseInt(b.kolejn);
}

//------------------------------------------------------------------------------
//function newMapMessage(message, index) {
function newMapMessage(msgData, msgNode) {

    var locationId = getMessageLocationId(msgData);
    if (locationId == null)
        return;

    var location = getLocationObject(locationId);
    if (location == null)
        return;

    var id = "W" + msgData.id_wiad;

//    var marker = new MarkerRouteMsg(id, location, $($(".wiadomosc>*")[index]));
    var marker = new MarkerRouteMsg(id, location, msgNode);

    marker.setData({
        typ: "message",
        message: msgData,
    });

    routeMapMarkerManager.addMarker(marker);
    routeMapMarkerManager.addMarkerToGroup(marker, "route");
}

//------------------------------------------------------------------------------
//function messageMapUpdate(message, index) {
function messageMapUpdate(msgData, msgNode) {
    routeMapMarkerManager.deleteMarker("W" + msgData.id);
//    newMapMessage(msgData, index);
    newMapMessage(msgData, msgNode);
}

//------------------------------------------------------------------------------
function newRouteAddrMarker(address) {

    var location = getLatLngObject(address);
    if (location === null)
        return;

    var id = "A" + address.id;
    var typ = getAddressType(address);

    var marker = new MarkerRouteAddr(id, location, typ, address.status);

    marker.setData({
        typ: typ,
        adres: address
    });

    routeMapMarkerManager.addMarker(marker);
//    routeMapMarkerManager.addMarkerToGroup(marker, "route", typeId);
    routeMapMarkerManager.addMarkerToGroup(marker, "route");
}

//------------------------------------------------------------------------------
function routeAddressUpdate(address) {
    routeMapMarkerManager.deleteMarker("A" + address.id);
    newRouteAddrMarker(address);
}
