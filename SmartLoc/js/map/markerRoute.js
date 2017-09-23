
// ROUTE POINT MARKER
//==============================================================================
MarkerRoute.prototype = Object.create(Marker.prototype);

//------------------------------------------------------------------------------
function MarkerRouteAddr(id, location, routeAddrType, status) {
    var isVisited = status === 't' ? 'visited' : 'before';
    this.constructor(id, location, routeMap, null, {iconId: routeAddrType, status: isVisited});
}

//------------------------------------------------------------------------------
MarkerRoute.prototype.setVisited = function (visited) {
    
    if (visited === 't') {
        this.iconParams.status = 'visited';
        this.data.adres.status = 't';
    }
    else {
        this.iconParams.status = 'before';
        this.data.adres.status = 'f';
    }

    this.setMyIcon();
}


// ROUTE MESSAGE MARKER
//==============================================================================
function MarkerRouteMsg(id, location, domNode) {
    this.constructor(id, location, routeMap, domNode, {iconId: 'message'});
}
