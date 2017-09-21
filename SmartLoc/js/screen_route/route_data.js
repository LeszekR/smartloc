
function tworzOknoDaneTrasy(punkty) {
    var wynik = "<div>";
    var punkt;

    for (i in punkty) {
        punkt = punkty[i];
        
        // possible types of the points: message | loadingPoint | unloadingPoint
        
        // this is a message point (marker)
        if (punkt.typ === "message") 
            wynik += "<div>" + punkt.tresc + "</div>";

        // this is a loading/unloading address point (marker)
        else
            wynik += "<div>" + punkt.kod + "</div>";
    }

    wynik += "</div>";
    return wynik;
}
