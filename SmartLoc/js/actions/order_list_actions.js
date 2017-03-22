var zlecenieWybrane;
var samochodWybr;

//------------------------------------------------------------------------------
function wybierzZlecZListy(e) {
   $("#zlec_lista_body").find('.wybrany').removeClass('wybrany');
    
    var wrsz = dajWiersz(e);
//    zlecenieWybrane = $(wrsz).data('dane_zlecenia')['nr_zlec_naszego'];
    zlecenieWybrane = $(wrsz).data('dane_zlecenia');
    $(wrsz).addClass('wybrany');
    
    dajAdresy(zlecenieWybrane['nr_zlec_naszego'], false);
    
    // ==> UZUPEŁNIĆ: wyświetlić na mapie samochodów trasę tego zlecenia
}

