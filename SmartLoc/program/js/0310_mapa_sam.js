
var mapaSamochodow;
var menedzerZnacznikowAut;

var oknoDaneSamochodu;

function pokazMapeSamochodow() {	
	if (mapaSamochodow == undefined){
		mapaSamochodow = utworzMape($("#samoch_mapa"));
		menedzerZnacznikowAut = new MenedzerZnacznikow(mapaSamochodow);
		
		menedzerZnacznikowAut.utworzGrupe(1, "../graphics/samochody/grupy/grupa_");
		
		menedzerZnacznikowAut.naZaznaczenie(ustawZaznaczenieSamochod);
		menedzerZnacznikowAut.naOdznaczenie(usunZaznaczenieSamochod);
		
		menedzerZnacznikowAut.sluchajZdarzenia("rightclick", akcjeSamochodu, "marker");
		menedzerZnacznikowAut.sluchajZdarzenia("mouseover", pokazDymekSamochodu, "marker");
		menedzerZnacznikowAut.sluchajZdarzenia("mouseout", ukryjDymekSamochodu, "marker");
		
		for (i in dane_sam){
			var samochod = dane_sam[i];
			
			var pozycja = samochodLatLng(samochod);
			if (pozycja == null){
				continue;
			}
			
			var id = samochod.nr_zlec_naszego;
			
			var opcjeZnacznika = opcjeZnacznikow.samochody.samochod;
			
			if (samochod.nowa_wiadom == "1"){
				opcjeZnacznika = opcjeZnacznika.nowaWiadomosc;
			}
			else {
				opcjeZnacznika = opcjeZnacznika.domyslny;
			}
			
			var ikonaGlowna = opcjeZnacznika.domyslny;
			var ikonaZaznaczenie = opcjeZnacznika.zaznaczony;
			
			var znacznik = new Znacznik(id, pozycja, mapaSamochodow, ikonaGlowna, ikonaZaznaczenie, dane_sam[i].wiersz);
			
			dane_sam[i].wiersz.znacznik = znacznik;
			
			znacznik.ustawDane({
				samochod: samochod,
			});
			
			menedzerZnacznikowAut.dodaj(znacznik);
			menedzerZnacznikowAut.dodajDoGrupy(znacznik, 1);
		}
		
		menedzerZnacznikowAut.wycentrujWszystko();
	}

    menedzerZnacznikowAut.odznaczWszystko();
	
	for (i in dane_sam){
		var znacznik = dane_sam[i]["wiersz"]["znacznik"];
//                zmienWidocznoscZnacznikaSamochodu(znacznik, !znacznik["wiersz"].classList.contains("ukryj"));
                		
//		var samochod = dane_sam[i];
//		var znacznik = menedzerZnacznikowAut.pobierzZnacznik(samochod.nr_zlec_naszego);
//		znacznik.ustawElement($("#samoch_lista_body tr td:contains(" + samochod.nr_zlec_naszego + ")").parent());
//                
//              var widocznyTeraz = znacznik.czyWidoczny();
//
//		var widoczny = !znacznik.pobierzElement().hasClass("ukryj"); // pokazWiersz(dane_sam, i);
//		
//		if (widocznyTeraz != widoczny){
//			znacznik.ustawWidocznosc(widoczny);
//			if (widoczny){
//				menedzerZnacznikowAut.dodajDoGrupy(znacznik, 1);
//			}
//			else {
//				menedzerZnacznikowAut.usunZGrupy(znacznik);
//			}
//		}
	}
	
//	$("#samoch_mapa").css('display', 'block');
//	$("#trasa_mapa").css('display', 'none');
        
        pokazElement("samoch_mapa");
        ukryjElement("trasa_mapa");
	
	menedzerZnacznikowAut.wycentrujWszystko(true);
}

//------------------------------------------------------------------------------
function zmienWidocznoscZnacznikaSamochodu(znacznik, widoczny){
	if (znacznik.czyWidoczny() != widoczny){
		znacznik.ustawWidocznosc(widoczny);
		if (widoczny){
			menedzerZnacznikowAut.dodajDoGrupy(znacznik, 1);
		}
		else {
			menedzerZnacznikowAut.usunZGrupy(znacznik);
		}
	}
}

//------------------------------------------------------------------------------
function odswiezMapeSamPoFiltrowaniu(){
	menedzerZnacznikowAut.odznaczWszystko();
	menedzerZnacznikowAut.wycentrujWszystko(true);
}

//------------------------------------------------------------------------------
function ustawZaznaczenieSamochod(znacznik){
	$(znacznik.pobierzElement()).addClass("wybrany");
	przewinDoElementu(znacznik.pobierzElement(), $("#lista"));
	menedzerZnacznikowAut.wycentrujJeden(znacznik);
	
	menedzerZnacznikowAut.usunZGrupy(znacznik);
}

//------------------------------------------------------------------------------
function usunZaznaczenieSamochod(znacznik){
	$(znacznik.pobierzElement()).removeClass("wybrany");
	
	menedzerZnacznikowAut.dodajDoGrupy(znacznik, 1);
}

//------------------------------------------------------------------------------
function akcjeSamochodu(znacznik){
	tworzAkcjeSamochodu($(znacznik.pobierzElement()).get(0));
    pokazElement("szyba_akcje_samochodu");
}

//------------------------------------------------------------------------------
function pokazDymekSamochodu(znacznik){
	var okno = tworzOknoDaneSamochodow([znacznik.pobierzDane().samochod]);

	oknoDaneSamochodu = new google.maps.InfoWindow({
		content: okno,
	});

	pokazDaneZOpoznieniem(mapaSamochodow, znacznik.pobierzZnacznik(), oknoDaneSamochodu, czas_opozn_dymkow_mapy_sam);
}

//------------------------------------------------------------------------------
function ukryjDymekSamochodu(znacznik){
	anulujPokazanieDanych();
	
	if (oknoDaneSamochodu != null){
		oknoDaneSamochodu.close();
		oknoDaneSamochodu = null;
	}
}

//------------------------------------------------------------------------------
function samochodLatLng(samochod){
	var lat = samochod.ost_poz_y;
	var lng = samochod.ost_poz_x;
	
	if (lat === undefined || lng === undefined){
		return null;
	}
	
	lat = parseFloat(lat.replace(",", "."));
	lng = parseFloat(lng.replace(",", "."));
	
	return {"lat": lat, "lng": lng};
}
