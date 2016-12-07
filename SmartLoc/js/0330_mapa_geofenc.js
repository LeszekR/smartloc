var pktGeof = {};
var nrZlecTrasy;

var mapa = dajElemPoId("trasa_mapa");
var przycisk;
var czytajRuchMyszy = false;

var geoFenc = null;
var promien = 0;

var goraPrawa, dolLewa;
var punkt;
var skalaMapy;
var xMapy, yMapy;
var xyPocz;
var x, y;
var xKonc, yKonc;

//==============================================================================
function wspolrzedne(e) {
    x = e.pageX - xMapy;
    y = e.pageY - yMapy;
    punkt = new google.maps.Point(x / skalaMapy + dolLewa, y / skalaMapy + goraPrawa);
    return mapaTrasy.getProjection().fromPointToLatLng(punkt);
}

//------------------------------------------------------------------------------
// korekta odczytu położenia myszy w IE
function korektaIE(e) {
    if (e.pageX == null && e.clientX != null) {
        var html = document.documentElement
        var body = document.body

        e.pageX = e.clientX + (html.scrollLeft || body && body.scrollLeft || 0)
        e.pageX -= html.clientLeft || 0

        e.pageY = e.clientY + (html.scrollTop || body && body.scrollTop || 0)
        e.pageY -= html.clientTop || 0
    }
}

//------------------------------------------------------------------------------
function radiany(x) {
    return x * Math.PI / 180;
}

//------------------------------------------------------------------------------
function odleglosc(p1, p2) {
    var dLat = radiany(p2.lat() - p1.lat());
    var dLng = radiany(p2.lng() - p1.lng());
    var a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(radiany(p1.lat())) * Math.cos(radiany(p2.lat())) *
            Math.sin(dLng / 2) * Math.sin(dLng / 2);
    var c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    var d = 6378137 * c;
    return d;
}

//==============================================================================
function tworzGeofencing(e) {

    // zapamiętanie aktualnych koordynatów mapy
    goraPrawa = mapaTrasy.getProjection().fromLatLngToPoint(mapaTrasy.getBounds().getNorthEast()).y;
    dolLewa = mapaTrasy.getProjection().fromLatLngToPoint(mapaTrasy.getBounds().getSouthWest()).x;
    skalaMapy = Math.pow(2, mapaTrasy.getZoom());

    var divMapa = dajElemPoId("trasa_mapa");
    xMapy = divMapa.getBoundingClientRect().left;
    yMapy = divMapa.getBoundingClientRect().top;

    // zapamiętanie punktu początkowego
    xyPocz = wspolrzedne(e);

    // włączenie śledzenia myszy
    czytajRuchMyszy = true;

    // narysowanie środka punktu geofencing na mapie

    // utworzenie okręgu
    rysujOkragGeofenc(e);
}

//------------------------------------------------------------------------------
function rysujOkragGeofenc(e) {
    geoFenc = new google.maps.Circle({
        center: xyPocz,
        radius: promien,
        strokeColor: "#0000FF",
        strokeOpacity: 0.8,
        strokeWeight: 1,
        fillColor: "#0000FF",
        fillOpacity: 0.2
    });
    geoFenc.setMap(mapaTrasy);
}

//------------------------------------------------------------------------------
function skalujOkragGeofenc(e) {
//    promien = google.maps.geometry.spherical.computeDistanceBetween(xyPocz, wspolrzedne(e));
    promien = odleglosc(xyPocz, wspolrzedne(e));
    geoFenc.setRadius(promien);
}

//------------------------------------------------------------------------------
function zapiszGeofencing(e) {
    czytajRuchMyszy = false;

    if (promien > 0) {
        var xG = xyPocz.lng();
        var yG = xyPocz.lat();

        var i;

        if (pktGeof[nrZlecTrasy] === undefined) {
            pktGeof[nrZlecTrasy] = [];
            i = 0;
        } else
            i = pktGeof[nrZlecTrasy].length;

        pktGeof[nrZlecTrasy][i] = geoFenc;
    }

    geoFenc = null;
    promien = 0;
}

//------------------------------------------------------------------------------
function anulujGeofencing() {
    czytajRuchMyszy = false;
    geoFenc.setMap(null);
    geoFenc = null;
    promien = 0;
}

//------------------------------------------------------------------------------
function pokazGeofencing(nrZlecenia, pokaz) {
    if (pktGeof[nrZlecenia] != null) {

        var mp;
        if (pokaz) {
            mp = mapaTrasy;
        } else {
            mp = null;
        }

        var punkty = pktGeof[nrZlecenia];
        for (var i = 0; i < punkty.length; i++)
            punkty[i].setMap(mp);
    }
}