//------------------------------------------------------------------------------
function wybierzZlecZListy(e) {
   $("#zlec_lista_body").find('.wybrany').removeClass('wybrany');
    
    var wrsz = dajWiersz(e);
//    currentOrderId = $(wrsz).data('truckDataAllia')['nr_zlec_naszego'];
//    currentOrderId = $(wrsz).data('truckDataAllia');
    $(wrsz).addClass('wybrany');
    
//    dajAdresy(currentOrderId['nr_zlec_naszego'], false);
    dajAdresy(currentOrderId, false);
    
    // ==> UZUPEŁNIĆ: wyświetlić na mapie samochodów trasę tego zlecenia
}

