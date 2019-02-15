//------------------------------------------------------------------------------
// html node visible in the right part of the screen
var listBody;
var listBodyAll = {
    currentOrders: null,
    closedOrders: null,
    unassignedOrders: null
};

//------------------------------------------------------------------------------
// data of orders visible in the right part of the screen
var truckDataArr = [];
var truckDataAllScreens = {
    currentOrders: [],
    closedOrders: [],
    unassignedOrders: []
};
var ordUnassignData = [];

//------------------------------------------------------------------------------
// sorting params
var sortColumnAll = {
    currentOrders: "nr_zlec_naszego",
    closedOrders: "nr_zlec_naszego",
    unassignedOrders: "zlec_nr_klienta"
};
var sortAscDescAll = {
    currentOrders: 1,
    closedOrders: 1,
    unassignedOrders: 1
}
var sortFuncAll = {
    currentOrders: sortTekst,
    closedOrders: sortTekst,
    unassignedOrders: sortTekst
};

//------------------------------------------------------------------------------
// filters data
// te kolumny są różne dla różnych użytkowników - spedytor, klient, przewoźnik
var filt = [];
var filtAll = {
    currentOrders: [],
    closedOrders: [],
    unassignedOrders: []
}

var filtColumn;
var filtColumnAll = {
    currentOrders: 0,
    closedOrders: 0,
    unassignedOrders: 0
}


