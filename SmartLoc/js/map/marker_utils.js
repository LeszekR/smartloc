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

