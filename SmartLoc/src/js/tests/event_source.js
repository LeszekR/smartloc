//------------------------------------------------------------------------------
if (typeof (EventSource) !== "undefined") {
    var source = new EventSource('../src/php/0000_push_to_desktop.php');
    
    source.onmessage = function (event) {
        dialog(event.data);
    }
    
//    source.onerror = function (e) {
//        dialog('Błąd event-source z serwera: ' + e.data);
//    }
    
} else {
    dialog('Ta przeglądarka nie obsługuje zdarzeń z serwera.');
}