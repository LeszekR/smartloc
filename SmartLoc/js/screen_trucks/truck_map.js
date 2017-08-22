var truckMap;
var truckMapMarkerManager;
var truckDataWindow;

//------------------------------------------------------------------------------
function showTruckMap() {

    pokazElement("samoch_mapa");

    if (truckMap === undefined) {

        truckMap = createMap($("#samoch_mapa"));
        truckMapMarkerManager = new MarkerManager(truckMap, {
            advancedSelectionEnabled: true
        });

        truckMapMarkerManager.addEventListener("selected", selectTruck);
        truckMapMarkerManager.addEventListener("deselected", unselectTruck);

        truckMapMarkerManager.addEventListener("rightclick", truckActions, "marker");
        truckMapMarkerManager.addEventListener("mouseenter", showTruckInformation, "marker");
        truckMapMarkerManager.addEventListener("click", showTruckInformation, "marker");
        truckMapMarkerManager.addEventListener("mouseout", hideDymekSamochodow, "marker");

        truckMapMarkerManager.addEventListenerGrup("mouseenter", showTruckGroupInformation);
        truckMapMarkerManager.addEventListenerGrup("click", showTruckGroupInformation);
        truckMapMarkerManager.addEventListenerGrup("mouseout", hideDymekSamochodow);

        truckMapMarkerManager.utworzGrupe("trucks", groupsIconsData.trucks);


//        for (var i in truckData) {
//            var truck = truckData[i];
//            addCarOntoMap(truck);
//        }
        truckMapMarkerManager.centerAllMarkers();
    }
}

//------------------------------------------------------------------------------
function addCarOntoMap(truck) {
    var location = getTruckLatLngObject(truck);
    if (location == null) {
        return;
    }

    var id = truck.sam_nr_rej;

    var iconData = markerIconsData.trucks.truck;

    if (truck.nowa_wiadom == "1") {
        iconData = iconData.newMessage;
    }
    else {
        iconData = iconData._default;
    }

    var mainIcon = iconData._default;
    var selectedIcon = iconData.selected;

    var marker = new Marker(id, location, truckMap, mainIcon, selectedIcon, truck.wiersz);

    truck.marker = marker;

    marker.setData({
        truck: truck,
    });

    truckMapMarkerManager.addMarker(marker);
    truckMapMarkerManager.addMarkerToGroup(marker, "trucks", "truck");
}

//------------------------------------------------------------------------------
function refreshCarOnMap(truck) {
    deleteCarFromMap(truck);
    addCarOntoMap(truck);
}

//------------------------------------------------------------------------------
function deleteCarFromMap(truck) {
    truckMapMarkerManager.deleteMarker(truck.sam_nr_rej);
}

//------------------------------------------------------------------------------
function changeTruckMarkerVisibility(marker, visible) {
    if (marker === undefined)
        return;

    if (marker.isVisible() != visible)
        marker.setVisibility(visible);
}

//------------------------------------------------------------------------------
function refreshTruckMapAfterFiltering(background) {
    if (background == undefined) {
        background = true;
    }

    if (!background) {
        truckMapMarkerManager.deselectAll();
        truckMapMarkerManager.centerAllMarkers();
        truckMapMarkerManager.odswiezGrupy();
    }
}

//------------------------------------------------------------------------------
function selectTruck(marker) {
    $(marker.getDomNode()).addClass("wybrany");
    przewinDoElementu(marker.getDomNode(), $("#samoch_lista"));
}

//------------------------------------------------------------------------------
function unselectTruck(marker) {
    $(marker.getDomNode()).removeClass("wybrany");
}

//------------------------------------------------------------------------------
function truckActions(marker) {
    tworzAkcjeSamochodu($(marker.getDomNode()).get(0));
    pokazElement("szyba,okno_akcje_samochodu");
}

//------------------------------------------------------------------------------
function showTruckInformation(marker) {
    var data = prepareTruckInformation([marker]);
    truckMapMarkerManager.showMarkerInformation(marker, data, czas_opozn_dymkow_mapy_sam);
}

//------------------------------------------------------------------------------
function showTruckGroupInformation(group) {
    var data = prepareTruckInformation(group.getAllMarkers());
    truckMapMarkerManager.showMarkerInformation(group, data, czas_opozn_dymkow_mapy_sam);
}

//------------------------------------------------------------------------------
function prepareTruckInformation(markers) {
    var data = [];

    for (i in markers) {
        data[i] = markers[i].getData().truck;
    }

    return createTruckInformationWindow(data);
}

//------------------------------------------------------------------------------
function hideDymekSamochodow() {
    truckMapMarkerManager.hideMarkerInformation();
}

//------------------------------------------------------------------------------
function getTruckLatLngObject(truck) {
    var lat = truck.ost_poz_y;
    var lng = truck.ost_poz_x;

    if (lat === undefined || lng === undefined)
        return getLatLngObject(truck);

    if (lat === "" || lng === "")
        return null;

    lat = parseFloat(lat.replace(",", "."));
    lng = parseFloat(lng.replace(",", "."));

    return {"lat": lat, "lng": lng};
}
