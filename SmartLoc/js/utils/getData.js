var timer = null;
var activeView = "mainList";

//==============================================================================
function wczytaj(funkcja) {

    dialog("Wczytuję...", true, false);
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
function setActiveView(viewName) {
    stopTimer();

    switch (viewName) {
        case "mainList":
            timer = setInterval(refreshMainList, refreshInterval);
            refreshMap(truckMap);
            break;

        case "route":
            timer = setInterval(refreshRouteView, refreshInterval, currentOrderId, true);
//            refreshRouteView(currentOrderId);
            refreshMap(routeMap);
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
