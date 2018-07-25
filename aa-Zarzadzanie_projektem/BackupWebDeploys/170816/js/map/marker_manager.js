
function MarkerManager(map, options) {
    if (typeof (options) == 'undefined' || options === null) {
        options = {};
    }
    // Przepisanie danych
    this.map = map;

    // Inicjalizacja danych
    this.markers = []; // Wszystkie markers mapy
    this.groups = {}; // Lista osobnych grup markerów (warstw)
    this.markersGroupsMap = {}; // map marker->group

    this.markerInformationTimer = null; // rączka od setTimeout używana przy showywaniu dymków

    // {eventType: "", eventScope: "marker|node|oba", callback: "", callbackPriv: "", eventSenderType="marker|group"}
    // callbackPriv ma za zadanie wywołać funkcję
    this.eventListeners = [];

    this.markerInformationLayer = new MarkerInformationLayer(this.map, this);

    this.ctrl = false; // Google mapy nie przekazują tych danych w eventach
    this.shift = false;

    if (options.advancedSelectionEnabled === true) {
        // Zaznaczanie z ctrl i shift
        // Shift działa dzięki sprawdzaniu kolejności powiązanych nodeów
        (function (markerManager) {
            $(window).keydown(function (e) {
                if (e.which == 16) {
                    markerManager.shift = true;
                }
                if (e.which == 17) {
                    markerManager.ctrl = true;
                }
            });
            $(window).keyup(function (e) {
                if (e.which == 16) {
                    markerManager.shift = false;
                }
                if (e.which == 17) {
                    markerManager.ctrl = false;
                }
            });
        })(this);
    }

    (function (markerManager) {
        markerManager.addEventListener("click", function (marker, markerManager) {
            markerManager.selectionEvent(marker);
        });
        markerManager.addEventListenerGrup("click", function (group) {
            markerManager.selectionEvent(group);
        });
    })(this);
}

//------------------------------------------------------------------------------
MarkerManager.prototype.addMarker = function (marker) {
    var existingMarker = this.getMarker(marker);
    if (existingMarker != null) {
        debugLog("Marker " + existingMarker.getId() + " is already in the marker manager! It will be automatically removed now");
        this.deleteMarker(marker);
    }

    this.markers[this.markers.length] = marker;

    for (var i in this.eventListeners) {
        var listener = this.eventListeners[i];

        if (listener.eventSenderType != "marker") {
            continue;
        }
        if (listener.eventType == "selected" || listener.eventType == "deselected") { // Customowe eventType
            continue;
        }

        var eventType = listener.eventType;
        var callbackPriv = listener.callbackPriv;
        var eventScope = listener.eventScope;

        marker.addEventListener(eventType, callbackPriv, eventScope);
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.addMarkerToGroup = function (marker, group, podgroup) {
    if (typeof (podgroup) == 'undefined' || podgroup === null) {
        podgroup = "1";
    }
    var marker = this.getMarker(marker);

    if (marker == null || this.groups[group] == undefined) {
        return false;
    }

    this.groups[group].addMarker(marker, podgroup);
    this.markersGroupsMap[marker.getId()] = group;

    return true;
}

//------------------------------------------------------------------------------
MarkerManager.prototype.deleteMarkerFromGroup = function (marker) {
    var marker = this.getMarker(marker);
    var group = this.markersGroupsMap[marker.getId()];

    if (marker == null || group === undefined) {
        return false;
    }

    var wasPreviouslyVisible = marker.isVisible();

    this.groups[group].deleteMarker(marker);
    delete this.markersGroupsMap[marker.getId()];

    marker.setVisibility(wasPreviouslyVisible);

    return true;
}

//------------------------------------------------------------------------------
MarkerManager.prototype.utworzGrupe = function (id, markerIconsData) {
    var group = new MarkerGroupsLayer(this.map, this, markerIconsData);

    for (var i in this.eventListeners) {
        var listener = this.eventListeners[i];

        if (listener.eventSenderType != "group") {
            continue;
        }

        var eventType = listener.eventType;
        var callback = listener.callback;

        group.addEventListener(eventType, callback);
    }

    this.groups[id] = group;
}

//------------------------------------------------------------------------------
MarkerManager.prototype.deleteMarker = function (marker) {
    var index = this.getMarkerIndex(marker);
    if (index == null) {
        return false;
    }

    var id = this.markers[index].getId();

    if (this.markersGroupsMap[id] != null) {
        this.deleteMarkerFromGroup(this.markers[index]);
        this.refreshGroups();
    }
    this.markers[index].setVisibility(false);
    this.markers.splice(index, 1);
    return true;
}

//------------------------------------------------------------------------------
MarkerManager.prototype.deleteAll = function () {
    for (var i in this.markers) {
        var marker = this.markers[i];

        this.deleteMarkerFromGroup(marker);
        marker.setVisibility(false);
    }
    this.refreshGroups();
    this.markers = [];
    return true;
}

//------------------------------------------------------------------------------
MarkerManager.prototype.getMarker = function (marker) {
    var index = this.getMarkerIndex(marker);
    if (index == null) {
        return null;
    }
    return this.markers[index];
}

//------------------------------------------------------------------------------
MarkerManager.prototype.getMarkerIndex = function (marker) {
    for (var i in this.markers) {
        if (this.markers[i] == marker) {
            return i;
        }
        if (this.markers[i].getId() == marker) {
            return i;
        }
        if (this.markers[i].getMarker() == marker) {
            return i;
        }
        if ($(this.markers[i].getDomNode()).is(marker)) {
            return i;
        }
    }
    return null;
}

//------------------------------------------------------------------------------
// Element - marker albo group
MarkerManager.prototype.selectionEvent = function (node) {
    var markers;
    if (node.__proto__.constructor == Marker) { // Marker
        markers = [node]
    }
    else { // Grupa
        markers = node.getAllMarkers();
    }

    var chosen = [];

    if (this.ctrl) {
        chosen = this.getSelectedMarkers();
    }
    if (this.shift) {
        document.getSelection().removeAllRanges();

        if (markers.length == 1) {
            var selected = this.getSelectedMarkers();

            var from = $(selected[selected.length - 1].getDomNode()).index();
            var to = $(markers[0].getDomNode()).index();

            if (to < from) {
                var tmp = from;
                from = to;
                to = tmp;
            }

            if (!this.ctrl) {
                chosen = [selected[selected.length - 1]];
            }

            for (i in this.markers) {
                var marker = this.markers[i];
                var location = $(marker.getDomNode()).index();

                if (from < location && location <= to) {
                    if (chosen.indexOf(marker) < 0) {
                        chosen[chosen.length] = marker;
                    }
                }
            }
        }
    }
    else {
        var select = false;
        for (var i in markers) {
            var marker = markers[i];

            if (!marker.isSelected()) {
                select = true;
            }
        }

        if (select) {
            for (var i in markers) {
                var marker = markers[i];

                if (chosen.indexOf(marker) < 0) {
                    chosen[chosen.length] = marker;
                }
            }
        }
        else { // usuń selectenie
            for (var i in markers) {
                var marker = markers[i];

                var index = chosen.indexOf(marker)

                if (index >= 0) {
                    chosen.splice(index, 1);
                }
            }
        }
    }

    this.selectMarkers(chosen);
    this.centerAllMarkers(true);
}

//------------------------------------------------------------------------------
MarkerManager.prototype.selectMarkers = function (chosen) {
    var indexy = [];

    for (var i in chosen) {
        indexy[indexy.length] = this.getMarkerIndex(chosen[i]);
    }

    for (var i in this.markers) {
        var marker = this.markers[i];

        if (indexy.indexOf(i) >= 0) {
            marker.setSelection(true);
            this.notifySelection(marker);
        }
        else {
            if (marker.isSelected()) {
                marker.setSelection(false);
                this.notifyDeselection(marker);
            }
        }
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.deselectAll = function () {
    for (var i in this.markers) {
        var marker = this.markers[i];
        if (marker.isSelected()) {
            marker.setSelection(false);
            this.notifyDeselection(marker);
        }
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.notifySelection = function (marker) {
    for (var i in this.eventListeners) {
        var listener = this.eventListeners[i];

        if (listener.eventSenderType != "marker") {
            continue;
        }
        if (listener.eventType != "selected") {
            continue;
        }

        listener.callback(marker);
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.notifyDeselection = function (marker) {
    for (var i in this.eventListeners) {
        var listener = this.eventListeners[i];

        if (listener.eventSenderType != "marker") {
            continue;
        }
        if (listener.eventType != "deselected") {
            continue;
        }

        listener.callback(marker);
    }
}

//------------------------------------------------------------------------------
/*
 eventScope - oba, marker, node
 callback dostanie dwa parametry - marker i wysyłajacy menedzer markerow
 */
MarkerManager.prototype.addEventListener = function (eventType, callback) {
    if (typeof (eventScope) == 'undefined' || eventScope === null) {
        eventScope = "oba";
    }

    (function (markerManager, callback) {
        callbackPriv = function (e) {
            var node = this;
            var marker = markerManager.getMarker(node);
            callback(marker, markerManager);
        };

        markerManager.addEventListenerPriv(eventType, callback, eventScope, callbackPriv, "marker");
    })(this, callback);
}

//------------------------------------------------------------------------------
MarkerManager.prototype.addEventListenerGrup = function (eventType, callback) {
    this.addEventListenerPriv(eventType, callback, "", callback, "group");
}

//------------------------------------------------------------------------------
MarkerManager.prototype.addEventListenerPriv = function (eventType, callback, eventScope, callbackPriv, eventSenderType) {
    this.eventListeners[this.eventListeners.length] = {
        eventType: eventType,
        callback: callback,
        callbackPriv: callbackPriv,
        eventScope: eventScope,
        eventSenderType: eventSenderType,
    };
}

//------------------------------------------------------------------------------
MarkerManager.prototype.centerAllMarkers = function (selectedOnly) {
    if (typeof (selectedOnly) == 'undefined' || selectedOnly === null) {
        selectedOnly = false;
    }

    var mapBounds = new google.maps.LatLngBounds();
    var previousBounds = this.map.getBounds();
    var center = false;
    if (previousBounds === undefined) {
        center = true;
    }

    if (this.markers.length === 0) {
        mapBounds.extend({"lat": 59.76, "lng": 8.60});
        mapBounds.extend({"lat": 43.14, "lng": 28.02});
    }

    else {
        for (var i in this.markers) {
            var marker = this.markers[i];

            if ((!selectedOnly || marker.isSelected()) && marker.isVisible()) {
                mapBounds.extend(marker.getLocation());

                if (!center && !previousBounds.contains(marker.getLocation())) {
                    center = true;
                }
            }
        }
    }

    if (center) {
//        this.map.setOptions({maxZoom: 15});
        this.map.fitBounds(mapBounds);
//        this.map.setOptions({maxZoom: null});

        zoomChangeBoundsListener =
                google.maps.event.addListenerOnce(this.map, 'bounds_changed', function (event) {
                    if (this.getZoom() > 15) {
                        this.setZoom(15);
                    }
                    google.maps.event.removeListener(zoomChangeBoundsListener);
                });
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.centerOnMarker = function (marker) {
    var marker = this.getMarker(marker);

    if (this.map.getBounds() !== undefined && !this.map.getBounds().contains(marker.getLocation())) {
        this.map.setCenter(marker.getLocation());
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.getSelectedMarkers = function () {
    var result = [];

    for (var i in this.markers) {
        var marker = this.markers[i];
        if (marker.isSelected()) {
            result[result.length] = marker;
        }
    }

    return result;
}

//------------------------------------------------------------------------------
MarkerManager.prototype.showAllMarkers = function () {
    for (var i in this.markers) {
        var marker = this.markers[i];
        if (!marker.isVisible()) {
            marker.setVisibility(true);
        }
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.showSelectedOnly = function () {
    for (var i in this.markers) {
        var marker = this.markers[i];

        var isVisible = marker.isVisible();
        var isSelected = marker.isSelected();

        if (isVisible != isSelected) {
            marker.setVisibility(isSelected);
        }
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.showMarkerInformation = function (node, data, delay) {
    clearTimeout(this.markerInformationTimer);

    var markerInformationLayer = this.markerInformationLayer;

    this.markerInformationTimer = setTimeout(function () {
        markerInformationLayer.show(node, data);
    }, delay);
}

//------------------------------------------------------------------------------
MarkerManager.prototype.hideMarkerInformation = function () {
    clearTimeout(this.markerInformationTimer);
    this.markerInformationLayer.hide();
}

//------------------------------------------------------------------------------
MarkerManager.prototype.refreshGroups = function () {
    for (var i in this.groups) {
        this.groups[i].refresh();
    }
}



