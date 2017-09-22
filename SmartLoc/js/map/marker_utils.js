//------------------------------------------------------------------------------
function makeIcon(screen, type, select) {

    var data = markerIconsData[screen][type][select];

    if (data.link === undefined) {

//        var color = data.color.replace("#", "");
//        var starColor = data.starColor;

        if (data.starColor !== undefined) 
//            starColor = starColor.replace("#", "");
            data.link = "https://chart.googleapis.com/chart?chst=d_map_xpin_letter&chld=pin_star|" + 
                        data.letter + "|" + data.color + "|000000|" + data.starColor;
        else 
            data.link = "https://chart.googleapis.com/chart?chst=d_map_pin_letter&chld=" + 
                        data.letter + "|" + data.color;

    }
    return data.link;
}

//------------------------------------------------------------------------------
function mrk(color, letter, starColor = undefined) {

    if (letter === undefined)
        letter = '';

    return {
        color: color,
        letter: letter,
        starColor: starColor,
        width: defaultMarkerWidth,
        height: defaultMarkerHeight,
        link: undefined
    };
}

////------------------------------------------------------------------------------
//function starMarker(color, starColor, width, height) {
//
//    if (width === undefined)
//        width = defaultMarkerWidth;
//
//    if (height === undefined)
//        height = defaultMarkerHeight;
//
//
//    return {
//        color: color,
//        letter: "",
//        starColor: starColor,
//        width: width,
//        height: height,
//        link: undefined
//    };
//}

//------------------------------------------------------------------------------
function extendMarkerData(color, letter, starColor, width, height, extendedData) {
    var data = {
        color: color,
        letter: letter,
        starColor: starColor,
        width: width,
        height: height,
        link: undefined
    };

    // Przepisanie brakujących danych
    for (key in extendedData)
        if (data[key] == undefined)
            data[key] = extendedData[key];

    return data;
}

//------------------------------------------------------------------------------
function enlargeMarker(width, height, extendedData) {
    return extendMarkerData(null, null, null, width, height, extendedData);
}

//------------------------------------------------------------------------------
// source: https://stackoverflow.com/questions/2674392/how-to-access-google-maps-api-v3-markers-div-and-its-pixel-position
function markerScreenXY(marker, map) {
    var markerGoogle = marker.getMarker();

    var scale = Math.pow(2, map.getZoom());
    var nw = new google.maps.LatLng(
            map.getBounds().getNorthEast().lat(),
            map.getBounds().getSouthWest().lng()
            );
    var worldCoordinateNW = map.getProjection().fromLatLngToPoint(nw);
    var worldCoordinate = map.getProjection().fromLatLngToPoint(markerGoogle.getPosition());
    var pixelOffset = new google.maps.Point(
            Math.floor((worldCoordinate.x - worldCoordinateNW.x) * scale),
            Math.floor((worldCoordinate.y - worldCoordinateNW.y) * scale)
            );

    var mapDiv = map.getDiv();
    return {
        x: mapDiv.offsetLeft + pixelOffset.x,
        y: mapDiv.offsetTop + pixelOffset.y
    };
}
