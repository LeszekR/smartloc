
var iloscTrwajacychObliczenCzasuDojazdu;
var ostatnieDaneNowychZlecen = null;

//------------------------------------------------------------------------------
function wZasieguZlecenia(){
	wczytaj(function(){
		var lat = dane_adr[0]['y'];
		var lng = dane_adr[0]['x'];
		var t_koniec = dane_adr[0]['t_koniec'];
		sprawdzSamochodyWZasieguZlecenia(lat, lng, t_koniec);
	});
}

//------------------------------------------------------------------------------
// Funkcja asynchroniczna! Po zakończeniu woła pokazSamochodyWZasieguZlecenia
function sprawdzSamochodyWZasieguZlecenia(lat, lng, czas) {
	ukryjAutaWZasiegu();

    // wszystkie czasy w minutach
    var czas = Date.parse(czas) / 60000;
    
    var dane = {
        pozycja: {
            lat: parseFloat(lat),
            lng: parseFloat(lng)
        },
        czas: czas,
        samochody: [],
    };

    iloscTrwajacychObliczenCzasuDojazdu = 0;
    iloscSprawdzanychAut = 0;

    for (var i in dane_sam) {
        var samochod = dane_sam[i];

        var pozycjaSamochodu = samochodLatLng(samochod);
        if (pozycjaSamochodu == null) {
            continue;
        }

        var odleglosc = odlegloscM(dane.pozycja, pozycjaSamochodu) / 1000;
        if (odleglosc > maksOdlegloscKm) {
            continue;
        }
		
		if (samochod.rozlad_termin != undefined && samochod.rozlad_termin != ""){
			var samTerminRozl = Date.parse(samochod.rozlad_termin) / 60000;
			
			var minCzasDojazdu = (odleglosc / maksPredkoscSrednia) * 60;
			minCzasDojazdu = czasJazdyKierowcy(minCzasDojazdu, odleglosc);
			
			if (samTerminRozl + czasRozladunku + minCzasDojazdu >= czas){
				continue;
			}
		}

        var daneTrasy = {
            origin: pozycjaSamochodu,
            waypoints: [],
            destination: dane.pozycja,
            travelMode: 'DRIVING',
            unitSystem: google.maps.UnitSystem.METRIC
        };

        iloscTrwajacychObliczenCzasuDojazdu++;
        iloscSprawdzanychAut++;

        (function (dane, samochod) {
            var directionsService = new google.maps.DirectionsService();
            directionsService.route(daneTrasy, function (result, status) {
                if (status == "OK") {
                    if (result.routes[0] !== undefined) {
                        var czas = result.routes[0].legs[0].duration.value / 60;
                        var odleglosc = result.routes[0].legs[0].distance.value / 1000;
                        
						var samTerminRozl = Date.parse(samochod.rozlad_termin) / 60000;

                        czas = czasJazdyKierowcy(czas, odleglosc);

                        var czasPrzybycia = samTerminRozl + czasRozladunku + czas;

                        if (czasPrzybycia <= dane.czas) {
                            dane.samochody[dane.samochody.length] = {
                                dane: samochod,
                                koniecZlecenia: samTerminRozl + czasRozladunku,
                                czasPrzybycia: czasPrzybycia,
                                odleglosc: odleglosc,
                                czas: czas,
                            };
                        }
                    }
                }
                else {
                    console.log("Błąd pobierania danych z google maps!");
                    console.log("result:");
                    console.log(result);
                    console.log("status:" + status);
                }

                iloscTrwajacychObliczenCzasuDojazdu--;
                if (iloscTrwajacychObliczenCzasuDojazdu == 0) {
                    ostatnieDaneNowychZlecen = dane;
                    pokazSamochodyWZasieguZlecenia(dane);
                }
            });
        })(dane, samochod);
    }

    if (iloscSprawdzanychAut == 0) {
		ostatnieDaneNowychZlecen = dane;
        pokazSamochodyWZasieguZlecenia(dane);
    }
}

//------------------------------------------------------------------------------
function pokazSamochodyWZasieguZlecenia(dane) {
    zaznaczAutaWZasiegu(dane);
    // Jakieś okienko?

    for (var i in dane.samochody) {
        var s = dane.samochody[i];
        console.log("============" + i + "============");
        console.log(s.dane);
        console.log("koniecZlecenia: " + s.koniecZlecenia);
        console.log("czasPrzybycia: " + s.czasPrzybycia);
    }
}

//------------------------------------------------------------------------------
function zaznaczAutaWZasiegu(dane) {
    var znaczniki = [];
    var idWZasiegu = [];
    for (var i in dane.samochody) {
        var znacznik = dane.samochody[i].dane.znacznik;
        if (znacznik === undefined) {
            continue;
        }
        znaczniki[znaczniki.length] = znacznik;
        idWZasiegu[idWZasiegu.length] = dane.samochody[i].dane.sam_nr_rej;
    }

    for (i in dane_sam) {
        var samochod = dane_sam[i];

        if (idWZasiegu.indexOf(samochod.sam_nr_rej) === -1) {
            $(samochod.wiersz).addClass("ukryj");
        }
    }

    var ikonaGlowna = opcjeZnacznikow.samochody.noweZlecenie.domyslny;
    var ikonaZaznaczenie = opcjeZnacznikow.samochody.noweZlecenie.zaznaczony;

    menedzerZnacznikowAut.zaznaczWybrane(znaczniki);
    menedzerZnacznikowAut.pokazZaznaczone();
    
    dane.znacznik = new Znacznik("noweZlecenie", dane.pozycja, mapaSamochodow, ikonaGlowna, ikonaZaznaczenie, null);
	menedzerZnacznikowAut.dodaj(dane.znacznik);
}

//------------------------------------------------------------------------------
function ukryjAutaWZasiegu() {
	if (ostatnieDaneNowychZlecen != null){
		for (var i in dane_sam) {
			var samochod = dane_sam[i];

			$(samochod.wiersz).removeClass("ukryj");
		}

		menedzerZnacznikowAut.zaznaczWybrane([]);
		menedzerZnacznikowAut.pokazWszystkie();

		menedzerZnacznikowAut.usun(ostatnieDaneNowychZlecen.znacznik);
		ostatnieDaneNowychZlecen = null;
	}
}

