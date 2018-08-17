
MarkerInformationLayer.prototype = new google.maps.OverlayView();

function MarkerInformationLayer(map) {
    this.map = map;

    this.location = ""; // Gdzie schować dymek
    this.contents = ""; // Dane do schowania
    this.iconHeight = 0;

    // dymek
    this.node = newMarkerInformationWindow();

    this.setMap(map);
}

//------------------------------------------------------------------------------
MarkerInformationLayer.prototype.onAdd = function () {
    var panes = this.getPanes();
    panes.floatPane.appendChild($(this.node).get(0));

    this.previousZoom = this.map.getZoom();

    (function (markerInformationLayer) {
        markerInformationLayer.map.addListener("zoom_changed", function () {
            markerInformationLayer.hide();
        });
    })(this);
};

//------------------------------------------------------------------------------
MarkerInformationLayer.prototype.draw = function () {
    if (this.location != null) {
        this.refresh(this.location, this.contents, this.iconHeight);
    }
};

//------------------------------------------------------------------------------
MarkerInformationLayer.prototype.onRemove = function () {
    this.node.remove();
    this.node = null;
};

//------------------------------------------------------------------------------
MarkerInformationLayer.prototype.show = function (node, contents) {
    this.refresh(node.getLocation(), contents, node.iconHeight());
};

//------------------------------------------------------------------------------
MarkerInformationLayer.prototype.refresh = function (location, contents, markerHeight) {
    this.location = location;
    this.contents = contents;
    this.iconHeight = markerHeight;

    if (this.node.parent() == null) {
        return;
    }

    var overlayProjection = this.getProjection();
    var mapHtmlPosition = overlayProjection.fromLatLngToDivPixel(new google.maps.LatLng(this.location));

    this.node.html(contents);

    var width = this.node.outerWidth();
    var height = this.node.outerHeight();

    //this.node.css("width", width + "px");
    //this.node.css("height", height + "px");

    this.node.css("left", (mapHtmlPosition.x - width / 2) + "px");
    this.node.css("top", (mapHtmlPosition.y - height - markerHeight - bottomMarkerInfoBorder) + "px");


    this.node.removeClass("ukryj");
};

//------------------------------------------------------------------------------
MarkerInformationLayer.prototype.hide = function () {
    this.node.addClass("ukryj");
    this.location = null;
};
