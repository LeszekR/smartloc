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

    routeMapMarkerManager.utworzGrupe("route", groupsIconsData.route);

    directionsService = new google.maps.DirectionsService();
}

//------------------------------------------------------------------------------
function drawRouteMap() {
    makeRouteMap();
    clearRoutePolyline();
    drawRoute();

    centerRouteMap();
    $("#wiadom_lista").click(unselectAllMessages);
}

//------------------------------------------------------------------------------
function centerRouteMap() {
    var bounds = new google.maps.LatLngBounds();

    for (var w in routeData['wiadomosci']) {
        var message = routeData['wiadomosci'][w];

        var locationId = getMessageLocationId(message);
        if (locationId == null) {
            continue;
        }

        var location = getLocationObject(locationId);

        if (location == null) {
            continue;
        }
        bounds.extend(location);
    }

    for (var a in routeData['adresy']) {
        var address = routeData['adresy'][a];

        var location = getLatLngObject(address);
        if (location == null) {
            continue;
        }
        bounds.extend(location);
    }

    for (var i in routeData['pozycje']) {
        var location = getLatLngObject(routeData['pozycje'][i]);
        if (location === null) {
            continue;
        }
        bounds.extend(location);
    }

    routeMap.fitBounds(bounds);
}

//------------------------------------------------------------------------------
function drawRoute() {
    routeMapMarkerManager.deleteAll();

    if (routeData['adresy'] !== "") {
        routeData['adresy'].sort(sortById);
        drawRoutePolyline();
        showRouteMarkers();
    }
}

//------------------------------------------------------------------------------
function showRouteMarkers() {
    if (routeData['adresy'] !== "") {
        for (var a in routeData['adresy'])
            newRouteAddrMarker(routeData['adresy'][a]);

        routeMapMarkerManager.centerAllMarkers();
    }
}

//------------------------------------------------------------------------------
function messageSender(message) {
    return (message.do_kier == "1" ? "spedytor" : "kierowca");
}

//------------------------------------------------------------------------------
function getMessageStatus(message) {
    if (message.c_poz != "") {
        return "przeczytana";
    }
    if (message.o_poz != "") {
        return "odebrana";
    }
    return "nadana";
}

//------------------------------------------------------------------------------
function getAddressType(adres) {
    return (adres.zal_rozl == "zal" ? "loading" : "unloading");
}

//------------------------------------------------------------------------------
function getAddressStatus(address) {
    return (address.status == "t" ? "visited" : "before");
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

    var correctPositions = [];
    for (i in routeData['pozycje'])
        if (getLatLngObject(routeData['pozycje'][i]) !== null)
            correctPositions[correctPositions.length] = routeData['pozycje'][i];

    var route = [];

    for (i in correctPositions) {
        var position = correctPositions[i];
        route[route.length] = getLatLngObject(position);
    }

    routeViewPolyline = new google.maps.Polyline({
        path: route,
        geodesic: true,
        strokeColor: routePrzejKolor,
        strokeOpacity: routePrzejPrzezrocz,
        strokeWeight: routePrzejGrubosc
    });

    routeViewPolyline.setMap(routeMap);


    // route to order addresses still unvisited by the truck
    var remainingAddresses = [];
    for (i in routeData['adresy'])
        if (getAddressStatus(routeData['adresy'][i]) != "visited")
            remainingAddresses[remainingAddresses.length] = routeData['adresy'][i];

    remainingAddresses.sort(addressesSortFunction);


    // TODO ==> obsłużyć brak ostatniej znanej pozycji - tu teraz jest PROWIZORKA
    var lastKnownPosition;
    if (correctPositions.length > 0)
        lastKnownPosition = getLatLngObject(correctPositions[correctPositions.length - 1]);
    else
        lastKnownPosition = getLatLngObject(routeData['adresy'][0]);
    //----------------------------------------------------


    var waypoints = remainingAddresses.slice(0, remainingAddresses.length - 1)
    for (i in waypoints) {
        waypoints[i] = {
            location: getLatLngObject(waypoints[i]),
            stopover: true,
        };
    }

    var data = {
        origin: lastKnownPosition,
        waypoints: waypoints,
        destination: getLatLngObject(remainingAddresses[remainingAddresses.length - 1]),
        travelMode: 'DRIVING'
    };


//    directionsService.route(data, function (result, status) {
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
        else {
            remainingRouteViewPolyline = null;
        }
    });

}

//------------------------------------------------------------------------------
function getMessageLocationId(message) {
    if (message.do_kier == "1") {
        if (message.c_poz != "") {
            return message.c_poz;
        }
        if (message.o_poz != "") {
            return message.o_poz;
        }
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
function sortById(a, b) {
    if (a.t != b.t)
        return parseInt(a.t) - parseInt(b.t);

    return parseInt(a.id) - parseInt(b.id);
}

//------------------------------------------------------------------------------
function addressesSortFunction(a, b) {
    return parseInt(a.kolejn) - parseInt(b.kolejn);
}

//------------------------------------------------------------------------------
function newMapMessage(message, index) {

    var locationId = getMessageLocationId(message);
    if (locationId == null)
        return;

    var location = getLocationObject(locationId);
    if (location == null)
        return;

    var id = "W" + message.id_wiad;

//    var markerOptions = markerIconsData.route.message;
//
//    var mainIcon = markerOptions._default;
//    var iconSelected = markerOptions.selected;
//
//    var marker = new Marker(id, location, routeMap, mainIcon, iconSelected, $($(".wiadomosc>*")[index]));

    var marker = new MarkerRouteMsg(id, location, $($(".wiadomosc>*")[index]));

    marker.setData({
        typ: "message",
        message: message,
    });

    routeMapMarkerManager.addMarker(marker);
    routeMapMarkerManager.addMarkerToGroup(marker, "route", "message");
}

//------------------------------------------------------------------------------
function messageMapUpdate(message, index) {
    routeMapMarkerManager.deleteMarker("W" + message.id);
    newMapMessage(message, index);
}

//------------------------------------------------------------------------------
function newRouteAddrMarker(address) {

    var location = getLatLngObject(address);
    if (location === null)
        return;

    var id = "A" + address.id;

    var typ = getAddressType(address);

//    var iconParams = markerIconsData.route[typ][getAddressStatus(address)];
//    var mainIconData = iconParams._default;
//    var selectedIconData = iconParams.selected;
//
//    var marker = new Marker(id, location, routeMap, mainIconData, selectedIconData, null);

    var marker = new MarkerRouteAddr(id, location, typ, address.status);

    marker.setData({
        typ: typ,
        adres: address
    });

    routeMapMarkerManager.addMarker(marker);
    routeMapMarkerManager.addMarkerToGroup(marker, "route", typ);
}

//------------------------------------------------------------------------------
//function routeAddressUpdate(address, index) {
function routeAddressUpdate(address) {
    routeMapMarkerManager.deleteMarker("A" + address.id);
//    newRouteAddrMarker(address, index);
    newRouteAddrMarker(address);
}
