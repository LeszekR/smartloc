
// ROUTE ADDRESS MARKER
//==============================================================================
MarkerRouteAddr.prototype = Object.create(Marker.prototype);
//------------------------------------------------------------------------------
function MarkerRouteAddr(id, location, routeAddrType, status) {
    var isVisited = status === 't' ? 'visited' : 'before';
    this.constructor(id, location, routeMap, null, {iconId: routeAddrType, status: isVisited}, 'route');
}

//------------------------------------------------------------------------------
MarkerRouteAddr.prototype.setVisited = function (visited) {
    
    if (visited === 't') {
        this.iconParams.status = 'visited';
        this.markerData.adres.status = 't';
    }
    else {
        this.iconParams.status = 'before';
        this.markerData.adres.status = 'f';
    }

    this.setMyIcon();
}


// ROUTE MESSAGE MARKER
//==============================================================================
MarkerRouteMsg.prototype = Object.create(Marker.prototype);
//------------------------------------------------------------------------------
function MarkerRouteMsg(id, location, domNode) {
    this.constructor(id, location, routeMap, domNode, {iconId: 'message'}, 'route');
}
