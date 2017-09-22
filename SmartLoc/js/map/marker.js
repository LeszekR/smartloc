
function Marker(id, location, map, domNode, iconParams) {

    // Przepisanie danych
    this.id = id;
    this.map = map;
    this.domNode = domNode;
    this.data = {};

    // Inicjalizacja danych
    this.visible = true;
    this.selected = false;

    // Inicjalizacja markera
    this.marker = new google.maps.Marker({
        position: location,
        map: map,
        clickable: false,
    });

    this.iconParams = iconParams;
    setMyIcon();

    // Zdarzenia
    this.eventListeners = [];
}

//------------------------------------------------------------------------------
Marker.prototype.setMyIcon = function() {
    var iconLink = makeIcon(
            this.iconParams.screen,
            this.iconParams.type,
            this.iconParams.select);

    this.marker.setIcon(iconLink);
}

//------------------------------------------------------------------------------
Marker.prototype.setData = function (data) {
    this.data = data;
}

//------------------------------------------------------------------------------
Marker.prototype.getData = function () {
    return this.data;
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
Marker.prototype.getMarker = function () {
    return this.marker;
}

//------------------------------------------------------------------------------
Marker.prototype.markerHeight = function () {
    return this.mainIconDane.height;
}

//------------------------------------------------------------------------------
Marker.prototype.setSelection = function (selected) {
    this.selected = selected;
    this.marker.setIcon(selected ? this.selectedIcon : this.mainIcon);
}

//------------------------------------------------------------------------------
Marker.prototype.isSelected = function () {
    return this.selected;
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
/* eventScope - oba | marker | node  */
Marker.prototype.addEventListener = function (eventType, callback, eventScope) {
    if (eventScope === undefined)
        eventScope = "oba";

    this.addEventListenerPriv(eventType, callback, eventScope);

    this.eventListeners[this.eventListeners.length] = {
        eventType: eventType,
        callback: callback,
        eventScope: eventScope,
    };
}

//------------------------------------------------------------------------------
Marker.prototype.addEventListenerPriv = function (eventType, callback, eventScope) {
    if (eventScope === undefined)
        eventScope = "oba";

    var eventTypeMarker = eventType;
    var eventTypeElement = eventType;

    if (eventTypeElement == "rightclick")
        eventTypeElement = "contextmenu"

    if (eventTypeElement == "mouseenter")
        eventTypeMarker = "mouseover"

    if (eventTypeElement == "togglevisibility")  // Customowe eventType
        return;


    if (eventScope == "oba" || eventScope == "marker") {
        this.marker.setClickable(true);
        this.marker.addListener(eventTypeMarker, callback);
    }

    if (eventScope == "oba" || eventScope == "node") {
        if (this.domNode != null && eventTypeElement != null)
            $(this.domNode).on(eventTypeElement, callback);
    }
}
