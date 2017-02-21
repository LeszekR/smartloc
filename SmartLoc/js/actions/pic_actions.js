var wiadZrodlowa;
var xMyszStart, yMyszStart, xMyszNowy, yMyszNowy;
var czytajRuchMyszy = false;
var canvasRect;
var zoomZdjecia;

//==============================================================================
function wstawZdjecie(canvasElem, zdjeciePlik, duze) {
    var zdj = new Image();
    zdj.onload = function () {

        var ramka;

        if (duze) {
            zdjecieDuze = zdj;
            zoomZdjecia = 1;
            ramka = dajElemPoId("zdjecie_tekst");
            canvasElem.width = ramka.width;
            canvasElem.height = ramka.height;
        }

        wyswietlZdjecie(zdj, canvasElem, ramka);
    };

    var pole = '';
    if (!duze)
        pole = "&szer=" + canvasElem.width + "&wys=" + canvasElem.height;

//    zdj.src = document.location.hostname + '/php/0004_daj_zdjecie.php?zdjecie=' + zdjeciePlik + pole;
    zdj.src = '/php/0004_daj_zdjecie.php?zdjecie=' + zdjeciePlik + pole;
}

//------------------------------------------------------------------------------
function zdjecieNastepne() {
    zmienZdjecie(true);
}
function zdjeciePoprzednie() {
    zmienZdjecie(false);
}
function zmienZdjecie(szukajNaprzod) {
    var wiadZrod;

    margines = 0;

    if (szukajNaprzod) {
        wiadZrod = wiadZrodlowa.parentNode.nextSibling;
        while (wiadZrod != null && !czyJestZdjecie(wiadZrod))
            wiadZrod = wiadZrod.nextSibling;
    } else {
        wiadZrod = wiadZrodlowa.parentNode.previousSibling;
        while (wiadZrod != null && !czyJestZdjecie(wiadZrod))
            wiadZrod = wiadZrod.previousSibling;
    }

    if (wiadZrod != null)
        pokazZdjecie(wiadZrod.children[0]);
}
function czyJestZdjecie(wiadomosc) {
    if (wiadomosc == null)
        return false;
    else
        return wiadomosc.children[0].children[0].children[0].classList.contains("wiadom_waska");
}

//------------------------------------------------------------------------------
function powiekszZdjecie() {
    zoomZdjecia *= 1 + krokZoomZdjecia
    wyswietlZdjecie(zdjecieDuze,
            dajElemPoId("wiadomosc_zdjecie_duze"),
            dajElemPoId("zdjecie_tekst"),
            true);
}

function zmniejszZdjecie() {
    if (zoomZdjecia > 1) {
        zoomZdjecia *= 1 - krokZoomZdjecia
        wyswietlZdjecie(zdjecieDuze,
                dajElemPoId("wiadomosc_zdjecie_duze"),
                dajElemPoId("zdjecie_tekst"),
                true);
    }
}

//------------------------------------------------------------------------------
function skalujZdjecie(e) {
    var e = window.event || e;
    var skala = Math.max(-1, Math.min(1, (e.wheelDelta || -e.detail)));

    var scrollBeforeX = $("#zdjecie_tekst").scrollLeft();
    var scrollBeforeY = $("#zdjecie_tekst").scrollTop();


    if (skala > 0){
        powiekszZdjecie();
	}
    else if (skala < 0){
        zmniejszZdjecie();
	}

    var delta = krokZoomZdjecia * (skala > 0 ? 1 : -1);
    var dx = e.layerX * delta;
    var dy = e.layerY * delta;
    
    $("#zdjecie_tekst").scrollLeft(scrollBeforeX + dx);
    $("#zdjecie_tekst").scrollTop(scrollBeforeY + dy);

    e.preventDefault();

    return false;
}

//------------------------------------------------------------------------------
function przesunZdjecieXY(x, y) {
    $("#zdjecie_tekst").scrollLeft($("#zdjecie_tekst").scrollLeft() + x);
    $("#zdjecie_tekst").scrollTop($("#zdjecie_tekst").scrollTop() + y);
}

//------------------------------------------------------------------------------
function wyswietlZdjecie(zdjecie, canvasElem, ramka, skaluj) {
    if (ramka == undefined)
        ramka = canvasElem;

    var szer = ramka.clientWidth;
    var wys = ramka.clientHeight;

    var zSzer = zdjecie.width;
    var zWys = zdjecie.height;

    // początkowy rozmiar canvas równy ramce w której jest canvas
    var cSzer = szer;
    var cWys = wys;

    // ustawienie proporcji granic zdjęcia na canvas
    if (cSzer / cWys < zSzer / zWys){
        cWys = cSzer * zWys / zSzer;
	}
    else {
        cSzer = cWys * zSzer / zWys;
	}

	
    // rozmiar canvas
    if (skaluj) {
		canvasElem.width = szer * zoomZdjecia;
		canvasElem.height = wys * zoomZdjecia;
    }
    else {
		canvasElem.width = szer;
		canvasElem.height = wys;
	}

    // wyśrodkowanie zdjęcia
    var cX = (szer - cSzer) / 2;
    var cY = (wys - cWys) / 2;

    // wycentrowanie całego canvas w ramce
//    xZdjeciePrzesun = (cSzer - szer) / 2;
//    yZdjeciePrzesun = (cWys - wys) / 2;
//    przesunZdjecie();

    // wyświetlenie zdjęcia
    var ctx = canvasElem.getContext('2d');
    ctx.clearRect(0, 0, canvasElem.width, canvasElem.height);
    ctx.drawImage(zdjecie, cX * zoomZdjecia, cY * zoomZdjecia, cSzer * zoomZdjecia, cWys * zoomZdjecia);
}

//------------------------------------------------------------------------------
function przesunZdjecieStart(e) {
    xMyszStart = e.clientX;
    yMyszStart = e.clientY;

    if (canvasRect == undefined) {
        canvasRect = dajElemPoId("wiadomosc_zdjecie_duze").getBoundingClientRect();
    }

    czytajRuchMyszy = true;
}
function przesunZdjecie(e) {
    if (czytajRuchMyszy) {
        xMyszNowy = e.clientX;
        yMyszNowy = e.clientY;

        var dx = -(xMyszNowy - xMyszStart);
        var dy = -(yMyszNowy - yMyszStart);
        przesunZdjecieXY(dx, dy);

        xMyszStart = xMyszNowy;
        yMyszStart = yMyszNowy;
    }
}
function przesunZdjecieStop(e) {
    czytajRuchMyszy = false;
}

//------------------------------------------------------------------------------
function clearBigPic() {
    var canvas = dajElemPoId("wiadomosc_zdjecie_duze");
    canvas.getContext('2d').clearRect(0, 0, canvas.width, canvas.height);
}
