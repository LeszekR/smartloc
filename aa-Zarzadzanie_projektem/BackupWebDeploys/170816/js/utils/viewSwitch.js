var timer = null;
var actiView = "currentOrders";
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
function activateView(viewName) {
    
    stopTimer();
    
    actiView = viewName;

    switch (viewName) {
        case "currentOrders":
            switchView();
            refreshMap(truckMap);
            timer = setInterval(makeTruckList, refreshInterval);
            break;

        case "closedOrders":
            switchView();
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
 
        case "unassignedOrders":
            switchView();
            break;
    }
}

//------------------------------------------------------------------------------
function switchView() {
    
    // wymiana węzła DOM listy samochodów na wezeł z żądanym widokiem 
    // węzeł niewidoczny będzie tymczasem czekał w pamięci
    var lista = document.getElementById("samoch_lista");
    lista.removeChild(listBody)
    listBody = listBodyAll[actiView];
    lista.appendChild(listBody);

    truckData = truckDataAll[actiView];

    filt = filtAll[actiView];
    filtColumn = filtColumnAll[actiView];
}

