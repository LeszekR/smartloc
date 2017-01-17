<?php

require '0000_kompresja.php';

$okres_blokady_zadania_brakow_sms = 60 * 1000 * 10;
$key = 'AIzaSyBft-RRY2hQZ2XlX6vwhv7poBUuS0jfFXs';

//------------------------------------------------------------------------------
function wyslijDoTelefonuSiec($phoneIdentifier, $message) {
    $message = kompresja($message); 	

	$data = array(
		'to' => $phoneIdentifier,
		'data' => array(
			'message' => $message,
		)
	);

	$s = curl_init(); 

	curl_setopt($s, CURLOPT_URL, 'https://fcm.googleapis.com/fcm/send'); 
	curl_setopt($s, CURLOPT_HTTPHEADER, array('Content-Type:application/json', 'Authorization:key='.$key));
	curl_setopt($s, CURLOPT_RETURNTRANSFER, true); 

	curl_setopt($s, CURLOPT_POST, true); 
	curl_setopt($s, CURLOPT_POSTFIELDS, json_encode($data)); 

	$output = curl_exec($s); 
	$status = curl_getinfo($s,CURLINFO_HTTP_CODE); 
	curl_close($s); 

	$response = json_decode($output);
	return $response->message_id;
}

//------------------------------------------------------------------------------
// Obsluguje wyslanie do telefonu czegokolwiek - gzipuje, robi base64, cokolwiek co musi, ale telefon dostanie dany kawalek tekstu objety naszym protokolem
function wyslijDoTelefonu($phoneNumber, $phoneIdentifier, $message) {
	// WYSYLANIE SMS!
	wyslijDoTelefonuSiec($phoneIdentifier, $message);
    // wyslanie PROWIZORKA DO TESTÓW - TU POTRZEBA ZREALIZOWAĆ PROTOKÓŁ
    // ... protokół (czekanie na potwierdzenie itd)...
    
    // wysłanie siecią - PUSH
    
    // wysłanie przez sms
}

//------------------------------------------------------------------------------
function wyslijDoKierowcy($telefon, $samochod_id, $wiadomosc_id, $nadawca = '', $tresc = '') {

    if ($telefon === null || $telefon === '') {
        BazaPg::Begin();
        $telefon = sqlSelect("public.sl_kierowca", "telefon", "samochod_id = $samochod_id");
        if ($tresc === '')
            $tresc = sqlSelect("smartloc.wiadomosc", "nadawca, tresc", "id=$wiadomosc_id");
        BazaPg::Commit();
    }
    
    // DOKOŃCZYĆ ....
//    $wiadomosc = sqlSelect('smartloc.wiadomosc', 'nadawca, ....... ppobrać czas n_poz', $warunki, $wartosci)
//
//    wyslijDoTelefonu($telefon, 'IDENTYFIKATOR FIREBASE!!!!', $wiadomosc);
}

//------------------------------------------------------------------------------
// wysłanie zaległych wiadomości
function wyslijZalegleWiad($telefon) {

    global $okres_blokady_zadania_brakow_sms;

    // sprawdzenie czy już upłynął wymagany czas od ostatniego wysłania zaległych wiadomości
    $czas_brakow_sms = sqlSelect("smartloc.kierowca_monitorowany", "EXTRACT (EPOCH FROM czas_brakow_sms) AS czas", "telefon = $1", array($telefon));

    if (time() > $czas_brakow_sms + $okres_blokady_zadania_brakow_sms) {


        BazaPg::Begin();

        // pobranie zaległych wiadomości
        $samochod_id = sqlSelect("public.sl_kierowca", "samochod_id", "telefon = $1", array($telefon));

        $sql = "SELECT w.id, nadawca, tresc, c AS czas_nad
                FROM 
                    (SELECT id, samochod_id, nadawca, n_poz, tresc
                    FROM smartloc.wiadomosc
                    WHERE 
                        samochod_id = $samochod_id
                        AND do_kierowcy = 1
                        AND o_poz IS NULL AND c_poz IS NULL) w

                LEFT JOIN smartloc.pozycja
                ON pozycja.id = w.n_poz";

        $wiadomosci = BazaPg::sqlZapytanie(null, $sql);

        BazaPg::Commit();


        // wysłanie
        wyslijWiadomosciKierowcy($telefon, 'IDENTYFIKATOR FIREBASE!!!!', $wiadomosci);

        // zapisanie nowego czasu ostatniego wysłania zaległych wiadomości do kierowcy
        //...==> WYKONAĆ PO TESTACH, bo będzie blokowało zrzut na parę minut - zakładam ok 10 min
    }
}

//------------------------------------------------------------------------------
function wyslijWiadomosciKierowcy($telefon, $phoneIdentifier, $wiadomosci) {
    $wiad_wyslij = '';

    foreach ($wiadomosci as $w) { 

        // kompresja czasu - odcięcie ostatnich 2 cyfr
        $czas = $w['czas_nad'];
        $czas = substr($czas, 0, strlen($czas) - 2);

        // string wiadomości
        $wiad_wyslij .= '^a' . $w['id'] . '*' . $czas . '*' . $w['nadawca'] . '*' . $w['tresc'];
    }
    $wiad_wyslij = substr($wiad_wyslij, 1);

    wyslijDoTelefonu($telefon, $phoneIdentifier, $wiad_wyslij);
}
