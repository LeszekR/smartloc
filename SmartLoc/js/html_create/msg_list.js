var currentOrderId;

//------------------------------------------------------------------------------
function pokazPrzebiegZlecenia(e) {
    currentOrderId = dajNrZlecenia(e);
    showRoute();
    initRouteView(currentOrderId);
}
    
//------------------------------------------------------------------------------
function initRouteView(orderId) {
    dajPozycjeAll(orderId, false);
    dajAdresy(orderId, false);
    dajWiadomosci(orderId, false);
    
    tworzListeWiadomosci(orderId);
    
    pokazMapeTrasy(orderId);
    pokazGeofencing(orderId, false);
}

    
//------------------------------------------------------------------------------
function refreshRouteView(orderId) {
	var old_dane_poz = dane_poz;
	var old_dane_adr = dane_adr
	var old_dane_wiad = dane_wiad;

    //tworzListeWiadomosci(orderId, refresh);
    dajPozycjeAll(orderId, true);
    dajAdresy(orderId, true);
    dajWiadomosci(orderId, true);
    
    var updateMap = false;
    
    var messagesDataDelta = mergeArrays(old_dane_wiad, dane_wiad, 'id_wiad', newMessage, null, messageUpdated, true, {});
    if (!updateMap && deltaNotEmpty(messagesDataDelta)){
		updateMap = true;
	}
	
    if (!updateMap){    
		var locationsDataDelta = mergeArrays(old_dane_poz, dane_poz, 'id_poz', null, null, null, false, {});
		if (deltaNotEmpty(locationsDataDelta)){
			updateMap = true;
		}
	}
	
    if (!updateMap){    
		var addressesDataDelta = mergeArrays(old_dane_adr, dane_adr, 'id_adr', null, null, null, false, {});
		if (deltaNotEmpty(addressesDataDelta)){
			updateMap = true;
		}
	}
    
    if (updateMap){
		pokazMapeTrasy(orderId);
		pokazGeofencing(orderId, true);
	}
}

//------------------------------------------------------------------------------
function dajPozycje(nr_pozycji) {
    var pozycja;
    for (var i in dane_poz) {
        pozycja = dane_poz[i];
        if (pozycja.id == nr_pozycji)
            return pozycja;
    }
    return null;
}

//------------------------------------------------------------------------------
function tworzListeWiadomosci(nr_zlecenia) {    
    // zapamiętanie nr zlecenia dla geofencingu
    nrZlecTrasy = nr_zlecenia;

    // usunięcie poprzednich wiadoości
    document.getElementById("wiadom_lista").innerHTML = "";

    // pobranie zlecenia wybranego z listy przez użytkownika
    var zlec;
    for (var i = 0; i < dane_sam.length; i++) {
        zlec = dane_sam[i];
        if (zlec["nr_zlec_naszego"] == nr_zlecenia) {
            break;
        }
    }

    // pobranie miejsc i terminów załadunku i rozładunku
    var zalad = "";
    var rozlad = "";

    dane_adr.forEach(function (miejsce) {
        if (miejsce["zal_rozl"] == "zal")
            zalad = zalad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
        else
            rozlad = rozlad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
    });
    zalad.slice(1, zalad.length - 4);
    rozlad.slice(1, rozlad.length - 4);


    var zalad_termin = dajTekstDaty(zlec["zalad_termin"]);
    var rozlad_termin = dajTekstDaty(zlec["rozlad_termin"]);


    // wstawienie danych zlecenia do nagłówków wiadomości
    htmlWiadomosci(zlec, nr_zlecenia, zalad_termin, rozlad_termin, zalad, rozlad);


    // utworzenie elementów DOM dla wszystkich wiadomości
    var w;

    for (var i = 0; i < dane_wiad.length; i++) {
        w = dane_wiad[i];
		newMessage(w, i);
    }

    // wstawienie opisów
    wstawOpisyElementu(wiadom_lista);
    
    // actions
    addActions("listaWiadomosci");
}

//------------------------------------------------------------------------------
function newMessage(w, i) {
    var kierunek;
    var autor;
    var zdjecie;
    var n_poz, o_poz, c_poz;
    var n_czas, o_czas, c_czas;
    var o_tlo, c_tlo;
    var czerwona = " alarm";
    
	// wiadomość do/od kierowcy, autor wiadomości
	kierunek = w.od_kier == 0 ? "wiadom_wych" : "wiadom_przych";
	autor = w.nadaw;
	zdjecie = w.plik;

	// pobranie czasów nadania, odbioru, przeczytania wiadomości
	n_czas = dajTekstDatyPozycji(w.n_poz);
	o_czas = dajTekstDatyPozycji(w.o_poz);
	c_czas = dajTekstDatyPozycji(w.c_poz);

	o_tlo = (o_czas === "" ? czerwona : "");
	c_tlo = (c_czas === "" ? czerwona : "");

	// utworzenie pojedynczej wiadomości

	// czasy i autor wiadomości - wchodzą przez float:right dlatego odwrotna kolejność
	var divPrzeczytana = newNode("div", ["class", "wiadom_czasy" + c_tlo + " czas_c"]);
	var hPrzeczytanaTx = newNode("h5", ["data-tx", "przeczytana"]);
	var hPrzeczytanaCzas = newNode("h4", ["class", "wiad_czas_tx"]);
	hPrzeczytanaCzas.innerHTML = c_czas;
	dodajWezly(divPrzeczytana, hPrzeczytanaTx, hPrzeczytanaCzas);

	var divOdebrana = newNode("div", ["class", "wiadom_czasy" + o_tlo + " czas_o"]);
	var hOdebranaTx = newNode("h5", ["data-tx", "odebrana"]);
	var hOdebranaCzas = newNode("h4", ["class", "wiad_czas_tx"]);
	hOdebranaCzas.innerHTML = o_czas;
	dodajWezly(divOdebrana, hOdebranaTx, hOdebranaCzas);

	var divNadana = newNode("div", ["class", "wiadom_czasy czas_n"]);
	var hNadanaTx = newNode("h5", ["data-tx", "nadana"]);
	var hNadanaCzas = newNode("h4", ["class", "wiad_czas_tx"]);
	hNadanaCzas.innerHTML = n_czas;
	dodajWezly(divNadana, hNadanaTx, hNadanaCzas);

	var divAutor = newNode("div", ["class", "wiadom_autor"]);
	var hAutorTx = newNode("h5", ["data-tx", "autor"]);
	var hAutorAutor = newNode("h4", ["class", "wiad_autor_tx"]);
	hAutorAutor.innerHTML = autor;
	dodajWezly(divAutor, hAutorTx, hAutorAutor);

	var divWiadomInfo = newNode("div", ["class", "wiadom_info"]);
	dodajWezly(divWiadomInfo, divPrzeczytana,
			divOdebrana,
			divNadana,
			divAutor);


	// tekst i zdjęcie wiadomości
	var divWiadomTrescZdjecie = newNode("div", ["class", "wiadom_tresc_zdjecie"]);

	if (zdjecie != "") {
		var divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_waska"]);

		var canvZdjecieWiad = newNode("canvas", ["class", "wiadom_zdjecie"]);
		wstawZdjecie(canvZdjecieWiad, zdjecie, false);
		dodajWezly(divWiadomTrescZdjecie, divWiadomTresc, canvZdjecieWiad);

	} else {
		var divWiadomTresc = newNode("div", ["class", "wiadom_tresc wiadom_szeroka"]);
		dodajWezly(divWiadomTrescZdjecie, divWiadomTresc);
	}
	divWiadomTresc.innerHTML = w.tresc;


	// wstawienie treści ze zdjęciem  +  czasów z autorem
	var wiad = newNode("div", ["id", "wiad_" + w.id_wiad], ["class", kierunek]);
	dodajWezly(wiad, divWiadomTrescZdjecie, divWiadomInfo);


	// wstawienie gotowej wiadomości do ramki elementu listy wiadomości
	var wiadomosc = newNode("div", ["class", "wiadomosc"]);
	wiadomosc.appendChild(wiad);

	dane_wiad[i]["wiadomosc"] = wiad;
	wiad["wiersz_dane_wiad"] = i;
	document.getElementById("wiadom_lista").appendChild(wiadomosc);

    // wstawienie opisów
    wstawOpisyElementu(wiad);
    $("#wiadom_lista").on("scroll", onMessagesScroll);
}

//------------------------------------------------------------------------------
function messageUpdated(oldW, oldI, w, i, modifiedFields) {
	var wiad = $("#wiad_" + w.id_wiad);
	
    var n_poz, o_poz, c_poz;
    var n_czas, o_czas, c_czas;
    var o_tlo, c_tlo;
    var czerwona = " alarm";

	// pobranie czasów nadania, odbioru, przeczytania wiadomości
	n_czas = dajTekstDatyPozycji(w.n_poz);
	o_czas = dajTekstDatyPozycji(w.o_poz);
	c_czas = dajTekstDatyPozycji(w.c_poz);
	
	if (c_czas === ""){
		$(".czas_c", wiad).removeClass("wiadom_czasy").addClass("wiadom_czasy" + czerwona);
	}
	else {
		$(".czas_c", wiad).removeClass("wiadom_czasy" + czerwona).addClass("wiadom_czasy");
	}
	
	if (o_czas === ""){
		$(".czas_o", wiad).removeClass("wiadom_czasy").addClass("wiadom_czasy" + czerwona);
	}
	else {
		$(".czas_o", wiad).removeClass("wiadom_czasy" + czerwona).addClass("wiadom_czasy");
	}
	
	$(".czas_c h4", wiad).html(c_czas);
	$(".czas_o h4", wiad).html(o_czas);
	$(".czas_n h4", wiad).html(n_czas);
	
	// tekst, autor, zdjęcie wiadomości nie zmieniają się
}

//------------------------------------------------------------------------------
function dajTekstDatyPozycji(locationId) {
    if (locationId == ""){
        return "";
	}
	var location = dajPozycje(locationId);
    if (location == null){
        return "";
	}
	return dajTekstDaty(location.t);
}


//------------------------------------------------------------------------------
function onMessagesScroll(e){
	var list = $("#wiadom_lista");
	
    for (var i = 0; i < dane_wiad.length; i++) {
        var message = dane_wiad[i];
        
		if (message.od_kier == 0){
			continue;
		}
        
		if (message.c_poz != ""){
			continue;
		}
		
		var element = $("#wiad_" + message.id_wiad);
		if (czyWidocznyNaEkranie(element, list)){
			messageRead(message, i);
		}
    }
}

//------------------------------------------------------------------------------
function messageRead(message, i){
	console.log("Message " + message.id_wiad + " read!");
	
	// Zapisać nową datę
	// Tu jest problem, bo musisz zgłosić pozycję do serwera, żeby dostać jej id, żeby messageUpdated mógł ją pobrać z listy pozycji, żeby móć następnie pokazać datę w HMTLu
	// Oczywiście możesz też sam ustawić datę w HTMLu (zamiast wywoływać messageUpdated), i mieć nadzieje, że kolejny cykl odświeżania Ci tego nie zepsuje (jeśli odświeży, a serwer powie, że wiadomość nie była odczytana - chyba się nie zdarzy)
	// Inną opcją jest ręczne dodanie wpisu do dane_wiad oraz dane_poz - wtedy również zadziała messageUpdated, ale znowu pytanie, czy cykl odświeżania czegoś nei zepsuje
	
	messageUpdated(message, i); // Odświeża HTMLa
}

//------------------------------------------------------------------------------
// pobranie miejsc i terminów załadunku i rozładunku
//function dajZaladRozlad(nr_zlecenia) {
//    
//    dajAdresy(nr_zlecenia, false);
//
//    var zalad = "";
//    var rozlad = "";
//
//    dane_adr.forEach(function (miejsce) {
//        if (miejsce["zal_rozl"] == "zal")
//            zalad = zalad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
//        else
//            rozlad = rozlad + miejsce["kod"] + " " + miejsce["miasto"] + "<br>";
//    });
//    zalad.slice(1, zalad.length - 4);
//    rozlad.slice(1, rozlad.length - 4);
//    
//    return {zalad:zalad, rozlad:rozlad};
//}
