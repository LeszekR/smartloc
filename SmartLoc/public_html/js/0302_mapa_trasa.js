var markeryTrasy = [];
var zaznaczonaWiadomosc = null;
var widokTrasy;
var graniceMapy;

//------------------------------------------------------------------------------
function pokazMapeTrasy(zlecenie) {
    pokazMape("trasa");
    tworzMapeTrasy();

    // wyczyszczenie markerów poprzednio wyświetlonej trasy
    if (widokTrasy != null) {
        for (var i in markeryTrasy) {
            marker = markeryTrasy[i].marker;
            if (marker != null)
                marker.setMap(null);
        }
        directionsRenderer.setMap(null);
        widokTrasy.setMap(null);
    }

    // utworzenie markerów przebiegu jazdy samochodu i ustawienie granic wyświetlonej mapy
    var pozycje = dajHistoriePozycji(zlecenie);
    var wiadomosci = dajWiadomosci(zlecenie);
    var wiadomosc, idPozycji, pozycja, marker, markerTr;
    graniceMapy = new google.maps.LatLngBounds();

    for (var w in wiadomosci) {
        wiadomosc = wiadomosci[w];

        idPozycji = null;
        if (wiadomosc.c_poz != "")
            idPozycji = wiadomosc.c_poz;
        else if (wiadomosc.o_poz != "")
            idPozycji = wiadomosc.o_poz;
        else if (wiadomosc.n_poz != "")
            idPozycji = wiadomosc.n_poz;
        else
            continue;

        pozycja = obiektLatLng(dajPozycje(zlecenie, idPozycji, pozycje));

        // brak pozycji
        if (pozycja == null) {
            markeryTrasy[markeryTrasy.length] = {
                marker: null,
                typ: "wiadomosc",
                index: w,
                wiadomosc: wiadomosc,
                najechany: false,
                zaznaczony: false,
            };
            continue;
        }

        // jest pozycja
        marker = nowyMarker(pozycja, mapaTrasy, true, 'click', klikMarkerWiad);
        markerTr = {
            marker: marker,
            typ: "wiadomosc",
            index: w,
            wiadomosc: wiadomosc,
            najechany: false,
            zaznaczony: false,
            element: $($(".wiadomosc")[w]),
        };
        markeryTrasy[markeryTrasy.length] = markerTr;
        zmienIkone(markerTr);
    }


    // utworzenie markerów adresów zlecenia
    adresy = dajAdresyZlecenia(zlecenie);
    adresy.sort(sortujDataId);

    var adres;
    for (var a in adresy) {
        adres = adresy[a];

        pozycja = obiektLatLng(adres);
        if (pozycja == null)
            continue;

        marker = nowyMarker(pozycja, mapaTrasy, true, 'click', klimMarkerPunktu);

        if (adres.zal_rozl == "zal")
            marker.setIcon("../graphics/trasa/zaladunek.png");
        else
            marker.setIcon("../graphics/trasa/rozladunek.png");

        markeryTrasy[markeryTrasy.length] = {
            marker: marker,
            typ: "punktTrasy",
            index: a,
            adres: adres,
        };
    }

    var trasa = [];
    var poz;
    for (var i in pozycje) {
        poz = obiektLatLng(pozycje[i]);
        if (poz != null)
            trasa[trasa.length] = poz;
    }


    // narysowanie całej trasy przejechanej przez samochód
    widokTrasy = new google.maps.Polyline({
        path: trasa,
        geodesic: true,
        strokeColor: trasaPrzejKolor,
        strokeOpacity: trasaPrzejPrzezrocz,
        strokeWeight: trasaPrzejGrubosc
    });
    widokTrasy.setMap(mapaTrasy);


    // narysowanie drogi od załadunku do rozładunku sugerowanej przez Google
    var trasaWgGoogle = {
        origin: trasa[trasa.length - 1],
        destination: obiektLatLng(adresy[adresy.length - 1]),
        travelMode: 'DRIVING'
    };
    directionsService.route(trasaWgGoogle, function (result, status) {
        directionsRenderer.setDirections(result);
    });


    // dopasowanie prostokąta mapy
    mapaTrasy.fitBounds(graniceMapy);


    // akcja kliknięcia wiadommości
    $(".wiadomosc").click(klikWiadomosc);
}

//------------------------------------------------------------------------------
function klikMarkerWiad() {
    var index;
    for (var i in markeryTrasy) {
        if (markeryTrasy[i].marker == this) {
            index = i;
        }
    }

    if (index == undefined) {
        return;
    }

    if (zaznaczonaWiadomosc != null) {
        markeryTrasy[zaznaczonaWiadomosc].zaznaczony = false;
        zmienIkone(markeryTrasy[zaznaczonaWiadomosc]);
    }
    markeryTrasy[index].zaznaczony = true;
    zaznaczonaWiadomosc = index;

    $(".wiadomosc.wybrany").removeClass("wybrany");
    markeryTrasy[index].element.addClass("wybrany");

    zmienIkone(markeryTrasy[index]);
}

//------------------------------------------------------------------------------
function klimMarkerPunktu() {
}

//------------------------------------------------------------------------------
function klikWiadomosc() {
    var index = $(this).index();

    if (markeryTrasy[index].marker == null) {
        return;
    }

    if (zaznaczonaWiadomosc != null) {
        markeryTrasy[zaznaczonaWiadomosc].zaznaczony = false;
        zmienIkone(markeryTrasy[zaznaczonaWiadomosc]);
    }
    markeryTrasy[index].zaznaczony = true;
    zaznaczonaWiadomosc = index;

    $(".wiadomosc.wybrany").removeClass("wybrany");
    $(this).addClass("wybrany");

//    var marker = markeryTrasy[index].marker;
//    if (!mapaTrasy.getBounds().contains(marker.getPosition())) {
//        mapaTrasy.setCenter(marker.getPosition());
//        mapaTrasy.setZoom(mapaTrasy_zoomNaWiadomosc);
//    }

    zmienIkone(markeryTrasy[index]);
}

////------------------------------------------------------------------------------
//function wiadomoscMouseEnter() {
//    var index = $(this).index();
//    if (markeryTrasy[index].marker == null)
//        return;
//    markeryTrasy[index].najechany = true;
//    aktualizujIkoneWiadomosci(markeryTrasy[index]);
//}
//function wiadomoscMouseLeave() {
//    var index = $(this).index();
//    if (markeryTrasy[index].marker == null)
//        return;
//    markeryTrasy[index].najechany = false;
//    aktualizujIkoneWiadomosci(markeryTrasy[index]);
//}

//------------------------------------------------------------------------------
function zmienIkone(markerTrasy) {

    var ikona = "wiad_";

    if (markerTrasy.do_kier = "0")
        ikona += "kier";
    else
        ikona += "sped";

    if (markerTrasy.zaznaczony)
        ikona = ikona + "_zazn"
 
//     else if (marker.najechany) 
//            ikona += "hover";

    markerTrasy.marker.setIcon("../graphics/trasa/" + ikona + ".png");
}

//------------------------------------------------------------------------------
function obiektLatLng(obiekt) {
    var lat = obiekt.y;
    var lng = obiekt.x;

    if (lat === undefined || lng === undefined || lat === "" || lng === "") {
        return null;
    }

    lat = parseFloat(lat.replace(",", "."));
    lng = parseFloat(lng.replace(",", "."));

    return {"lat": lat, "lng": lng};
}

//------------------------------------------------------------------------------
function sortujDataId(a, b) {
    if (a.t != b.t) {
        return parseInt(a.t) - parseInt(b.t);
    }
    return parseInt(a.id) - parseInt(b.id);
}

//------------------------------------------------------------------------------
function nowyMarker(pozycja, mapa, klik, zdarzenie, funkcja) {
    var marker = new google.maps.Marker({
        position: pozycja,
        map: mapa,
        clickable: klik,
    });
    marker.addListener(zdarzenie, funkcja);
    graniceMapy.extend(pozycja);
    return marker;
}