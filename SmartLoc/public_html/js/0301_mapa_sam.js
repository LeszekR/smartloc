var daneMarkerowSamochodow = [];
var markerySamochodow = [];
var zbiorMarkerowSamochodow;
var zaznaczonySamochod = null;
var najechanySamochod = null;

//------------------------------------------------------------------------------
function pokazMapeSamochodow() {
    
    if (mapaSamochodow == undefined) {
        
        tworzMapeSamochodow();

        var samochod, pozycja, marker;

        for (var i in dane_sam) {
            samochod = dane_sam[i];

            pozycja = samochodLatLng(samochod);
            if (pozycja == null) {
                continue;
            }

            marker = new google.maps.Marker({
                position: pozycja,
                map: mapaSamochodow,
                clickable: true,
            });

            marker.addListener('click', klikniecieMarkeraSamochodu);

            daneMarkerowSamochodow[daneMarkerowSamochodow.length] = {
                marker: marker,
                samochod: samochod,
                rekordTabeli: $("#samoch_lista_body tr")[i],
            };
            markerySamochodow[markerySamochodow.length] = marker;
        }

        odswiezZbioryMarkerowSamochodow(markerySamochodow);
        pokazSamochodyNaMapie();
    }

    pokazMape("samochody");
}

//------------------------------------------------------------------------------
function pokazSamochodyNaMapie(wysrodkuj = true, wysrodkujZaznaczony = false) {
    var graniceMapy = new google.maps.LatLngBounds();

    var ilosc = 0;

    var marker, starySymbol, symbol, nowaIkona;

    for (var i in daneMarkerowSamochodow) {
        marker = daneMarkerowSamochodow[i].marker;
        starySymbol = daneMarkerowSamochodow[i].symbolMarkera;

        symbol = "samochod";
        if (zaznaczonySamochod == i) {
            symbol = "samochod_zaznaczony";
        }
        if (najechanySamochod == i) {
            symbol = "samochod_najechany";
        }

        nowaIkona = "../graphics/samochody/" + symbol + ".png";

        if (starySymbol == "samochod" && symbol != "samochod") {
            zbiorMarkerowSamochodow.removeMarker(marker);
            marker.setMap(mapaSamochodow); // Nie chciałem usuwać z mapym, ale MarkerClusterer wie lepiej.....
        }
        if (starySymbol !== undefined && starySymbol != "samochod" && symbol == "samochod") {
            zbiorMarkerowSamochodow.addMarker(marker);
        }

        if (marker.getIcon() != nowaIkona) {
            marker.setIcon(nowaIkona);
            daneMarkerowSamochodow[i].symbolMarkera = symbol;
        }

        graniceMapy.extend(marker.getPosition());
    }

    if (wysrodkuj) {
        mapaSamochodow.fitBounds(graniceMapy);
    } else {
        if (wysrodkujZaznaczony && zaznaczonySamochod != null) {
            var marker = daneMarkerowSamochodow[zaznaczonySamochod].marker;
            if (!mapaSamochodow.getBounds().contains(marker.getPosition())) {
                mapaSamochodow.setCenter(marker.getPosition());
                mapaSamochodow.setZoom(mapaSamochodow_zoomNaJeden);
            }
        }
    }

    if (ilosc == 1)
        mapaSamochodow.setZoom(8);

}

//------------------------------------------------------------------------------
function samochodClick() {
    var index = $(this).index();

    zaznaczonySamochod = index;

    $("#samoch_lista_body tr.wybrany").removeClass("wybrany");
    $(this).addClass("wybrany");

    pokazSamochodyNaMapie(false, true);
}

//------------------------------------------------------------------------------
function samochodMouseOver() {
    var index = $(this).index();
    najechanySamochod = index;
    pokazSamochodyNaMapie(false);
}

//------------------------------------------------------------------------------
function samochodMouseOut() {
    var index = $(this).index();
    najechanySamochod = null;
    pokazSamochodyNaMapie(false);
}

//------------------------------------------------------------------------------
function klikniecieMarkeraSamochodu() {
    var index;
    for (var i in daneMarkerowSamochodow) {
        if (daneMarkerowSamochodow[i].marker == this) {
            index = i;
        }
    }
    if (index == undefined) {
        return;
    }

    $("#samoch_lista_body tr.wybrany").removeClass("wybrany");
    $($("#samoch_lista_body tr")[index]).addClass("wybrany");

    $("#samoch_lista_body tr")[index].scrollIntoView();
    $(">*", $("#samoch_lista_body tr")[index]).animate({
        backgroundColor: klikniecieSamochoduKolorChwilowegoPodswietlenia
    }, 0.3 * klikniecieSamochoduCzasAnimacji, "swing").delay(0.3 * klikniecieSamochoduCzasAnimacji).animate({
        backgroundColor: 'white'
    }, 0.4 * klikniecieSamochoduCzasAnimacji, "swing", function () {
        $(this).css("background-color", "");
    });
    //$(">*", $("#samoch_lista_body tr")[index]).css("background-color", "red");
}

function odswiezZbioryMarkerowSamochodow(listaMarkerow, prefiks = 'grupa') {
    if (zbiorMarkerowSamochodow !== undefined) {
        zbiorMarkerowSamochodow.clearMarkers();
    }

    zbiorMarkerowSamochodow = new MarkerClusterer(mapaSamochodow, listaMarkerow, {
        imagePath: "../graphics/grupy/" + prefiks + "_",
        averageCenter: true,
    });
}

//------------------------------------------------------------------------------
function ustawKolorMarkera(marker, kolor) {
    // ==> zmienna nie wykorzystana
    var ikona = MapIconMaker.createMarkerIcon({
        width: mark_ik_szer, 
        height: mark_ik_wys, 
        primaryColor: kolor, 
        cornercolor: kolor});
    marker.setImage(getIcon(kolor).image);
}

//------------------------------------------------------------------------------
function samochodObiektLatLng(samochod) {
    var pozycja = samochodLatLng(samochod);
    return new google.maps.LatLng(pozycja.lat, pozycja.lng);
}

//------------------------------------------------------------------------------
function samochodLatLng(samochod) {
    var lat = samochod.ost_poz_y;
    var lng = samochod.ost_poz_x;

    if (lat === undefined || lng === undefined) {
        return null;
    }

    lat = parseFloat(lat.replace(",", "."));
    lng = parseFloat(lng.replace(",", "."));

    return {"lat": lat, "lng": lng};
}