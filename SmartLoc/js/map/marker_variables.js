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
// Zamiast danych markera (marker(...)) może być ścieżka do obrazka, np {plain: {link: "../graphics/trucks/truck.png"}, selected: {link: "../graphics/trucks/truck_selected.png"}, height: 20, width: 20}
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
        plain: mrk("FF0000", "!"),
        selected: mrk("FFFF00", "!")
    },
    loading_visited: {
        plain: mrk("FF0000"),
        selected: mrk("FFFF00")
    },
    unloading_before: {
        plain: mrk("00FF00", "!"),
        selected: mrk("00FFFF", "!")
    },
    unloading_visited: {
        plain: mrk("00FF00"),
        selected: mrk("00FFFF")

    }
}

//------------------------------------------------------------------------------
// Sprawdzane od góry do dołu - jeśli grupa contains markers wszystkich podgrup, to wybierany jest odpowiedni rodzaj markera
// Struktura danych markera taka jak powyżej - data są osobne dla typu "plain" i "selected". Ustawienia ikony też takie jak powyżej
var groupsIconsData = {
    trucks: [
        {
            subgroups: [], // plain
            marker: {
                //plain: enlargeMarker(plainGroupMarkerWidth, plainGroupMarkerHeight, markerIconsData.trucks.truck.plain.plain),
                plain: extendMarkerData("#cccc00", null, null, plainGroupMarkerWidth, plainGroupMarkerHeight, markerIconsData.trucks.truck.plain),
                selected: enlargeMarker(plainGroupMarkerWidth, plainGroupMarkerHeight, markerIconsData.trucks.truck.selected),
            }
        },
    ],
    route: [
        {
            subgroups: ["message", "loading_before", "unloading_before"],
            marker: markerIconsData.route.loading_before
        },
        {
            subgroups: ["message", "loading_before"],
            marker: markerIconsData.route.loading_before
        },
        {
            subgroups: ["message", "unloading_before"],
            marker: markerIconsData.route.unloading_before
        },
        {
            subgroups: ["message"],
            marker: markerIconsData.route.message
        },
        {
            subgroups: ["loading_before"],
            marker: markerIconsData.route.loading_before
        },
        {
            subgroups: ["unloading_before"],
            marker: markerIconsData.route.unloading_before
        },
    ],
};

