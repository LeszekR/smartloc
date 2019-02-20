
var pendingTruckChecksCount;
var lastNewOrderData = null;

//------------------------------------------------------------------------------
function showTrucksWithinRange() {
    wczytaj(function () {
        var lat = data_adr[0]['y'];
        var lng = data_adr[0]['x'];
        var t_koniec = data_adr[0]['t_koniec'];
        searchForTrucksWithinRange(lat, lng, t_koniec);
    });
}

//------------------------------------------------------------------------------
// Funkcja asynchroniczna! Po zakończeniu woła showTrucksWithinRange
function searchForTrucksWithinRange(lat, lng, czas) {
    clearCarsWithinRangeView();

    // wszystkie czasy w minutach
    var czas = Date.parse(czas) / 60000;

    var data = {
        location: {
            lat: parseFloat(lat),
            lng: parseFloat(lng)
        },
        czas: czas,
        trucks: [],
    };

    pendingTruckChecksCount = 0;
    checkedTrucksCount = 0;

    for (var i in truckDataArr) {
        var truck = truckDataArr[i];

        var locationSamochodu = getTruckLatLngObject(truck);
        if (locationSamochodu == null) {
            continue;
        }

        var odleglosc = odlegloscM(data.location, locationSamochodu) / 1000;
        if (odleglosc > maksOdlegloscKm) {
            continue;
        }

        if (truck.rozlad_termin != undefined && truck.rozlad_termin != "") {
            var samTerminRozl = Date.parse(truck.rozlad_termin) / 60000;

            var minCzasDojazdu = (odleglosc / maksPredkoscSrednia) * 60;
            minCzasDojazdu = czasJazdyKierowcy(minCzasDojazdu, odleglosc);

            if (samTerminRozl + czasRozladunku + minCzasDojazdu >= czas) {
                continue;
            }
        }

        var dataTrasy = {
            origin: locationSamochodu,
            waypoints: [],
            destination: data.location,
            travelMode: 'DRIVING',
            unitSystem: google.maps.UnitSystem.METRIC
        };

        pendingTruckChecksCount++;
        checkedTrucksCount++;

        (function (data, truck) {
            var directionsService = new google.maps.DirectionsService();
            directionsService.route(dataTrasy, function (result, status) {
                if (status == "OK") {
                    if (result.routes[0] !== undefined) {
                        var czas = result.routes[0].legs[0].duration.value / 60;
                        var odleglosc = result.routes[0].legs[0].distance.value / 1000;

                        var samTerminRozl = Date.parse(truck.rozlad_termin) / 60000;

                        czas = czasJazdyKierowcy(czas, odleglosc);

                        var czasPrzybycia = samTerminRozl + czasRozladunku + czas;

                        if (czasPrzybycia <= data.czas) {
                            data.trucks[data.trucks.length] = {
                                data: truck,
                                koniecZlecenia: samTerminRozl + czasRozladunku,
                                czasPrzybycia: czasPrzybycia,
                                odleglosc: odleglosc,
                                czas: czas,
                            };
                        }
                    }
                }
                else {
                    debugLog("Błąd pobierania danych z google maps!");
                    debugLog("result:");
                    debugLog(result);
                    debugLog("status:" + status);
                }

                pendingTruckChecksCount--;
                if (pendingTruckChecksCount == 0) {
                    lastNewOrderData = data;
                    showTrucksWithinRange(data);
                }
            });
        })(data, truck);
    }

    if (checkedTrucksCount == 0) {
        lastNewOrderData = data;
        showTrucksWithinRange(data);
    }
}

//------------------------------------------------------------------------------
function showTrucksWithinRange(data) {
    selectTrucksWithinRange(data);
    // Jakieś okienko?

    for (var i in data.trucks) {
        var s = data.trucks[i];
        debugLog("============" + i + "============");
        debugLog(s.data);
        debugLog("koniecZlecenia: " + s.koniecZlecenia);
        debugLog("czasPrzybycia: " + s.czasPrzybycia);
    }
}

//------------------------------------------------------------------------------
function selectTrucksWithinRange(data) {
    var markers = [];
    var trucksInRangeIdentifiers = [];

    for (var i in data.trucks) {

        var marker = data.trucks[i].data.marker;
        if (marker === undefined)
            continue;

        markers[markers.length] = marker;
        trucksInRangeIdentifiers[trucksInRangeIdentifiers.length] = data.trucks[i].data.sam_nr_rej;
    }

    for (i in truckDataArr) {
        var truck = truckDataArr[i];
        if (trucksInRangeIdentifiers.indexOf(truck.sam_nr_rej) === -1)
            $(truck.wiersz).addClass("ukryj");
    }

//    var mainIcon = markerIconsData.trucks.newOrder._default;
//    var selectedIcon = markerIconsData.trucks.newOrder.selected;

    truckMapMarkerManager.selectMarkers(markers);
    truckMapMarkerManager.showSelectedOnly();

//    data.marker = new Marker("newOrder", data.location, truckMap, mainIcon, selectedIcon, null);
    data.marker = new MarkerNewOrder("newOrder", data.location, null);
    truckMapMarkerManager.addMarker(data.marker);
}

//------------------------------------------------------------------------------
function clearCarsWithinRangeView() {
    if (lastNewOrderData == null)
        return;

    for (var i in truckDataArr)
        $(truckDataArr[i].wiersz).removeClass("ukryj");

    truckMapMarkerManager.selectMarkers([]);
    truckMapMarkerManager.showAllMarkers();

    truckMapMarkerManager.deleteMarker(lastNewOrderData.marker);
    lastNewOrderData = null;
}

