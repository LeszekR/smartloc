
var mapaSamochodow;
var daneMarkerowSamochodow = [];
var markerySamochodow = [];
var zbiorMarkerowSamochodow;

var zaznaczonySamochod = null;
var najechanySamochod = null;

//------------------------------------------------------------------------------
function pokazMapeSamochodow() {
    if (mapaSamochodow == undefined) {
        var mapaElement = $("#samoch_mapa");

        var mapaOpcje = {
            center: new google.maps.LatLng(51.508742, -0.120850), // Bez znaczenia, i tak potem jest fitBounds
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

        mapaSamochodow = new google.maps.Map(mapaElement.get(0), mapaOpcje);

        daneMarkerowSamochodow = [];
        markerySamochodow = [];

        for (i in dane_sam) {
            var samochod = dane_sam[i];

            var pozycja = samochodLatLng(samochod);
            if (pozycja == null) {
                continue;
            }

            var marker = new google.maps.Marker({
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
    $("#samoch_mapa").css('display', 'block');
    $("#trasa_mapa").css('display', 'none');
}

//------------------------------------------------------------------------------
function pokazSamochodyNaMapie(wysrodkuj = true) {
    var graniceMapy = new google.maps.LatLngBounds();

    var ilosc = 0;

    for (i in daneMarkerowSamochodow) {
        var marker = daneMarkerowSamochodow[i].marker;
        var starySymbol = daneMarkerowSamochodow[i].symbolMarkera;
        //var checkboxZaznaczony = $("input[type=checkbox]", daneMarkerowSamochodow[i].rekordTabeli).prop("checked");

        var symbol = "samochod";
        if (zaznaczonySamochod == i) {
            symbol = "samochod_zaznaczony";
        }
        if (najechanySamochod == i) {
            symbol = "samochod_najechany";
        }

        var nowaIkona = "../graphics/samochody/" + symbol + ".png";

        if (starySymbol == "samochod" && symbol != "samochod") {
            zbiorMarkerowSamochodow.removeMarker(marker);
            marker.setMap(mapaSamochodow); // Nie chciałem usuwać z mapy.....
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
    }

    if (ilosc == 1) {
        mapaSamochodow.setZoom(8);
}
}

//------------------------------------------------------------------------------
function samochodClick() {
    var index = $(this).index();

    zaznaczonySamochod = index;

    $("#samoch_lista_body tr.selected").removeClass("selected");
    $(this).addClass("selected");

    pokazSamochodyNaMapie(false);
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
    for (i in daneMarkerowSamochodow) {
        if (daneMarkerowSamochodow[i].marker == this) {
            index = i;
        }
    }
    if (index == undefined) {
        return;
    }

    $("#samoch_lista_body tr.selected").removeClass("selected");
    $($("#samoch_lista_body tr")[index]).addClass("selected");

    $("#samoch_lista_body tr")[index].scrollIntoView();
    $(">*", $("#samoch_lista_body tr")[index]).animate({
        backgroundColor: 'rgba(255, 0, 0, 0.5)'
    }, 250, "swing").delay(200).animate({
        backgroundColor: 'white'
    }, 300, "swing", function () {
        $(this).css("background-color", "");
    });
    //$(">*", $("#samoch_lista_body tr")[index]).css("background-color", "red");
}

//------------------------------------------------------------------------------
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
    var ikona = MapIconMaker.createMarkerIcon({width: 20, height: 34, primaryColor: kolor, cornercolor: kolor});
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