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
function activateView(viewName) {
    if (timer !== null)
        clearInterval(timer);

    activeView = viewName;

    switch (viewName) {
        case "currentOrders":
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
            if (currentOrderId !== oldOrderId) {
                oldOrderId = currentOrderId;
                refreshRouteView();
            }
            refreshMap(routeMap);
            timer = setInterval(refreshRouteView, refreshInterval * 4);
            break;

        case "picture":
            break;

        case "newMessage":
            break;

        case "dialogWindow":
            break;

        default:
            debugLog("Invalid view name: " + viewName);
            return;
    }
}
