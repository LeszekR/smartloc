//==============================================================================
function MarkerGroup(map, markerGroupLayer) {
    this.map = map;
    this.markerGroupLayer = markerGroupLayer; // Nadrzędna warstwa grup
    this.markers = []; // Markeri w grupie
    this.subgroups = {}; // map Id markera -> subgroup
    this.location = {}; // Pozycja groups

    // Ikona groups
    var node = $(document.createElement("img"));
    markerGroupLayer.getDomNode().get(0).appendChild($(node).get(0));

    this.node = node;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.addMarker = function (marker, subgroup) {

    if (typeof (subgroup) === 'undefined' || subgroup === null)
        subgroup = "1";

    if (this.subgroups[marker.getId()] !== undefined) {
//        debugLog("Marker " + marker.getId() + " is already in this group!");
        return;
    }

    this.markers[this.markers.length] = marker
    this.subgroups[marker.getId()] = subgroup;

    marker.getMarker().setMap(null);
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.deleteMarker = function (marker) {
    var index = this.markers.indexOf(marker);

    if (index == -1) {
        return false;
    }

    this.markers.splice(index, 1);
    delete this.subgroups[marker.getId()];

    if (marker.isVisible()) {
        marker.getMarker().setMap(this.map);
    }
    if (this.markers.length == 0) {
        this.hide(); // Usunięty zostanie przy odświeżaniu mapy
    }
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.deleteAll = function () {
    for (var i in this.markers) {
        var marker = this.markers[i];
        if (marker.isVisible()) {
            marker.getMarker().setMap(this.map);
        }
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
    return (this.subgroups[marker.getId()] != null);
}


//------------------------------------------------------------------------------
MarkerGroup.prototype.refresh = function () {
    var lat = 0;
    var lng = 0;
    for (i in this.markers) {
        var marker = this.markers[i];
        var latlng = getLatLngObject(marker.getLocation());
        lat += latlng.lat;
        lng += latlng.lng;
    }
    lat /= this.markers.length;
    lng /= this.markers.length;

    this.location = {lat: lat, lng: lng};

    if (this.markerGroupLayer.ready) {
        this.draw();
    }
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.draw = function () {
    var overlayProjection = this.markerGroupLayer.getProjection();

    var markerLocation = overlayProjection.fromLatLngToDivPixel(new google.maps.LatLng(this.location));

    var node = this.node;

    var iconData = this.getMarkerOptions();

    var width = iconData.width;
    var height = iconData.height;

    node.attr("src", createMarkerIcon(iconData));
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
MarkerGroup.prototype.markerHeight = function () {
    return this.getMarkerOptions().height;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.getMarkerOptions = function () {
    for (i in this.markerGroupLayer.groupIconsData) {
        var options = this.markerGroupLayer.groupIconsData[i];

        if (this.isGroupIconValid(options)) {
            if (this.hasSelecterMarker(this.markers)) {
                return options.marker.selected;
            }
            return options.marker._default;
        }
    }
    return null;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.isGroupIconValid = function (groupIconData) {
    for (i in groupIconData.subgroups) {
        var subgroup = groupIconData.subgroups[i];
        if (!this.hasSubGroupMarker(this.markers, subgroup)) {
            return false;
        }
    }
    return true;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.hasSubGroupMarker = function (markers, subgroup) {
    for (i in markers) {
        var marker = markers[i];
        if (this.subgroups[marker.id] == subgroup) {
            return true;
        }
    }
    return false;
}

//------------------------------------------------------------------------------
MarkerGroup.prototype.hasSelecterMarker = function (markers) {
    for (i in markers) {
        var marker = markers[i];
        if (marker.isSelected()) {
            return true;
        }
    }
    return false;
}
