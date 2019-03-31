
MarkerInfoNode.prototype = new google.maps.OverlayView();

function MarkerInfoNode(map) {
    this.map = map;

    this.location = ""; // Gdzie schować dymek
    this.contents = ""; // Dane do schowania
    this.iconHeight = 0;

    // dymek
    this.node = newMarkerInformationWindow();

    this.setMap(map);
}

//------------------------------------------------------------------------------
MarkerInfoNode.prototype.onAdd = function () {
    var panes = this.getPanes();
    panes.floatPane.appendChild($(this.node).get(0));

    this.previousZoom = this.map.getZoom();

    (function (markerInfoNode) {
        markerInfoNode.map.addListener("zoom_changed", function () {
            markerInfoNode.hide();
        });
    })(this);
};

//------------------------------------------------------------------------------
MarkerInfoNode.prototype.onRemove = function () {
    this.node.remove();
    this.node = null;
};

//------------------------------------------------------------------------------
MarkerInfoNode.prototype.draw = function () {
    if (this.location != null) {
        this.setInfoContentPositionAndShowIt(this.location, this.contents, this.iconHeight);
    }
};

//------------------------------------------------------------------------------
// Set contents and position of the info and show it on screen
MarkerInfoNode.prototype.setInfoContentPositionAndShowIt = function (location, contents, markerHeight) {
    this.location = location;
    this.contents = contents;
    this.iconHeight = markerHeight;

    if (this.node.parent() === null) 
        return;

    // set contents of the window
    this.node.html(contents);

    // set new position on the screen (and map)
    var overlayProjection = this.getProjection();
    var mapHtmlPosition = overlayProjection.fromLatLngToDivPixel(new google.maps.LatLng(this.location));
    var width = this.node.outerWidth();
    var height = this.node.outerHeight();
    var nodeX = mapHtmlPosition.x - width / 2;
    var nodeY = mapHtmlPosition.y - height - markerHeight - bottomMarkerInfoBorder;
    this.node.css("left", nodeX + "px");
    this.node.css("top", nodeY + "px");
    //this.node.css("width", width + "px");
    //this.node.css("height", height + "px");

    // show the info
    this.node.removeClass("ukryj");
};

//------------------------------------------------------------------------------
MarkerInfoNode.prototype.show = function (node, contents) {
    this.setInfoContentPositionAndShowIt(node.getLocation(), contents, node.iconHeight());
};

//------------------------------------------------------------------------------
MarkerInfoNode.prototype.hide = function () {
    this.node.addClass("ukryj");
    this.location = null;
};
