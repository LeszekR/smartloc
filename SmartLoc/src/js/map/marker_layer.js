
MarkerLayer.prototype = new google.maps.OverlayView();

//------------------------------------------------------------------------------
function MarkerLayer(map, markerManager, groupIconParams) {

    // attributes
    this.map = map;
    this.markers = [];
    this.groups = [];
    this.groupIconParams = [];  // params of icons 
    this.eventListeners = [];
    this.node; // DOM node covering the whole map? and receiving events?
    this.previousZoom = 0;
    this.ready = false;
//    this.markerTypes = {};    // map: Marker -> markerType

    // init
    this.groupIconParams = groupIconParams;
    this.node = $(document.createElement("div"));
    this.node.css("position", "absolute");
    this.setMap(map);

    // calculate new location of all marker groups in this layer 
    // on the map and draw them anew
    (function (MarkerLayer) {
        var selectionChangedListener = function () {
            for (i in MarkerLayer.groups)
                MarkerLayer.groups[i].adjustGroupIconPositionOnMap();
        };
        markerManager.addEventListener("selected", selectionChangedListener);
        markerManager.addEventListener("deselected", selectionChangedListener);
    })(this);
}

//------------------------------------------------------------------------------
MarkerLayer.prototype.addMarker = function (marker) {
    this.markers[this.markers.length] = marker;
//    this.markerTypes[marker.id] = marker.markerData.typ;
    this.tryAddMarkerToGroup(marker);
}

//------------------------------------------------------------------------------
MarkerLayer.prototype.tryAddMarkerToGroup = function (marker) {

    var markerLocation = marker.getLocation();
    var group, marker2;

    var chosenGroup;
    for (i in this.groups) {
        group = this.groups[i];
        if (this.distanceInPixels(markerLocation, group.location) < groupingDistancePx) {
            chosenGroup = group;
            break;
        }
    }

    if (chosenGroup === undefined) {
        for (var i in this.markers) {
            marker2 = this.markers[i];
            
            // if this is route map - only look for markers of the same truck and trp. order
            if (marker.markerData.ordTruck != undefined)
                if (marker.markerData.ordTruck != marker2.markerData.ordTruck)
                    continue;

            if (marker === marker2)
                continue;
            if (this.getMarkerGroup(marker2) !== null)
                continue;

            if (this.distanceInPixels(markerLocation, marker2.getLocation()) < groupingDistancePx) {
                chosenGroup = this.newGroup([marker, marker2]);
                break;
            }
        }
    }

    if (chosenGroup !== undefined) {
        chosenGroup.addMarker(marker);
        chosenGroup.adjustGroupIconPositionOnMap();
    }


    (function (MarkerLayer) {
        marker.addEventListener("togglevisibility", function (marker) {
            if (marker.isVisible())
                MarkerLayer.refreshMarkerLayer();

            else {
                var group = MarkerLayer.getMarkerGroup(marker);
                if (group !== null)
                    group.deleteMarker(marker);
            }
        });
    })(this);
};

//------------------------------------------------------------------------------
MarkerLayer.prototype.newGroup = function (markers) {

    var group = new MarkerGroup(this.map, this);
    this.groups[this.groups.length] = group;

    for (var i in markers)
        group.addMarker(markers[i]);

    this.addAllEventsListener(group);
    group.adjustGroupIconPositionOnMap();
}

//------------------------------------------------------------------------------
MarkerLayer.prototype.refreshMarkerLayer = function () {

    // rozbicie grup
    var group, groupLocation, marker, markerLocation, allMarkers;

    for (var i = 0; i < this.groups.length; i++) {

        group = this.groups[i];
        groupLocation = group.location;
        allMarkers = group.getAllMarkers();

        for (var j = 0; j < allMarkers.length; j++) {
            marker = allMarkers[j];

            if (!marker.isVisible()) {
                group.deleteMarker(marker);
                continue;
            }

            // usunięcie markera z grupy
            markerLocation = marker.getLocation();
            if (this.distanceInPixels(markerLocation, groupLocation) > groupingDistancePx)
                group.deleteMarker(marker);
        }
    }


    // dodanie markera do istniejącej grupy
    // ................................................
    var marker1, markerLocation1, added;
    for (var i = 0; i < this.markers.length; i++) {

        marker1 = this.markers[i];

        if (this.getMarkerGroup(marker1) !== null)
            continue;

        if (!marker1.isVisible())
            continue;

        markerLocation1 = marker1.getLocation();
        added = false;

        for (var j = 0; j < this.groups.length; j++) {
            group = this.groups[j];
            groupLocation = group.location;


            if (this.distanceInPixels(markerLocation1, groupLocation) < groupingDistancePx) {
                group.addMarker(marker1);
                added = true;
                break;
            }
        }


        // utworzenie nowej grupy
        // ................................................
        if (!added) {
            var marker2, markerLocation2;

            for (var j = i + 1; j < this.markers.length; j++) {
                marker2 = this.markers[j];

                if (this.getMarkerGroup(marker2) !== null)
                    continue;

                if (!marker2.isVisible())
                    continue;

                // Łączymy markery w grupę
                markerLocation2 = marker2.getLocation();
                if (this.distanceInPixels(markerLocation1, markerLocation2) < groupingDistancePx) {
                    this.newGroup([marker1, marker2]);
                    break;
                }
            }
        }
    }


    // połączenie grup
    // ................................................
    var group1, groupLocation1, group2, groupLocation2;

    for (var i = 0; i < this.groups.length; i++) {
        group1 = this.groups[i];
        groupLocation1 = group1.location;

        for (var j = i + 1; j < this.groups.length; j++) {
            group2 = this.groups[j];
            groupLocation2 = group2.location;

            if (group2 === undefined || group1 === group2)
                continue;

            // połączenie grup
            if (this.distanceInPixels(groupLocation1, groupLocation2) < groupingDistancePx) {
                allMarkers = group2.getAllMarkers().slice();   // Slice robi kopię tablicy, inaczej mielibyśmy referencję

                // Potem zostanie usunięta całkowicie
                group2.deleteAll();

                for (var k = 0; k < allMarkers.length; k++) {
                    marker = allMarkers[k];
                    group1.addMarker(marker);
                }
            }
        }
    }


    this.previousZoom = this.map.getZoom();

    var groupsCopy = this.groups.slice();
    var index;
    for (i in groupsCopy) {
        group = groupsCopy[i];

        if (group.getMarkersCount() <= 1) {
            group.deleteAll();

            index = this.groups.indexOf(group);
            this.groups.splice(index, 1);

            group.hide();
        }
    }

    for (i in this.groups)
        this.groups[i].adjustGroupIconPositionOnMap();
};

//------------------------------------------------------------------------------
MarkerLayer.prototype.onAdd = function () {
    var panes = this.getPanes();
    panes.floatPane.appendChild($(this.node).get(0));

    this.previousZoom = this.map.getZoom();
    this.ready = true;

    (function (MarkerLayer) {
        MarkerLayer.map.addListener("zoom_changed", function () {
            MarkerLayer.refreshMarkerLayer();
        });
    })(this);
};

//------------------------------------------------------------------------------
// Ta implementacja jest niezbędna - wywołuje ją google.api
MarkerLayer.prototype.draw = function () {
    this.refreshMarkerLayer();
};

//------------------------------------------------------------------------------
MarkerLayer.prototype.onRemove = function () {
    this.node.remove();
    this.node = null;
};

//------------------------------------------------------------------------------
MarkerLayer.prototype.getMarkerGroup = function (marker) {
    for (var i in this.groups) 
        if (this.groups[i].contains(marker))
            return this.groups[i];
    return null;
}

////------------------------------------------------------------------------------
//MarkerLayer.prototype.getMarkerSubgroup = function (marker) {
//    return this.markerTypes[marker.getId()];
//}

//------------------------------------------------------------------------------
MarkerLayer.prototype.distanceInPixels = function (latlng1, latlng2) {
    latlng1 = getLatLngObject(latlng1);
    latlng2 = getLatLngObject(latlng2);

    var res = getDistanceInMeters(latlng1, latlng2) / getMetersPerPixel(latlng1.lat, this.map.getZoom());
    //console.log(res);
    return res;
};

//------------------------------------------------------------------------------
MarkerLayer.prototype.deleteMarker = function (marker) {
//    var index = this.markers.indexOf(marker);
//    if (index === -1)
//        return false;

//    this.markers.splice(index, 1);
    this.markers.splice(this.markers.indexOf(marker), 1);

    var group = this.getMarkerGroup(marker);
    if (group === null)
        return true;

    group.deleteMarker(marker);
    group.adjustGroupIconPositionOnMap();

    return true;
};

//------------------------------------------------------------------------------
MarkerLayer.prototype.getDomNode = function () {
    return $(this.node);
};

//------------------------------------------------------------------------------
MarkerLayer.prototype.addEventListener = function (eventType, callback) {
    for (var i in this.groups) {
        this.addEventListenerPriv(this.groups[i], eventType, callback);
    }

    this.eventListeners[this.eventListeners.length] = {
        eventType: eventType,
        callback: callback,
    };
}

//------------------------------------------------------------------------------
MarkerLayer.prototype.addAllEventsListener = function (group) {
    for (var i in this.eventListeners) {
        var listener = this.eventListeners[i];

        this.addEventListenerPriv(group, listener.eventType, listener.callback);
    }
}

//------------------------------------------------------------------------------
MarkerLayer.prototype.addEventListenerPriv = function (group, eventType, callback) {
    var node = group.node;

    (function (group, callback) {
        node.on(eventType, function () {
            callback(group);
        });
    })(group, callback);
}

