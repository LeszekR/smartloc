var truckMap;
var truckMapMarkerManager;
var truckDataWindow;

//------------------------------------------------------------------------------
function showTruckMap() {

    if (truckMap !== undefined)
        return;

    truckMap = createMap($("#samoch_mapa"));
    truckMapMarkerManager = new MarkerManager(truckMap, {advancedSelectionEnabled: true});

    truckMapMarkerManager.addEventListener("selected", selectTruck);
    truckMapMarkerManager.addEventListener("deselected", unselectTruck);

    truckMapMarkerManager.addEventListener("rightclick", truckActions, "marker");
    truckMapMarkerManager.addEventListener("mouseenter", showTruckInformation, "marker");
    truckMapMarkerManager.addEventListener("click", showTruckInformation, "marker");
    truckMapMarkerManager.addEventListener("mouseout", hideDymekSamochodow, "marker");

    truckMapMarkerManager.addEventListenerGrup("mouseenter", showTruckGroupInformation);
    truckMapMarkerManager.addEventListenerGrup("click", showTruckGroupInformation);
    truckMapMarkerManager.addEventListenerGrup("mouseout", hideDymekSamochodow);

    truckMapMarkerManager.makeMarkerLayer("trucks", groupIconsData.trucks);
}

//------------------------------------------------------------------------------
function addCarOntoMap(oneTruckData) {

    var location = getTruckLatLngObject(oneTruckData);
    if (location === null)
        return;


//    var id = truckDataArr.sam_nr_rej;
//
//    var iconData = markerIconsData.trucks.truck;
//
//    if (truckDataArr.nowa_wiadom == "t")
//        iconData = iconData.newMessage;
//
//    else
//        iconData = iconData.plain;
//
//
//    var mainIcon = iconData._default;
//    var selectedIcon = iconData.selected;

    var marker = new MarkerTruck(
            oneTruckData.nr_zlec_naszego + ':' + oneTruckData.sam_nr_rej,
            location,
            oneTruckData.wiersz,
            oneTruckData.nowa_wiadom);

    oneTruckData.marker = marker;

    marker.setData({
        typ: 'truck',
        truck: oneTruckData
    });

//    truckMapMarkerManager.addMarker(marker);
//    truckMapMarkerManager.addMarkerToGroup(marker, "trucks");
    truckMapMarkerManager.addMarker(marker);
}

//------------------------------------------------------------------------------
function refreshCarOnMap(truck) {
    deleteCarFromMap(truck);
    addCarOntoMap(truck);
}

//------------------------------------------------------------------------------
function deleteCarFromMap(truck) {
    var markerId = truck.nr_zlec_naszego + ':' + truck.sam_nr_rej;
    truckMapMarkerManager.deleteMarker(markerId);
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
    var wrsz = marker.getDomNode();
    zaznaczWiersz(wrsz);
}

//------------------------------------------------------------------------------
function unselectTruck() {
    zaznaczWiersz();
}

//------------------------------------------------------------------------------
function truckActions(marker) {
    pokazAkcjeSamochoduWr($(marker.getDomNode()).get(0));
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
