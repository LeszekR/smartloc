var timer = null;
var activeView = "mainList";

//==============================================================================
function wczytaj(funkcja){
	pokazElement("szyba_wczytywanie");
	setTimeout(function(){
		try {
			funkcja();
//			ukryjElement("szyba_wczytywanie");
		}
		catch(ex){
//			ukryjElement("szyba_wczytywanie");    
			throw ex;
		} 
                finally {
			ukryjElement("szyba_wczytywanie");    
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
            refreshMap(mapaSamochodow);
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
            console.log("Invalid view name: " + viewName);
            return;
    }
    activeView = viewName;
}
