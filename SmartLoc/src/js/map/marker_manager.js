
function MarkerManager(map, options) {

    if (typeof (options) === 'undefined' || options === null)
        options = {};

    this.map = map;
    this.markers = []; // Wszystkie markery mapy
    this.markerLayers = {}; // Lista osobnych warstw markerów ("trucks", "route", itd) - zawierających markery oraz grupy markerów pod wspólną ikoną
    this.markerInformationTimer = null; // rączka od setTimeout używana przy chowaniu dymków
    this.markerInformationLayer = new MarkerInformationLayer(this.map, this);
    this.eventListeners = [];
   
//    MarkerManager eventListener object contains the following fields:
//        eventType: eventType,
//        callback: callback,
//        callbackPriv: callbackPriv,
//        eventScope: eventScope,
//        eventSenderType: eventSenderType,


    // Zaznaczanie z ctrl i shift - shift działa dzięki sprawdzaniu kolejności powiązanych węzłów
    // Google mapy nie przekazują tych danych w eventach
    this.ctrl = false; 
    this.shift = false;

    var thisManager = this;
    var shiftCtrl = function (e, active) {
        if (e.which == 16)
            thisManager.shift = active;
        if (e.which == 17)
            thisManager.ctrl = active;
    };

    if (options.advancedSelectionEnabled === true) {
        $(window).keydown(function (e) {
            shiftCtrl(e, true)
        });
        $(window).keyup(function (e) {
            shiftCtrl(e, false)
        });
    }


    // {eventType: "", eventScope: "marker|node|oba", callback: "", callbackPriv: "", eventSenderType="marker|group"}

    thisManager.addEventListener("click", function (marker) {
        thisManager.selectionEvent(marker);
    });
    thisManager.addEventListenerGrup("click", function (group) {
        thisManager.selectionEvent(group);
    });
}

//------------------------------------------------------------------------------
MarkerManager.prototype.makeMarkerLayer = function (group, markerIconsData) {

    var markerLayer = new MarkerLayer(this.map, this, markerIconsData);

    var listener, eventType, callback;

    for (var i in this.eventListeners) {
        listener = this.eventListeners[i];

        if (listener.eventSenderType !== "group")
            continue;

        eventType = listener.eventType;
        callback = listener.callback;

        markerLayer.addEventListener(eventType, callback);
    }
    this.markerLayers[group] = markerLayer;
}

//------------------------------------------------------------------------------
//MarkerManager.prototype.addMarker = function (newMarker) {
MarkerManager.prototype.addMarker = function (marker) {

    if (this.getMarker(marker) !== null)
        this.deleteMarker(marker);

    this.markers[this.markers.length] = marker;

    var listener;

    for (var i in this.eventListeners) {

        listener = this.eventListeners[i];

        if (listener.eventSenderType !== "marker")
            continue;
        if (listener.eventType === "selected" || listener.eventType === "deselected")  // Customowe eventType
            continue;

        marker.addEventListener(listener.eventType, listener.callbackPriv, listener.eventScope);
    }

    this.markerLayers[marker.getLayerName()].addMarker(marker);
}

////------------------------------------------------------------------------------
////MarkerManager.prototype.addMarkerToGroup = function (newMarker, group, subgroup) {
//MarkerManager.prototype.addMarkerToGroup = function (newMarker, group) {
//
////    var subgroup = newMarker.data.typId;
////    if (typeof (subgroup) === 'undefined' || subgroup === null)
////        subgroup = "1";
//
//    var marker = this.getMarker(newMarker);
////    if (marker === null || this.markerLayers[group] === undefined)
////        return false;
//
//    this.markerLayers[group].addMarker(marker);
//    this.markerToLayerRefs[marker.getId()] = group;
//
//    return true;
//}

//------------------------------------------------------------------------------
//MarkerManager.prototype.deleteMarkerFromGroup = function (marker) {
//    var marker = this.getMarker(delMarker);
//    var group = this.markerToLayerRefs[marker.getId()];

//    if (marker == null || group === undefined)
//    if (this.getMarker(marker) === null)
//        return false;

//    var wasPreviouslyVisible = marker.isVisible();

//    this.markerLayers[group].deleteMarker(marker);
//    delete this.markerToLayerRefs[marker.getId()];
//    this.markerLayers[marker.getLayerName()].deleteMarker(marker);

//    marker.setVisibility(wasPreviouslyVisible);
//
//    return true;
//}

//------------------------------------------------------------------------------
MarkerManager.prototype.deleteMarker = function (marker) {

    var index = this.getMarkerIndex(marker);
    if (index === null)
        return false;
    
    let markerObj = this.markers[index];

//    var id = this.markers[index].getId();
//
//    if (this.markerToLayerRefs[id] !== null) {
//        this.deleteMarkerFromGroup(this.markers[index]);
//        this.deleteMarkerFromGroup(marker);
    this.markerLayers[markerObj.getLayerName()].deleteMarker(marker);
    this.refreshGroups();
//    }
    this.markers[index].setVisibility(false);
    this.markers.splice(index, 1);
//    return true;
}

//------------------------------------------------------------------------------
MarkerManager.prototype.deleteAll = function () {

    var marker;
    for (var i in this.markers) {
        marker = this.markers[i];
//        this.deleteMarkerFromGroup(marker);
        this.markerLayers[marker.getLayerName()].deleteMarker(marker);
        marker.setVisibility(false);
    }
    this.refreshGroups();
    this.markers = [];
//    return true;
}

//------------------------------------------------------------------------------
MarkerManager.prototype.getMarker = function (marker) {
    var index = this.getMarkerIndex(marker);
    if (index === null)
        return null;
    return this.markers[index];
}

//------------------------------------------------------------------------------
MarkerManager.prototype.getMarkerIndex = function (marker) {
    for (var i in this.markers) {

        if (this.markers[i] == marker)
            return i;

        if (this.markers[i].getId() == marker)
            return i;

        if (this.markers[i].getMarker() == marker)
            return i;

        if ($(this.markers[i].getDomNode()).is(marker))
            return i;
    }
    return null;
}

//------------------------------------------------------------------------------
// Element - marker albo grupa
MarkerManager.prototype.selectionEvent = function (node) {

    var markers;
    if (node.__proto__.constructor == Marker)  
        markers = [node]
    else  
        markers = node.getAllMarkers();


    var selectedMarkers = [];

    if (this.ctrl)
        selectedMarkers = this.getSelectedMarkers();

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

            if (!this.ctrl)
                selectedMarkers = [selected[selected.length - 1]];

            var marker, location;
            for (i in this.markers) {
                marker = this.markers[i];
                location = $(marker.getDomNode()).index();

                if (from < location && location <= to)
                    if (selectedMarkers.indexOf(marker) < 0)
                        selectedMarkers[selectedMarkers.length] = marker;
            }
        }
    }

    else {
        
        // sprawdź kierunek zmiany zaznaczenia - select czy deselect
        var doSelect = false;
        for (var i in markers)
            if (!markers[i].isSelected()) {
                doSelect = true;
                break;
            }

        // zaznacz marker
        if (doSelect) {
            for (var i in markers)
                if (selectedMarkers.indexOf(markers[i]) < 0)
                    selectedMarkers[selectedMarkers.length] = markers[i];
        }

        // usuń zaznaczenie
        else {
            var index;
            for (var i in markers) {
                index = selectedMarkers.indexOf(markers[i])
                if (index >= 0)
                    selectedMarkers.splice(index, 1);
            }
        }
    }

    this.selectMarkers(selectedMarkers);
    this.centerAllMarkers(true);
}

//------------------------------------------------------------------------------
MarkerManager.prototype.selectMarkers = function (selectedMarkers) {
    var indexy = [];

    for (var i in selectedMarkers)
        indexy[indexy.length] = this.getMarkerIndex(selectedMarkers[i]);


    var marker;

    for (var i in this.markers) {
        marker = this.markers[i];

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
    var marker;
    for (var i in this.markers) {
        marker = this.markers[i];
        if (marker.isSelected()) {
            marker.setSelection(false);
            this.notifyDeselection(marker);
        }
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.notifySelection = function (marker) {
    var listener;

    for (var i in this.eventListeners) {
        listener = this.eventListeners[i];
        if (listener.eventSenderType != "marker")
            continue;
        if (listener.eventType != "selected")
            continue;
        listener.callback(marker);
    }
}

//------------------------------------------------------------------------------
MarkerManager.prototype.notifyDeselection = function (marker) {
    var listener;
    for (var i in this.eventListeners) {
        listener = this.eventListeners[i];

        if (listener.eventSenderType != "marker")
            continue;
        if (listener.eventType != "deselected")
            continue;

        listener.callback(marker);
    }
}

//------------------------------------------------------------------------------
/* eventScope - oba | marker | node
 callback dostanie dwa parametry - marker i wysyłajacy menedzer markerow
 */
MarkerManager.prototype.addEventListener = function (eventType, callback, eventScope) {

    if (typeof (eventScope) == 'undefined' || eventScope === null)
        eventScope = "oba";

    (function (markerManager, callback) {
        callbackPriv = function (e) {
            var node = this;
            var marker = markerManager.getMarker(node);
            callback(marker, markerManager);
        };
//        callbackPriv = function (e) {
//            callback(markerManager.getMarker(this));
//        };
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

    if (typeof (selectedOnly) === 'undefined' || selectedOnly === null)
        selectedOnly = false;

    var mapBounds = new google.maps.LatLngBounds();
    var previousBounds = this.map.getBounds();
    var center = (previousBounds === undefined) ? true : false;

    if (this.markers.length === 0) {
        mapBounds.extend({"lat": 59.76, "lng": 8.60});
        mapBounds.extend({"lat": 43.14, "lng": 28.02});
    }

    else {
        var marker;
        for (var i in this.markers) {
            marker = this.markers[i];

            if ((!selectedOnly || marker.isSelected()) && marker.isVisible()) {
                mapBounds.extend(marker.getLocation());

                if (!center && !previousBounds.contains(marker.getLocation()))
                    center = true;
            }
        }
    }

    if (center)
        setMapBounds(this.map, mapBounds);
}

//------------------------------------------------------------------------------
MarkerManager.prototype.centerOnMarker = function (marker) {
//    var marker = this.getMarker(markerToCenterOn);
//    if (this.map.getBounds() !== undefined && !this.map.getBounds().contains(marker.getLocation())) 
//        this.map.setCenter(marker.getLocation());
    this.map.setCenter(this.getMarker(marker).getLocation());
}

//------------------------------------------------------------------------------
MarkerManager.prototype.getSelectedMarkers = function () {
    var result = [];

    for (var i in this.markers)
        if (this.markers[i].isSelected())
            result[result.length] = this.markers[i];

    return result;
}

//------------------------------------------------------------------------------
MarkerManager.prototype.showAllMarkers = function () {
    for (var i in this.markers)
        if (!this.markers[i].isVisible())
            this.markers[i].setVisibility(true);
}

//------------------------------------------------------------------------------
MarkerManager.prototype.showSelectedOnly = function () {

    var marker, isVisible, isSelected;

    for (var i in this.markers) {
        marker = this.markers[i];

        isVisible = marker.isVisible();
        isSelected = marker.isSelected();

        if (isVisible != isSelected)
            marker.setVisibility(isSelected);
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
    for (var i in this.markerLayers)
        this.markerLayers[i].refresh();
}
