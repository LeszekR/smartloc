<?php


//==============================================================================

/* Założenia
 * - każda wiadomość wysyłana jest raz przez push i - jeśli trzeba - raz przez sms
 * - każda wiadomość ma w bazie info czy była wysłana przez sms: "sent_via_sms = true/false"
 *      dzięki temu przez sms wysyłamy każdą wiadomość tylko raz
 * - wiadomość uznawana jest za doręczoną, gdy w bazie pojawi się pozycja jej odbioru przez telefon,
 * 
 * - ponieważ
 *      sms może zawierać wiele wiadomości (po złączeniu i kompresji)
 *      i może być podzielony na części, z których któraś może nie dotrzeć (razem z innymi)
 *      i dlatego trzeba przechowywać postać skompresowanego sms, jaka została wysłana
 * - każda część wiadomości sms jest zapisywana osobno w specjalnej tablicy
 * - wezwanie z do uzupełnienia brakującej części sms powoduje pobranie wiadomości o tym smsId z tej tablicy,
 * - po otrzymaniu potwierdzeń wszystkich składników sms - zostają one usunięte z bazy
 * 
 * - wysłanie nowej wiadomości
 *      najpierw zawsze wywołuje jej push
 *      następnie czeka "cron_wait_with_sms" minut na potwierdzenie odbioru
 *      jeżeli nie przyszło - cron wysyła tę wiadomość drugi i ostatni raz - sms-em
 *      jeżeli mimo to długo nie dotrze potwierdzenie odbioru - spedytor może zawsze wysłać tę wiadomość ponownie
 * 
 * - cron pracuje w 2 fazach, identyfikowanych przez zmienną dla danego telefonu "cron_sms": 
 *      sms         (cron_sms = true) - zbiera tylko to, co jeszcze nie poszło smsem oraz 
 *                                      od chwili push upłynęło "cron_wait_with_sms" min oczekiwania na potwierdzenie
 *                                      i wysyła przez sms
 *      uśpienie    (cron_sms = false) - nic nie robi
 * - te fazy są indywidualne dla każdego telefonu - steruje nimi zmienna "cron_sms" zapisana w bazie
 * 
 * - cron co "cron_interval" minut pobiera wszystkie telefony i dla każdego 
 *      sprawdza w jakiej jest fazie
 *      jeśli w fazie sms - wysyła smsy
 *      "cron_interval" może być inny niż "cron_wait_with_sms" - np. krótszy
 *      obsługuje telefony zawsze w tej samej kolejności
 * 
 * - cron przestawia cron_sms na 0 zawsze, gdy:
 *      wyśle smsy dla tego telefonu
 *      lub nie znajdzie nic do wysłania 
 * 
 * - otrzymanie czegokolwiek siecią powoduje natychmiastowe wysłanie wszystkich zaległych wiadomości w odpowiedzi http
 * 
 * - zdjęcia wysyłamy tylko przez http 
 * - telefon dowiaduje się o nich z otrzymanych wiadomości i kieruje do serwera zapytanie o zdjęcie
 * 
 * 1 cron obsługuje wszystkie telefony w kolejności posortowanej po ich nr - jeśli nie zdąży w czasie swojego 
 * interwału, to uruchomi się kolejna instancja, ale tu pierwszy telefon będzie już obsłużony przez poprzednią
 * bo kolejność będzie ta sama.
 */
            
            
//==============================================================================
// ALGORITHM - all paths of sending msgs to phone

    // sending new message to the phone
        // record new message and new pix in db (with default "sent_via_sms = false" in each)
        // prepare string for sending
        // prepare pix for sending
        // push
        // set "cron_sms = true"
    
    // response to received msg from the phone 
        // if the msg came via http
            // get string + pix from http message
            // get pending-msgs + sms-gaps - all
            // if there is anything to send => set "cron_sms = true"
        // else
            // get string from sms message
        // record the message in db and prepare reception confs.
        // if the msg came via http
            // prepare string from pending-msg + sms-gaps (if there are any) 
            // add reception confs. to the string
            // send string via http
        // else
            // send only reception confs. via sms

    // cron
        // get "cron_wait_with_sms" 
        // get all phones and their "cron_sms"s and sort them by phone
        // for each phone:
            // if "cron_sms === true"
                // get pending-msgs + sms-gaps - only those where 
                                                    // "sent_via_sms === false" 
                                                    // and was pushed more than "cron_wait_with_sms" minutes ago
                // if there is anything to send
                    // prepare string for sending
                    // send sms
                    // for every pending-msg just sent - set "sent_via_sms = true" 
                // set "cron_sms = false"

//==============================================================================
require '0000_baza_zapytania_gotowe.php';
require '0000_daj_wiad_do_wyslania.php';


// ==> UZUPEŁNIĆ: obsłużyć cron na przypadek wielu firm korzystających z wielu baz SmartLoc


// *** get "cron_wait_with_sms"
$cronWaitWithSms = getGlobalVar('cron_wait_with_sms');


// *** get all phones and their "cron_sms"s and sort them by phone
$phonesAll = selPhonesAll();


// *** for each phone:
foreach ($phonesAll as $phoneData) {

    // *** if "cron_sms === true"
    if ($phoneData['cron_sms'] === 't') {

        // *** get pending-msgs + sms-gaps - only those where 
        // *** "sent_via_sms === false" 
        // *** and was pushed more than "cron_wait_with_sms" minutes ago
        $pendingMsgsSms = &getPendingMsgsSms($phoneData, $cronWaitWithSms);


        // *** if there is anything to send
        if (count($pendingMsgsSms[0])) {

            // *** prepare string for sending
            // *** send sms
            prepareSendToPhone($phoneData['telefon'], $pendingMsgsSms[0], 'sms');

            // *** for every pending-msg just sent - set "sent_via_sms = true" 
            foreach ($pendingMsgsSms[1] as $pm)
                updViaSms($pm);
        }

        // *** set "cron_sms = false"
        setCronSms($phoneData['telefon'], false);
    }
}


