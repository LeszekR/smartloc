//------------------------------------------------------------------------------
function createMarkerIcon(data){
	if (data.link === undefined){
		var letter = data.letter;
		if (letter == null){
			letter = "";
		}
		var color = data.color.replace("#", "");
		var starColor = data.starColor;
		
		if (starColor != null){
			starColor = starColor.replace("#", "");
		
			return "https://chart.googleapis.com/chart?chst=d_map_xpin_letter&chld=pin_star|" + letter + "|" + color + "|000000|" + starColor
		}
		else {
			return "https://chart.googleapis.com/chart?chst=d_map_pin_letter&chld=" + letter + "|" + color
		}
	}
	
	return data.link;
}

//------------------------------------------------------------------------------
function mrk(color, letter, starColor, width, height){
	if (letter === undefined){
		letter = "";
	}
	if (width === undefined){
		width = defaultMarkerWidth;
	}
	if (height === undefined){
		height = defaultMarkerHeight;
	}

	return {
		color: color, 
		letter: letter,
		starColor: starColor,
		width: width,
		height: height,
	};
}

//------------------------------------------------------------------------------
function starMarker(color, starColor, width, height){
	if (width === undefined){
		width = defaultMarkerWidth;
	}
	if (height === undefined){
		height = defaultMarkerHeight;
	}

	return {
		color: color, 
		letter: "",
		starColor: starColor,
		width: width,
		height: height,
	};
}

//------------------------------------------------------------------------------
function extendMarkerData(color, letter, starColor, width, height, extendedData){
	var data = {
		color: color, 
		letter: letter,
		starColor: starColor,
		width: width,
		height: height,
	};
	
	// Przepisanie brakujących danych
	for (key in extendedData){
		if (data[key] == undefined){
			data[key] = extendedData[key];
		}
	}
	
	return data;
}

//------------------------------------------------------------------------------
function enlargeMarker(width, height, extendedData){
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
