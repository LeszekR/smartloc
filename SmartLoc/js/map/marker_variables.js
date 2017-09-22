// rysowanie mapy
//var routePrzejKolor = "#00FF00";
var routePrzejKolor = "rgb(0,128,0)";
var routePrzejGrubosc = 5;
var routePrzejPrzezrocz = 1.0;

var routeNiePrzejKolor = "#FF0000";
var routeNiePrzejGrubosc = 5;
var routeNiePrzejPrzezrocz = 1.0;

var klikSamTmpPodswietlKolor = "rgba(255, 0, 0, 0.5)";
var klikSamAnimacjaCzas = 750;

var czas_opozn_dymkow_mapy_sam = 300;
var czas_opozn_dymkow_mapy_wiad = 500;
var czas_opozn_dymkow_mapy_adres = 500;

var defaultMarkerWidth = 20;
var defaultMarkerHeight = 34;

var bottomMarkerInfoBorder = 5;

var maksOdlegloscKm = 300; // Dalej niż na tyle kilometrów kierowca nie pojedzie do nowego zlecenia
var czasRozladunku = 120; // W minutach
var maksPredkoscSrednia = 80; // km/h - może być blizej niż maksOdlegloscKm od datago miejsca, ale ma nie jechać jak wariat

//------------------------------------------------------------------------------
var defaultGroupMarkerWidth = 1.2 * defaultMarkerWidth;
var defaultGroupMarkerHeight = 1.2 * defaultMarkerHeight;
var groupingDistancePx = 25;

//------------------------------------------------------------------------------
// Zamiast danych markera (marker(...)) może być ścieżka do obrazka, np {_default: {link: "../graphics/trucks/truck.png"}, selected: {link: "../graphics/trucks/truck_selected.png"}, height: 20, width: 20}
var markerIconsData = {
    trucks: {
        truck: {
            _default: mrk("#FF0000"),
            selected: mrk("#FFFF00")
        },
        newMessage: {
            _default: mrk("#FF0000", "", "#FF0000"),
            selected: mrk("#FFFF00", "", "#FF0000")
        },
        newOrder: {
            _default: mrk("#0000FF"),
            selected: mrk("#0000CC")
        }
    },

    route: {
        message: {
            _default: mrk("#0000FF"),
            selected: mrk("#FF00FF")
        },

        loadingOpen: {
            _default: mrk("#FF0000", "!"),
            selected: mrk("#FFFF00", "!")
        },
        loadingDone: {
            _default: mrk("#FF0000"),
            selected: mrk("#FFFF00")
        },

        unloadingOpen: {
            _default: mrk("#00FF00", "!"),
            selected: mrk("#00FFFF", "!")
        },
        unloadingDone: {
            _default: mrk("#00FF00"),
            selected: mrk("#00FFFF")
        }
    }
}

//------------------------------------------------------------------------------
// Sprawdzane od góry do dołu - jeśli grupa contains markers wszystkich podgrup, to wybierany jest odpowiedni rodzaj markera
// Struktura danych markera taka jak powyżej - data są osobne dla typu "_default" i "selected". Ustawienia ikony też takie jak powyżej
var groupsIconsData = {
    trucks: [
        {
            subgroups: [], // default
            marker: {
                //_default: enlargeMarker(defaultGroupMarkerWidth, defaultGroupMarkerHeight, markerIconsData.trucks.truck._default._default),
                _default: extendMarkerData("#cccc00", null, null, defaultGroupMarkerWidth, defaultGroupMarkerHeight, markerIconsData.trucks.truck._default),
                selected: enlargeMarker(defaultGroupMarkerWidth, defaultGroupMarkerHeight, markerIconsData.trucks.truck.selected),
            }
        },
    ],
    route: [
        {
            subgroups: ["message", "loadingOpen", "loadingOpen", "unloadingDone", "unloadingDone"],
            marker: markerIconsData.route.loadingDone
        },
        {
            subgroups: ["message", "loadingOpen", "loadingDone"],
            marker: markerIconsData.route.loadingDone
        },
        {
            subgroups: ["message", "unloadingOpen", "unloadingDone"],
            marker: markerIconsData.route.unloadingDone
        },
        {
            subgroups: ["message"],
            marker: markerIconsData.route.message
        },
        {
            subgroups: ["loadingOpen", "loadingDone"],
            marker: markerIconsData.route.loadingDone
        },
        {
            subgroups: ["unloadingOpen", "unloadingDone"],
            marker: markerIconsData.route.unloadingDone
        },
    ],
};

