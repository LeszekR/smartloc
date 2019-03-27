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

var plainMarkerWidth = 20;
var plainMarkerHeight = 34;

var bottomMarkerInfoBorder = 5;

var maksOdlegloscKm = 300; // Dalej niż na tyle kilometrów kierowca nie pojedzie do nowego zlecenia
var czasRozladunku = 120; // W minutach
var maksPredkoscSrednia = 80; // km/h - może być blizej niż maksOdlegloscKm od datago miejsca, ale ma nie jechać jak wariat

//------------------------------------------------------------------------------
var plainGroupMarkerWidth = 1.2 * plainMarkerWidth;
var plainGroupMarkerHeight = 1.2 * plainMarkerHeight;
var groupingDistancePx = 25;

//------------------------------------------------------------------------------
// Zamiast danych markera (markerIcon(...)) może być ścieżka do obrazka, 
// np {plain: {link: "../graphics/trucks/truck.png"}, selected: {link: "../graphics/trucks/truck_selected.png"}, height: 20, width: 20}
var markerIconsData = {

    // trucks map
    truck_default: {
        plain: mrk("FF0000"),
        selected: mrk("FFFF00")
    },
    truck_newMessage: {
        plain: mrk("FF0000", "", "FF0000"),
        selected: mrk("FFFF00", "", "FF0000")
    },
    newOrder: {
        plain: mrk("0000FF"),
        selected: mrk("0000CC")

    },

    // route map
    message: {
        plain: mrk("0000FF"),
        selected: mrk("FF00FF")
    },
    loading_before: {
        plain: mrk("00FF00", String.fromCharCode(8593)),
        selected: mrk("00FFFF", String.fromCharCode(8593))
    },
    loading_visited: {
        plain: mrk("C0C0C0", String.fromCharCode(8593)),
        selected: mrk("00FFFF", String.fromCharCode(8593))
    },
    unloading_before: {
        plain: mrk("FF0000", String.fromCharCode(8595)),
        selected: mrk("FFFF00", String.fromCharCode(8595))
    },
    unloading_visited: {
        plain: mrk("696969", String.fromCharCode(8595)),
        selected: mrk("FFFF00", String.fromCharCode(8595))

    }
}

//------------------------------------------------------------------------------
// Sprawdzane od góry do dołu - jeśli grupa contains markers wszystkich podgrup, to wybierany jest odpowiedni rodzaj markera
// Struktura danych markera taka jak powyżej - data są osobne dla typu "plain" i "selected". Ustawienia ikony też takie jak powyżej
var groupIconsData = {
    trucks: [
        {
            markerTypes: ['truck'], // at least one type must be defined for marker group to identify its icon in parent marker layer
            markerIcon: {
                //plain: enlargeMarker(plainGroupMarkerWidth, plainGroupMarkerHeight, markerIconsData.trucks.truck.plain.plain),
                plain: extendMarkerData("#cccc00", null, null,
                        plainGroupMarkerWidth, plainGroupMarkerHeight, markerIconsData.truck_default),

                selected: enlargeMarker(
                        plainGroupMarkerWidth, plainGroupMarkerHeight, markerIconsData.truck_selected),
            }
        },
    ],
    // IMPOORTANT: markerTypes elements must be declared in alphabetical order 
    // for MarkerGroup to properly find its icon
    route: [
        {
            markerTypes: ["loading", "message", "unloading"],
            markerIcon: markerIconsData.loading_before
        },
        {
            markerTypes: ["loading", "unloading"],
            markerIcon: markerIconsData.loading_visited
        },
        {
            markerTypes: ["loading", "message"],
            markerIcon: markerIconsData.loading_before
        },
        {
            markerTypes: ["message", "unloading"],
            markerIcon: markerIconsData.unloading_visited
        },
        {
            markerTypes: ["message"],
            markerIcon: markerIconsData.message
        },
        {
            markerTypes: ["loading"],
            markerIcon: markerIconsData.loading_before
        },
        {
            markerTypes: ["unloading"],
            markerIcon: markerIconsData.unloading_before
        },
    ],
};

