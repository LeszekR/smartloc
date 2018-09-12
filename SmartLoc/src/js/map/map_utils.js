
//window.google = {
//  maps: {
//    places: {
//      Autocomplete: class {}
//    }
//  }
//};

//------------------------------------------------------------------------------
function createMap(kontener) {
    var options = {
        center: new google.maps.LatLng(51.508742, -0.120850), // Londyn
        zoom: 8,
        mapTypeId: google.maps.MapTypeId.ROADMAP,
        panControl: true,
        zoomControl: true,
        mapTypeControl: true,
        scaleControl: true,
        streetViewControl: true,
        overviewMapControl: true,
        rotateControl: true
    };

    return new google.maps.Map(kontener.get(0), options);
}

//------------------------------------------------------------------------------
function getLocationObject(locationId) {
    var location = dajPozycje(locationId);
    if (location == null)
        return null;

    return getLatLngObject(location);
}

//------------------------------------------------------------------------------
function getLatLngObject(object) {

    if (object.x !== undefined) {

        var lat = object.y;
        var lng = object.x;

        if (lat === undefined || lng === undefined || lat === "" || lng === "")
            return null;

        lat = parseFloat(lat.replace(",", "."));
        lng = parseFloat(lng.replace(",", "."));

        return {"lat": lat, "lng": lng};
    }

    var lat = object.lat;
    var lng = object.lng;

    if (typeof lat === "function") {
        lat = lat();
        lng = lng();
    }

    return {"lat": lat, "lng": lng};
}

//==============================================================================
//------------------------------------------------------------------------------
function getMetersPerPixel(lat, zoom) {
    return 156543.03392 * Math.cos(lat * Math.PI / 180) / Math.pow(2, zoom)
}

//------------------------------------------------------------------------------
function newMarkerInformationWindow() {
    var node = $(document.createElement("div"));
    node.css("position", "absolute");
    node.addClass("dymekInformacji");
    node.addClass("ukryj");
    return node;
}

//------------------------------------------------------------------------------
function getDistanceInMeters(latlng1, latlng2) {
    latlng1 = getLatLngObject(latlng1);
    latlng2 = getLatLngObject(latlng2);

    var equatorRadius = 6378.1370;
    var _d2r = (Math.PI / 180.0);

    var dlng = (latlng2.lng - latlng1.lng) * _d2r;
    var dlat = (latlng2.lat - latlng1.lat) * _d2r;
    var a = Math.pow(Math.sin(dlat / 2.0), 2.0) + Math.cos(latlng1.lat * _d2r) * Math.cos(latlng2.lat * _d2r) * Math.pow(Math.sin(dlng / 2.0), 2.0);
    var c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
    var d = equatorRadius * c;

    return d * 1000;
}

//------------------------------------------------------------------------------
// Czas w minutach, odleglosc w kilometrach - ile kierowca będzie jechał wliczając w to przerwy itp?
function czasJazdyKierowcy(czas, odleglosc) {
    var przerwy = Math.floor(czas / (4 * 60));
    czas += przerwy * 1 * 60; // TODO : Co 4 godziny jazdy przerwa 1 godzina. Trzeba zmienić
    return czas;
}


// MAP REFRESHING
//==============================================================================
function refreshMap(map) {
    if (map != null)
        google.maps.event.trigger(map, "resize");
}

//------------------------------------------------------------------------------
function setMapBounds(map, mapBounds) {

    map.fitBounds(mapBounds);

    zoomChangeBoundsListener =
            google.maps.event.addListenerOnce(map, 'bounds_changed', function (event) {
                if (this.getZoom() > maxZoom) 
                    this.setZoom(maxZoom);
                google.maps.event.removeListener(zoomChangeBoundsListener);
            });
}
