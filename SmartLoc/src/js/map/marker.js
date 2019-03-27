
// BASE CLASS OF ALL MAP MARKERS
//==============================================================================
function Marker(id, location, map, domNode, iconParams, markerLayer) {

    this.id = id;
    this.map = map;
    this.domNode = domNode;
    this.markerLayer = markerLayer;

    // dane pobrane z bazy danych dotyczące tego markera
    this.markerData = {};

    // obiekt zawierający parametry, które definiują wygląd ikony
    this.iconParams = iconParams;

    // Inicjalizacja 
    this.visible = true;
    this.selected = false;
    this.marker = new google.maps.Marker({
        position: location,
        map: map,
        clickable: false,
    });

    // ikona
    this.setMyIcon();

    // Zdarzenia
    this.eventListeners = [];
}

//------------------------------------------------------------------------------
Marker.prototype.setMyIcon = function () {
    var iconParams = this.getMyIconParams();
    var iconLink = makeIconLink(iconParams);
    this.marker.setIcon(iconLink);
}

//------------------------------------------------------------------------------
Marker.prototype.getMyIconParams = function () {

    var iconId = '';
    for (var key in this.iconParams)
        iconId += '_' + this.iconParams[key];
    iconId = iconId.substr(1);

    var select = this.selected ? 'selected' : 'plain';

    return markerIconsData[iconId][select];
}

//------------------------------------------------------------------------------
/* eventScope - oba | marker | node  */
Marker.prototype.addEventListener = function (eventType, callback, eventScope) {

    if (eventScope === undefined)
        eventScope = "oba";

    this.addEventListenerPriv(eventType, callback, eventScope);

    this.eventListeners[this.eventListeners.length] = {
        eventType: eventType,
        callback: callback,
        eventScope: eventScope
    };
}

//------------------------------------------------------------------------------
/* eventScope - oba | marker | node  */
Marker.prototype.addEventListenerPriv = function (eventType, callback, eventScope) {

    // setting DOM element event type
    var elementEventType = eventType;
    if (elementEventType === "rightclick")
        elementEventType = "contextmenu";
    if (elementEventType === "togglevisibility")  // Customowe eventType
        return;

    // setting marker event type
    var markerEventType = eventType;
    if (markerEventType === "mouseenter")
        markerEventType = "mouseover";
    
    // setting event scope
    if (eventScope === undefined)
        eventScope = "oba";
        
        
    // adding marker event listener
    if (eventScope === "oba" || eventScope === "marker") {
        this.marker.setClickable(true);
        this.marker.addListener(markerEventType, callback);
    }

    // adding element event listener
    if (eventScope === "oba" || eventScope === "node")
        if (this.domNode !== null && elementEventType !== null)
            $(this.domNode).on(elementEventType, callback);
}

//------------------------------------------------------------------------------
Marker.prototype.setDomNode = function (node) {
    this.domNode = node;

    var listener;

    for (i in this.eventListeners) {
        listener = this.eventListeners[i];
        google.maps.event.clearListeners(this.marker, listener.eventScope);
        this.addEventListenerPriv(listener.eventType, listener.callback, listener.eventScope);
    }
}

//------------------------------------------------------------------------------
Marker.prototype.getDomNode = function () {
    return this.domNode;
}

//------------------------------------------------------------------------------
Marker.prototype.setVisibility = function (visible) {

    this.marker.setMap(visible ? this.map : null);

    this.visible = visible;

    var listener;
    for (i in this.eventListeners) {
        listener = this.eventListeners[i];
        if (listener.eventType == "togglevisibility")
            listener.callback(this);
    }
}

//------------------------------------------------------------------------------
Marker.prototype.isVisible = function () {
    return this.visible;
}

//------------------------------------------------------------------------------
Marker.prototype.setData = function (markerData) {
    this.markerData = markerData;
}

//------------------------------------------------------------------------------
Marker.prototype.getData = function () {
    return this.markerData;
}

//------------------------------------------------------------------------------
Marker.prototype.getId = function () {
    return this.id;
}

//------------------------------------------------------------------------------
Marker.prototype.getLocation = function () {
    return getLatLngObject(this.marker.getPosition());
}

//------------------------------------------------------------------------------
Marker.prototype.getMarker = function () {
    return this.marker;
}

//------------------------------------------------------------------------------
Marker.prototype.iconHeight = function () {
    return this.getMyIconParams().height;
}

//------------------------------------------------------------------------------
Marker.prototype.setSelection = function (selected) {
//    if (this.selected == selected) {
//        google.maps.event.trigger(this, 'click', {});        
//    }
//    else
    this.selected = selected;
//    this.marker.setIcon(selected ? this.selectedIcon : this.mainIcon);
    this.setMyIcon();
}

//------------------------------------------------------------------------------
Marker.prototype.isSelected = function () {
    return this.selected;
}

//------------------------------------------------------------------------------
Marker.prototype.getLayerName = function () {
    return this.markerLayer;
}

