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
// Zamiast danych markera (marker(...)) może być ścieżka do obrazka, np {_default: {link: "../graphics/trucks/truck.png"}, isSelected: {link: "../graphics/trucks/truck_isSelected.png"}, height: 20, width: 20}
var markerIconsData = {
	trucks: {
		truck: {
			_default: {
				_default: mrk("#FF0000"),
				isSelected: mrk("#FFFF00"),
			},
			newMessage: {
				_default: starMarker("#FF0000", "#FF0000"),
				isSelected: starMarker("#FFFF00", "#FF0000"),
			}
		},
		newOrder: {
			_default: mrk("#0000FF"),
			isSelected: mrk("#0000CC"),
		}
	},
	route: {
		message: {
			_default: mrk("#0000FF"),
			isSelected: mrk("#FF00FF"),
		},
		loadingPoint: {
			_default: {
				_default: mrk("#FF0000", "!"),
				isSelected: mrk("#FFFF00", "!"),
			},
			visited: {
				_default: mrk("#FF0000"),
				isSelected: mrk("#FFFF00"),
			}
		},
		unloadingPoint: {
			_default: {
				_default: mrk("#00FF00", "!"),
				isSelected: mrk("#00FFFF", "!"),
			},
			visited: {
				_default: mrk("#00FF00"),
				isSelected: mrk("#00FFFF"),
			}
		}
	}
}

//------------------------------------------------------------------------------
// Sprawdzane od góry do dołu - jeśli grupa contains markers wszystkich podgrup, to wybierany jest odpowiedni rodzaj markera
// Struktura danych markera taka jak powyżej - data są osobne dla typu "_default" i "isSelected". Ustawienia ikony też takie jak powyżej
var groupsIconsData = {
	trucks: [
		{
			subgroups: [], // default
			marker: {
				//_default: enlargeMarker(defaultGroupMarkerWidth, defaultGroupMarkerHeight, markerIconsData.trucks.truck._default._default),
				_default: extendMarkerData("#cccc00", null, null, defaultGroupMarkerWidth, defaultGroupMarkerHeight, markerIconsData.trucks.truck._default._default),
				isSelected: enlargeMarker(defaultGroupMarkerWidth, defaultGroupMarkerHeight, markerIconsData.trucks.truck._default.isSelected),
			}
		},
	],	
	route: [
		{
			subgroups: ["message", "loadingPoint", "unloadingPoint"],
			marker: markerIconsData.route.loadingPoint.visited
		},
		{
			subgroups: ["message", "loadingPoint"],
			marker: markerIconsData.route.loadingPoint.visited
		},
		{
			subgroups: ["message", "unloadingPoint"],
			marker: markerIconsData.route.unloadingPoint.visited
		},
		{
			subgroups: ["message"],
			marker: markerIconsData.route.message
		},
		{
			subgroups: ["loadingPoint"],
			marker: markerIconsData.route.loadingPoint.visited
		},
		{
			subgroups: ["unloadingPoint"],
			marker: markerIconsData.route.unloadingPoint.visited
		},
	],
};

