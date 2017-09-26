
// TRUCK MARKER
//==============================================================================
MarkerTruck.prototype = Object.create(Marker.prototype);
//------------------------------------------------------------------------------
function MarkerTruck(id, location, domNode, newMsg) {
    var iconNewMsg = newMsg === 't' ? 'newMessage' : 'default';   
    this.constructor(id, location, truckMap, domNode, {iconId: 'truck', msg: iconNewMsg}, 'trucks');
}

//------------------------------------------------------------------------------
MarkerTruck.prototype.setNewMsg = function (newMsg) {
    this.iconParams.msg = newMsg ? 'newMessage' : 'default';
    this.setMyIcon();
}


// NEW ORDER MARKER
//==============================================================================
MarkerNewOrder.prototype = Object.create(Marker.prototype);
//------------------------------------------------------------------------------
function MarkerNewOrder(id, location, domNode) {
    this.constructor(id, location, routeMap, domNode, {iconId: 'newOrder'}, 'trucks');
}


