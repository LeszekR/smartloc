var timer = null;
var activeView = "currentOrders";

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
function activateView(viewName) {
    if (timer != null)
        clearInterval(timer);

    activeView = viewName;

    switch (viewName) {
        case "currentOrders":
            makeTruckList();
            refreshMap(truckMap);
            timer = setInterval(makeTruckList, refreshInterval);
            break;

        case "closedOrders":
            makeTruckList();
            refreshMap(truckMap);
            break;

        case "unassignedOrders":
            break;

        case "route":
            refreshRouteView();
            refreshMap(routeMap);
            timer = setInterval(refreshRouteView, refreshInterval, currentOrderId, true);
            break;

        case "picture":
            break;

        case "newMessage":
            break;

        default:
            debugLog("Invalid view name: " + viewName);
            return;
    }
}
