// html node visible in the right part of the screen
var listBody;
var listBodyAll = {
    currentOrders: null,
    closedOrders: null
}

// data of orders visible in the right part of the screen
var truckData = [];
var truckDataAll = {
    currentOrders: [],
    closedOrders: []
}

var ordUnassignData = [];

// parametry sortowania
var sortMem = {
    nag_wybierz: 1,
    nag_ost_odpyt: 1,
    nag_nr_zlec_naszego: 1,
    nag_klient: 1,
    nag_nr_zlec_klienta: 1,
    nag_przewoznik: 1,
    nag_kierowca: 1,
    nag_sam_nr_rej: 1,
    nag_status: 1,
    nag_czas_dojazdu: 1,
    nag_spedytorzy: 1,
    nag_nowa_wiadom: 0,
    nag_tel_aktywny: 1,

    sortColumn: "nr_zlec_naszego",
    kierunek: 1,
    teraz: 0
}

var sortFunc = sortTekst;
var sortFuncAll = {
    currentOrders: [],
    closedOrders: []
}

// filters data
// te kolumny są różne dla różnych użytkowników - spedytor, klient, przewoźnik
var filtListColumns = {
    czas_od_odpyt: 0,
    nr_zlec_naszego: 1,
    klient: 2,
    nr_zlec_klienta: 3,
    przewoznik: 4,
    kierowca: 5,
    sam_nr_rej: 6,
    czas_dojazdu: 7,
    status: 8,
    spedytorzy: 9,
    wiadom_nieodczyt: 11,
    apk_tel_aktywna: 12,
}

var filt = [];
var filtAll = {
    currentOrders: [],
    closedOrders: []
}

var filtColumn;
var filtColumnAll = {
    currentOrders: 0,
    closedOrders: 0
}


