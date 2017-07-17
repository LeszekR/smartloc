//------------------------------------------------------------------------------
function wybierzZlecZListy(e) {
   $("#zlec_lista_body").find('.wybrany').removeClass('wybrany');
    
    var wrsz = dajWiersz(e);
//    currentOrderId = $(wrsz).data('dane_sam_wszystkieia')['nr_zlec_naszego'];
//    currentOrderId = $(wrsz).data('dane_sam_wszystkieia');
    $(wrsz).addClass('wybrany');
    
//    dajAdresy(currentOrderId['nr_zlec_naszego'], false);
    dajAdresy(currentOrderId, false);
    
    // ==> UZUPEŁNIĆ: wyświetlić na mapie samochodów trasę tego zlecenia
}

