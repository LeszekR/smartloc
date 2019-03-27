//==============================================================================
function MarkerGroup(map, markerLayer) {

    this.map = map;
    this.markerLayer = markerLayer; // Nadrzędna warstwa grup
    this.markers = [];              // Markery w grupie
    this.markerTypes = {};          // Rodzaje markerów w tej grupie
    this.location = {};             // Pozycja ikony tej groupy na mapie
    this.node;                      // DOM node gdzie będzie ikona tej grupy

    // ikona
    var node = $(document.createElement("img"));
    markerLayer.getDomNode().get(0).appendChild($(node).get(0));
    this.node = node;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.addMarker = function (marker) {

    var markerType = marker.getData().typ;

    if (this.markerTypes[markerType] === undefined)
        this.markerTypes[markerType] = 1;
    else
        this.markerTypes[markerType]++;

//    if (this.markerTypes[marker.getId()] !== undefined)
//        return;

    this.markers[this.markers.length] = marker
//    this.markerTypes[marker.getId()] = subgroup;

    marker.getMarker().setMap(null);
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.deleteMarker = function (marker) {

//    delete this.markerTypes[marker.getId()];
    var markerType = marker.getData().typ;
    if (this.markerTypes[markerType] === 1)
        delete this.markerTypes[markerType];
    else
        this.markerTypes[markerType]--;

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
    this.markerTypes = {};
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
    return (this.markerTypes[marker.getData().typ] !== null);
}

//------------------------------------------------------------------------------
/* Sets new location of this group's marker on the map.
 * The new location is calculated as the average lat / lng of all markers
 * currently contained in the group. */
MarkerGroup.prototype.adjustGroupIconPositionOnMap = function () {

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

    var groupIconParams = this.markerLayer.groupIconParams;
    for (let i in groupIconParams) {

        if (this.isMyIconGroup(groupIconParams[i])) {

            if (this.hasSelectedMarker())
                return groupIconParams[i].markerIcon.selected;

            return groupIconParams[i].markerIcon.plain;
        }
    }
    return null;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.isMyIconGroup = function (groupIconParams) {

//    var markerTypes = groupIconParams.markerTypes;
//    for (i in markerTypes)
//        if (this.hasSubGroupMarker(markerTypes[i]))
//            return true;
//    return false;

    var markerTypes = groupIconParams.markerTypes;
    var myMarkerTypes = Object.keys(this.markerTypes);
    
    if (markerTypes.length !== myMarkerTypes.length)
        return false;
    
    myMarkerTypes.sort();
    for (var i in markerTypes)
        if (markerTypes[i] !== myMarkerTypes[i])
            return false;
    
    return true;
}

////------------------------------------------------------------------------------
//MarkerGroup.prototype.hasSubGroupMarker = function (subgroup) {
//    for (i in this.markers)
//        if (!this.markerTypes[this.markers[i].id] === subgroup)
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
