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
            switchView(true);
            refreshMap(truckMap);
            timer = setInterval(makeTruckList, refreshInterval);
            break;

        case "closedOrders":
            switchView(true);
            makeTruckList();
            refreshMap(truckMap);
            break;

        case "unassignedOrders":
            switchView(false);
            break;

        case "route":
            refreshRouteView();
            refreshMap(routeMap);
//            timer = setInterval(refreshRouteView, refreshInterval * 4);
            break;
    }
}

//------------------------------------------------------------------------------
function switchView(replaceTrucks) {

    // wymiana węzła DOM listy samochodów na wezeł z żądanym widokiem 
    // węzeł niewidoczny będzie tymczasem czekał w pamięci
    if (replaceTrucks) {
        var lista = document.getElementById("samoch_lista");
        lista.removeChild(lista.children[0]);
        lista.appendChild(listBodyAll[actiView]);
    }

    // przypisanie węzła, który będzie sortowany i filtrowany
    listBody = listBodyAll[actiView];

    // przestawienie aktualnej tablicy ze zleceniami dla filtrów, sortowania, odświeżania
    truckDataArr = truckDataAllScreens[actiView];

    // przywórcenie ostatnich ustawień filtrów dla aktualnego ekranu zleceń i samomchodów
    filt = filtAll[actiView];
    filtColumn = filtColumnAll[actiView];
}

