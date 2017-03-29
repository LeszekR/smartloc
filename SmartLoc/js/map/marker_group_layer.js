
MarkerGroupsLayer.prototype = new google.maps.OverlayView();
	  
function MarkerGroupsLayer(map, markerManager, groupIconsData){
	this.map = map;
	this.groupIconsData = groupIconsData;
	
	this.markers = [];
	this.groups = []; // Grupy
	this.subgroups = {}; // Marker -> symbol subgroups
	
	this.eventListeners = [];
	
	this.node = $(document.createElement("div"));
	this.node.css("position", "absolute");

	this.previousZoom = 0;
	
	this.ready = false;
	this.setMap(map);
	
	(function(markerGroupLayer){
		var selectionChangedListener = function(){
			for(i in markerGroupLayer.groups){
				var group = markerGroupLayer.groups[i];
				group.refresh();
			}
		};
		
		markerManager.addEventListener("selected", selectionChangedListener);
		markerManager.addEventListener("deselected", selectionChangedListener);
	})(this);
}

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.onAdd = function() {
	var panes = this.getPanes();
	panes.floatPane.appendChild($(this.node).get(0));
	
	this.previousZoom = this.map.getZoom();
	
	this.ready = true;
	
	(function(markerGroupLayer){
		markerGroupLayer.map.addListener("zoom_changed", function(){
			markerGroupLayer.refresh();
		});
	})(this);
};

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.draw = function() {
	this.refresh();
};

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.onRemove = function() {
	this.node.remove();
	this.node = null;
};

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.refresh = function() {
	// Bliżej - rozbijamy grupę?
	
	for(var i = 0; i < this.groups.length; i++){
		var group = this.groups[i];
		var groupLocation = group.location;
	
		for(var j = 0; j < group.getAllMarkers().length; j++){
			var marker = group.getAllMarkers()[j];
			var markerLocation = marker.getLocation();
			
			if (!marker.isVisible()){
				group.deleteMarker(marker);
				continue;
			}
			
			if (this.distanceInPixels(markerLocation, groupLocation) > groupingDistancePx){ // Wyjmujemy marker z groups
				group.deleteMarker(marker);
			}
		}
	}
	
	// Zarówno po rozbiciu grup jak i po oddaleniu - łączymy markers lub addMarkeremy je do grup?
	//do {
		var anyChange = false;
		
		for(var i = 0; i < this.markers.length; i++){
			var marker1 = this.markers[i];
			
			if (this.getMarkerGroup(marker1) != null){
				continue;
			}
			if (!marker1.isVisible()){
				continue;
			}
			
			var markerLocation1 = marker1.getLocation();
			
			var added = false;
			
			for(var j = 0; j < this.groups.length; j++){
				var group = this.groups[j];
				var groupLocation = group.location;
				
				if (this.distanceInPixels(markerLocation1, groupLocation) < groupingDistancePx){ 
					group.addMarker(marker1, this.podgetMarkerGroup(marker1));
					added = true;
					anyChange = true;
					break;
				}
			}
				
			
			if (!added){ // Jak nie możemy dodać do groups, to może uda się połączyć z innym markersem w nową grupę?
				for(var j = i + 1; j < this.markers.length; j++){
					var marker2 = this.markers[j];
					
					if (this.getMarkerGroup(marker2) != null){
						continue;
					}
					if (!marker2.isVisible()){
						continue;
					}
				
					var markerLocation2 = marker2.getLocation();
					var odl = this.distanceInPixels(markerLocation1, markerLocation2);
					if (odl < groupingDistancePx){ // Łączymy markers w grupę
						this.addGroup([marker1, marker2]);
						anyChange = true;
						break;
					}					
				}
			}
		}
		
		// A może łączymy groups?
		
		for(var i = 0; i < this.groups.length; i++){
			var group1 = this.groups[i];
			var groupLocation1 = group1.location;
			
			for(var j = i + 1; j < this.groups.length; j++){
				var group2 = this.groups[j];
				var groupLocation2 = group2.location;
				
				if (group2 == undefined || group1 == group2){
					continue;
				}
									
				if (this.distanceInPixels(groupLocation1, groupLocation2) < groupingDistancePx){ // Łączymy groups
					var markers = group2.getAllMarkers().slice(); // Slice robi kopię tablicy, inaczej mielibyśmy referencję
				
					group2.deleteAll(); // Potem zostanie deleteMarkerięta całkowicie
	
					for(var k = 0; k < markers.length; k++){
						var marker = markers[k];
						group1.addMarker(marker, this.podgetMarkerGroup(marker));
						anyChange = true;
					}
				}
			}
		}
	//} while(anyChange);
	this.previousZoom = this.map.getZoom();
	
	var groupsCopy = this.groups.slice();
	for(i in groupsCopy){
		var group = groupsCopy[i];
		
		if (group.getMarkersCount() <= 1){
			group.deleteAll();
			
			var index = this.groups.indexOf(group);
			this.groups.splice(index, 1);
			
			group.hide();
		}
	}
	
	for(i in this.groups){
		var group = this.groups[i];
		group.refresh();
	}
};

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.addGroup = function(markers){
	var group = new MarkerGroup(this.map, this);
	
	this.groups[this.groups.length] = group;

	for(var i in markers){
		var marker = markers[i];
		group.addMarker(marker, this.podgetMarkerGroup(marker));
	}
	
	this.addAllEventsListener(group);
	
	group.refresh();
}

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.getMarkerGroup = function(marker) {
	for(var i in this.groups){
		var group = this.groups[i];
		if (group.contains(marker)){
			return group;
		}
	}
	return null;
}

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.podgetMarkerGroup = function(marker) {
	return this.subgroups[marker.getId()];
}

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.addMarker = function(marker, subgroup) {
	this.markers[this.markers.length] = marker;
	this.subgroups[marker.id] = subgroup;
	
	var overlayProjection = this.getProjection();
	
	var markerLocation = marker.getLocation();
	
	var chosenGroup;
	for(i in this.groups){
		var group = this.groups[i];
		var groupLocation = group.location;
		
		if (this.distanceInPixels(markerLocation, groupLocation) < groupingDistancePx){
			chosenGroup = group;
			break;
		}
	}
	if (chosenGroup === undefined){
		for(var i in this.markers){
			var marker2 = this.markers[i];
			
			if (marker == marker2){
				continue;
			}
			if (this.getMarkerGroup(marker2) != null){
				continue;
			}
			
			var markerLocation2 = marker2.getLocation();
			
			if (this.distanceInPixels(markerLocation, markerLocation2) < groupingDistancePx){
				chosenGroup = this.addGroup([marker, marker2]);
				break;
			}
		}
	}
	
	if (chosenGroup !== undefined){
		group.addMarker(marker, subgroup);
		chosenGroup.refresh();
	}
	
	
	(function(markerGroupLayer){
		marker.addEventListener("togglevisibility", function(marker){
			if (marker.isVisible()){
				markerGroupLayer.refresh();
			}
			else {
				var group = markerGroupLayer.getMarkerGroup(marker);
				if (group != null){
					group.deleteMarker(marker);
				}
			}
		});
	})(this);
};

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.distanceInPixels = function(latlng1, latlng2) {
	latlng1 = getLatLngObject(latlng1);
	latlng2 = getLatLngObject(latlng2);
	
	var res = getDistanceInMeters(latlng1, latlng2) / getMetersPerPixel(latlng1.lat, this.map.getZoom());
	//console.log(res);
	return res;
};

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.deleteMarkerMarker = function(marker) {	
	var index = this.markers.indexOf(marker);
	if (index == -1){
		return false;
	}
	
	this.markers.splice(index, 1);
	
	var group = this.getMarkerGroup(marker);
	if (group == null){
		return true;
	}
	group.deleteMarker(marker);
	group.refresh();
	
	return true;
};

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.getDomNode = function() {
	return $(this.node);
};


//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.addEventListener = function(eventType, callback){
	for(var i in this.groups){
		this.addEventListenerPriv(this.groups[i], eventType, callback);
	}
	
	this.eventListeners[this.eventListeners.length] = {
		eventType: eventType,
		callback: callback,
	};
}

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.addAllEventsListener = function(group){
	for(var i in this.eventListeners){
		var listener = this.eventListeners[i];
		
		this.addEventListenerPriv(group, listener.eventType, listener.callback);
	}
}

//------------------------------------------------------------------------------
MarkerGroupsLayer.prototype.addEventListenerPriv = function(group, eventType, callback){
	var node = group.node;
	
	(function(group, callback){
		node.on(eventType, function(){
			callback(group);
		});
	})(group, callback);
}

