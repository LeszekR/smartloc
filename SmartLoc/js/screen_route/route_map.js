var routeMap;
var routeMapMarkerManager;

var directionsService;
var routeViewPolyline = null;
var remainingRouteViewPolyline = null;

//------------------------------------------------------------------------------
function showRouteMap(order) {
    if (routeMap == undefined) {
        routeMap = createMap($("#trasa_mapa"));
        routeMapMarkerManager = new MarkerManager(routeMap);

        routeMapMarkerManager.addEventListener("selected", setRouteMarkerSelection);
        routeMapMarkerManager.addEventListener("deselected", unsetRouteMarkerSelection);

        routeMapMarkerManager.addEventListener("mouseenter", showRoutePointDataWindow, "marker");
        routeMapMarkerManager.addEventListener("click", showRoutePointDataWindow, "marker");
        routeMapMarkerManager.addEventListener("mouseout", hideRoutePointDataWindow, "marker");

        routeMapMarkerManager.addEventListenerGrup("mouseenter", showRoutePointsGroupDataWindow);
        routeMapMarkerManager.addEventListenerGrup("click", showRoutePointsGroupDataWindow);
        routeMapMarkerManager.addEventListenerGrup("mouseout", hideRoutePointDataWindow);

        routeMapMarkerManager.utworzGrupe("route", groupsIconsData.route);

        directionsService = new google.maps.DirectionsService();
    }
    drawRoute(order);
    centerRouteMap();
    $("#wiadom_lista").click(unselectAllMessages);
    dodajAkcjeMapyTrasy();
}

//------------------------------------------------------------------------------
function refreshRouteMap(order, locationsDataDelta) {
    if (!isDeltaEmpty(locationsDataDelta)) {

        if (dane_adr !== "") {
            var addressesList = dane_adr;
            addressesList.sort(addressesDateIdSortFunction);

            drawRoutePolyline(addressesList, order);
        }
    }
}

//------------------------------------------------------------------------------
function centerRouteMap() {
    var bounds = new google.maps.LatLngBounds();

    for (var w in dane_wiad) {
        var message = dane_wiad[w];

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

    for (var a in dane_adr) {
        var address = dane_adr[a];

        var location = getLatLngObject(address);
        if (location == null) {
            continue;
        }
        bounds.extend(location);
    }

    for (var i in dane_poz) {
        var location = getLatLngObject(dane_poz[i]);
        if (location == null) {
            continue;
        }
        bounds.extend(location);
    }

    routeMap.fitBounds(bounds);
}

//------------------------------------------------------------------------------
function drawRoute(order) {
    var addressesList = dane_adr;

    routeMapMarkerManager.deleteAll();

    if (addressesList !== "") {
        addressesList.sort(addressesDateIdSortFunction);
        drawRoutePolyline(addressesList, order);
        showRouteMarkers(addressesList, order);
    }
}

//------------------------------------------------------------------------------
function showRouteMarkers(addressesList, order) {
    if (addressesList !== "") {
        for (var a in addressesList) {
            var address = addressesList[a];
            newRouteAddress(address, a);
        }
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
    return (adres.zal_rozl == "zal" ? "loadingPoint" : "unloadingPoint");
}

//------------------------------------------------------------------------------
function getAddressStatus(address) {
    return (address.status == "t" ? "visited" : "_default");
}

//------------------------------------------------------------------------------
function drawRoutePolyline(addressesList, order) {

    if (dane_poz.length === 0 && addressesList.length === 0)
        return;


    // truck route covered up till now
    if (routeViewPolyline != null) {
        routeViewPolyline.setMap(null);
        if (remainingRouteViewPolyline != null) {
            remainingRouteViewPolyline.setMap(null);
        }
    }

    var correctPositions = [];
    for (i in dane_poz) {
        if (getLatLngObject(dane_poz[i]) != null) {
            correctPositions[correctPositions.length] = dane_poz[i];
        }
    }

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
    for (i in addressesList) {
        if (getAddressStatus(addressesList[i]) != "visited") {
            remainingAddresses[remainingAddresses.length] = addressesList[i];
        }
    }
    remainingAddresses.sort(addressesSortFunction);


    // TODO ==> obsłużyć brak ostatniej znanej pozycji - tu teraz jest PROWIZORKA
    var lastKnownPosition;
    if (correctPositions.length > 0)
        lastKnownPosition = getLatLngObject(correctPositions[correctPositions.length - 1]);
    else
        lastKnownPosition = getLatLngObject(dane_adr[0]);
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


    directionsService.route(data, function (result, status) {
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

    if (marker.getData().typ == "message") {
        delay = czas_opozn_dymkow_mapy_wiad;
    }
    else {
        delay = czas_opozn_dymkow_mapy_adres;
    }

    routeMapMarkerManager.showMarkerInformation(marker, data, delay);
}

//------------------------------------------------------------------------------
function showRoutePointsGroupDataWindow(grupa) {
    var data = prepareRouteData(grupa.getAllMarkers());

    routeMapMarkerManager.showMarkerInformation(grupa, data, czas_opozn_dymkow_mapy_wiad);
}

//------------------------------------------------------------------------------
function hideRoutePointDataWindow() {
    routeMapMarkerManager.hideMarkerInformation();
}

//------------------------------------------------------------------------------
function prepareRouteData(markers) {
    var data = [];

    for (var i in markers) {
        var marker = markers[i];

        if (marker.getData().typ == "message") {
            data[i] = marker.getData().message;
        }
        else {
            data[i] = marker.getData().adres;
        }
        data[i].typ = marker.getData().typ;
    }

    return tworzOknoDaneTrasy(data);
}

//------------------------------------------------------------------------------
function addressesDateIdSortFunction(a, b) {
    if (a.t != b.t) {
        return parseInt(a.t) - parseInt(b.t);
    }
    return parseInt(a.id) - parseInt(b.id);
}

//------------------------------------------------------------------------------
function addressesSortFunction(a, b) {
    return parseInt(a.kolejn) - parseInt(b.kolejn);
}

//------------------------------------------------------------------------------
function newMapMessage(message, index) {
    var locationId = getMessageLocationId(message);
    if (locationId == null) {
        return;
    }

    var location = getLocationObject(locationId);

    if (location == null) {
        return;
    }

    var id = "W" + message.id_wiad;

    var markerOptions = markerIconsData.route.message;

    var mainIcon = markerOptions._default;
    var iconSelected = markerOptions.selected;

    var marker = new Marker(id, location, routeMap, mainIcon, iconSelected, $($(".wiadomosc>*")[index]));

    marker.setData({
        typ: "message",
        message: message,
    });

    routeMapMarkerManager.addMarker(marker);
    routeMapMarkerManager.addMarkerToGroup(marker, "route", "message");
}

//------------------------------------------------------------------------------
function messageMapUpdate(oldMessage, oldIndex, message, index, modifiedFields) {
    routeMapMarkerManager.deleteMarker("W" + message.id_wiad);
    newMapMessage(message, index);
}

//------------------------------------------------------------------------------
//function newRouteAddress(address, index){
function newRouteAddress(address) {
    var location = getLatLngObject(address);

    if (location == null)
        return;

    var typ = (address.zal_rozl == "zal" ? "loadingPoint" : "unloadingPoint");

    var id = "A" + address.id;

    var markerOptions = markerIconsData.route[getAddressType(address)][getAddressStatus(address)];

    var mainIcon = markerOptions._default;
    var iconSelected = markerOptions.selected;

    var marker = new Marker(id, location, routeMap, mainIcon, iconSelected, null);

    marker.setData({
        typ: typ,
        adres: address,
    });

    routeMapMarkerManager.addMarker(marker);
    routeMapMarkerManager.addMarkerToGroup(marker, "route", typ);
}

//------------------------------------------------------------------------------
function routeAddressUpdate(oldAddress, oldIndex, address, index, modifiedFields) {
    routeMapMarkerManager.deleteMarker("A" + address.id);
    newRouteAddress(address, index);
}
