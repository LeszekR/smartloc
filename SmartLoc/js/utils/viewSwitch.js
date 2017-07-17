// timer params
var timer = null;
var activeView = "currentOrders";
var frozenView;

//==============================================================================
function wczytaj(funkcja) {

    pokazProgres();
    setTimeout(function () {
        try {
            funkcja();
        }
        catch (ex) {
            throw ex;
        }
        finally {
            ukryjProgres();
        }
    }, 1);
}

//------------------------------------------------------------------------------
function stopTimer() {
    if (timer !== null)
        clearInterval(timer);
    timer = null;
}

//------------------------------------------------------------------------------
function activateTimer(viewName) {
    
    stopTimer();
    
    activeView = viewName;

    switch (viewName) {
        case "currentOrders":
            switchOrdersView();
            refreshMap(truckMap);
            timer = setInterval(makeTruckList, refreshInterval);
            break;

        case "closedOrders":
            switchOrdersView();
            makeTruckList();
            refreshMap(truckMap);
            break;

        case "route":
            if (currentOrderId !== oldOrderId) {
                refreshRouteView();
                oldOrderId = currentOrderId;
            }
            refreshMap(routeMap);
            timer = setInterval(refreshRouteView, refreshInterval * 4);
            break;
    }
}
