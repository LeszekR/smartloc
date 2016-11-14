var mapa;
var markery = [];
var zbiorMarkerow;

//------------------------------------------------------------------------------
function pokazMapeSamochodow() {
    var mapaElement = $("#samoch_mapa");

    var mapaOpcje = {
        center: new google.maps.LatLng(51.508742, -0.120850), //- Bez znaczenia, i tak potem jest fitBounds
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

    mapa = new google.maps.Map(mapaElement.get(0), mapaOpcje);

    markery = [];

    var samochod, pozycja, marker;

    for (var i in dane_sam) {

        samochod = dane_sam[i];

        pozycja = samochodLatLng(samochod);
        if (pozycja === null) {
            continue;
        }

        marker = new google.maps.Marker({
            position: pozycja,
            map: mapa
        });

        // LR ==> UWAGA co się stanie z indeksem wiersza listy po posortowaniu?
        // czy nie lepiej związać z wierszem przez parę (sam_nr_rej + nr_zlecenia) ?

        markery[markery.length] = {
            marker: marker,
            samochod: samochod,
            rekordTabeli: $("#samoch_lista_body tr")[i]
        };
    }

    pokazSamochodyNaMapie();
}

//------------------------------------------------------------------------------
function odswiezMapeSamochodow() {
    if ($("input[type=checkbox]:checked", this).length == 0) {
        pokazSamochodyNaMapie(dane_sam);
    } else {
        pokazSamochodyNaMapie(true);
    }
}

//------------------------------------------------------------------------------
//function pokazSamochodyNaMapie(filtruj) {
function pokazSamochodyNaMapie() {

    var graniceMapy = new google.maps.LatLngBounds();
    var ilosc = 0;
    var listaAktywnychMarkerow = [];
    var marker;

    // LR ==> filtrowanie będzie się odbywało przez ukrycie wierszy listy samochodów 
    // -> może w tym momencie ponownie pobrać markery z listy?
    // warunkiem pobrania będzie dla wiersza (!display == none)
    // wtedy pokazSamochodyNaMapie nie potrzebuje parametru "filtruj"

    for (var i in markery) {
        marker = markery[i].marker;

        if (markery[i].rekordTabeli.classList.contains("ukryj")) {
            marker.setMap(null);

        } else {
            graniceMapy.extend(marker.getPosition());
            marker.setMap(mapa);
            listaAktywnychMarkerow[listaAktywnychMarkerow.length] = markery[i].marker;
            ilosc++;
        }
    }

    if (zbiorMarkerow !== undefined) {
        zbiorMarkerow.clearMarkers();
    }
    zbiorMarkerow = new MarkerClusterer(mapa, listaAktywnychMarkerow,
            {imagePath: 'https://developers.google.com/maps/documentation/javascript/examples/markerclusterer/m'});

    mapa.fitBounds(graniceMapy);
}

//------------------------------------------------------------------------------
function pokazMapeTrasy(zlecenie) {
}

//------------------------------------------------------------------------------
function samochodObiektLatLng(samochod) {
    var pozycja = samochodLatLng(samochod);
    return new google.maps.LatLng(pozycja.lat, pozycja.lng);
}

//------------------------------------------------------------------------------
function samochodLatLng(samochod) {
    var lat = samochod.ost_poz_x;
    var lng = samochod.ost_poz_y;

    if (lat === undefined || lng === undefined) {
        return null;
    }

    lat = parseFloat(lat.replace(",", "."));
    lng = parseFloat(lng.replace(",", "."));

    return {"lat": lat, "lng": lng};
}