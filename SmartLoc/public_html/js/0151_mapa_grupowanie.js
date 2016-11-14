/*
var grupy = [
	{
		"ikona": "../graphics/grupa_1",
		"ikona_zaznaczenie": "../graphics/grupa_zaznaczenie_1",
		"minimum": 2,
		"szerokosc": 53,
		"wysokosc": 52,
	},
	{
		"ikona": "../graphics/grupa_2",
		"ikona_zaznaczenie": "../graphics/grupa_zaznaczenie_2",
		"minimum": 10,
		"szerokosc": 56,
		"wysokosc": 55,
	},
	{
		"ikona": "../graphics/grupa_3",
		"ikona_zaznaczenie": "../graphics/grupa_zaznaczenie_3",
		"minimum": 20,
		"szerokosc": 66,
		"wysokosc": 65,
	},
];

function GrupowanieMarkerow(mapa, markery) {
	this.extend(GrupowanieMarkerow, google.maps.OverlayView);
	
	this.markery = markery;
	this.grupy = [];
	
	this.setMap(mapa);
}

GrupowanieMarkerow.prototype.usun = function(){
	this.clearMarkers();
}

GrupowanieMarkerow.prototype.extend = function(obj1, obj2) {
  return (function(object) {
    for (var property in object.prototype) {
      this.prototype[property] = object.prototype[property];
    }
    return this;
  }).apply(obj1, [obj2]);
};*/