//==============================================================================
function MarkerGroup(map, markerLayer) {

    this.map = map;
    this.markerLayer = markerLayer; // Nadrzędna warstwa grup
    this.markers = [];      // Markery w grupie
    this.subgroups = {};    // Rodzaje markerów w tej grupie
    this.location = {};     // Pozycja ikony tej groupy na mapie

    // ikona
    var node = $(document.createElement("img"));
    markerLayer.getDomNode().get(0).appendChild($(node).get(0));

    this.node = node;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.addMarker = function (marker) {

    var markerType = marker.getData().typ;

    if (this.subgroups[markerType] === undefined)
        this.subgroups[markerType] = 1;
    else
        this.subgroups[markerType]++;

//    if (this.subgroups[marker.getId()] !== undefined)
//        return;

    this.markers[this.markers.length] = marker
//    this.subgroups[marker.getId()] = subgroup;

    marker.getMarker().setMap(null);
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.deleteMarker = function (marker) {

//    delete this.subgroups[marker.getId()];
    var markerType = marker.getData().typ;
    if (this.subgroups[markerType] === 1)
        delete this.subgroups[markerType];
    else
        this.subgroups[markerType]--;

    if (marker.isVisible())
        marker.getMarker().setMap(this.map);

    var index = this.markers.indexOf(marker);
//    if (index === -1)
//        return false;
    this.markers.splice(index, 1);

    if (this.markers.length === 0)
        this.hide(); // Usunięty zostanie przy odświeżaniu mapy
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.deleteAll = function () {

    var marker;

    for (var i in this.markers) {
        marker = this.markers[i];
        if (marker.isVisible())
            marker.getMarker().setMap(this.map);
    }

    this.markers = [];
    this.subgroups = {};
    this.hide(); // Usunięty zostanie przy odświeżaniu mapy
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.getMarkersCount = function () {
    return this.markers.length;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.getAllMarkers = function () {
    return this.markers;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.hide = function () {
    this.node.remove();
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.getDomNode = function () {
    return this.node;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.contains = function (marker) {
    return (this.subgroups[marker.getData().typ] !== null);
}

//------------------------------------------------------------------------------
/* Sets new location of this group's marker on the map.
 * The new location is calculated as the average lat / lng of all markers
 * currently contained in the group. */
MarkerGroup.prototype.refresh = function () {

    var lat = 0, lng = 0, marker, latlng;

    for (i in this.markers) {
        marker = this.markers[i];
        latlng = getLatLngObject(marker.getLocation());
        lat += latlng.lat;
        lng += latlng.lng;
    }
    lat /= this.markers.length;
    lng /= this.markers.length;

    this.location = {lat: lat, lng: lng};

    if (this.markerLayer.ready)
        this.draw();
}

//------------------------------------------------------------------------------
/* Draws this group's marker on the map. */
MarkerGroup.prototype.draw = function () {

    var overlayProjection = this.markerLayer.getProjection();
    var markerLocation = overlayProjection.fromLatLngToDivPixel(new google.maps.LatLng(this.location));
    var node = this.node;
    var iconData = this.getIconParams();

    var width = iconData.width;
    var height = iconData.height;

    node.attr("src", makeIconLink(iconData));
    node.css("position", "absolute");
    node.css("width", width + "px");
    node.css("height", height + "px");

    node.css("left", (markerLocation.x - width / 2) + "px");
    node.css("top", (markerLocation.y - height) + "px");
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.getLocation = function () {
    return this.location;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.iconHeight = function () {
    return this.getIconParams().height;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.getIconParams = function () {

    var groupIconParams = this.markerLayer.groupIconsParams;
    for (i in groupIconParams) {

        if (this.isMyIconGroup(groupIconParams[i])) {

            if (this.hasSelectedMarker())
                return groupIconParams[i].marker.selected;

            return groupIconParams[i].marker.plain;
        }
    }
    return null;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.isMyIconGroup = function (groupIconParams) {

//    var subgroups = groupIconParams.subgroups;
//    for (i in subgroups)
//        if (this.hasSubGroupMarker(subgroups[i]))
//            return true;
//    return false;

    var subgroups = groupIconParams.subgroups;
    var mySubgroups = Object.keys(this.subgroups);
    
    if (subgroups.length !== mySubgroups.length)
        return false;
    
    mySubgroups.sort();
    for (var i in subgroups)
        if (subgroups[i] !== mySubgroups[i])
            return false;
    
    return true;
}

////------------------------------------------------------------------------------
//MarkerGroup.prototype.hasSubGroupMarker = function (subgroup) {
//    for (i in this.markers)
//        if (!this.subgroups[this.markers[i].id] === subgroup)
//            return false;
//    return true;
//}

//------------------------------------------------------------------------------
MarkerGroup.prototype.hasSelectedMarker = function () {
    for (i in this.markers)
        if (this.markers[i].isSelected())
            return true;
    return false;
}
