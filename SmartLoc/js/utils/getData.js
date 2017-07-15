var timer = null;
var activeView = "mainList";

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
            ukryjDialog();
        }
    }, 1);
}

//------------------------------------------------------------------------------
function stopTimer() {
    if (timer != null)
        clearInterval(timer);
}

//------------------------------------------------------------------------------
function activateView(viewName) {
    stopTimer();

    switch (viewName) {
        case "mainList":
//            timer = setInterval(refreshMainList, refreshInterval);
            timer = setInterval(makeMainList, refreshInterval);
            refreshMap(truckMap);
            break;

        case "route":
            timer = setInterval(refreshRouteView, refreshInterval, currentOrderId, true);
            refreshMap(routeMap);
            break;

        case "ordersClosed":
            stopTimer();
            break;
            
        case "orders":
        
        case "picture":
        case "newMessage":
            break;

        default:
            debugLog("Invalid view name: " + viewName);
            return;
    }
    activeView = viewName;
}
