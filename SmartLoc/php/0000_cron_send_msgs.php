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
 *      następnie czeka "wait_before_sms" minut na potwierdzenie odbioru
 *      jeżeli nie przyszło - cron wysyła tę wiadomość drugi i ostatni raz - sms-em
 *      jeżeli mimo to długo nie dotrze potwierdzenie odbioru - spedytor może zawsze wysłać tę wiadomość ponownie
 * 
 * - cron pracuje w 2 fazach, identyfikowanych przez zmienną dla danego telefonu "cron_sms": 
 *      sms         (cron_sms = true) - zbiera tylko to, co jeszcze nie poszło smsem oraz 
 *                                      od chwili push upłynęło "wait_before_sms" min oczekiwania na potwierdzenie
 *                                      i wysyła przez sms
 *      uśpienie    (cron_sms = false) - nic nie robi
 * - te fazy są indywidualne dla każdego telefonu - steruje nimi zmienna "cron_sms" zapisana w bazie
 * 
 * - cron co "cron_interval" minut pobiera wszystkie telefony i dla każdego 
 *      sprawdza w jakiej jest fazie
 *      jeśli w fazie sms - wysyła smsy
 *      "cron_interval" może być inny niż "wait_before_sms" - np. krótszy
 *      obsługuje telefony zawsze w tej samej kolejności
 * 
 * - cron przestawia cron_sms na 0 zawsze, gdy:
 *      wyśle smsy dla tego telefonu
 *      lub nie znajdzie nic do wysłania 
 * 
 * - otrzymanie czegokolwiek siecią powoduje natychmiastowe wysłanie wszystkich zaległych wiadomości w odpowiedzi http
 * 
 * - zdjęcia wysyłamy tylko przez http - telefon dowiaduje się o nich z otrzymanych wiadomości 
 *      i kieruje do serwera zapytanie o zdjęcie
 * 
 * 1 cron obsługuje wszystkie telefony w kolejności posortowanej po ich nr - jeśli nie zdąży w czasie swojego 
 * interwału, to uruchomi się kolejna instancja, ale tu pierwszy telefon będzie już obsłużony przez poprzednią
 * bo kolejność będzie ta sama.
 */
            
            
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
        // get "wait_before_sms" 
        // get all phones and their "cron_sms"s and sort them by phone
        // for each phone:
            // if "cron_sms === true"
                // get pending-msgs + sms-gaps - only those where 
                                                    // "sent_via_sms === false" 
                                                    // and was pushed more than "wait_before_sms" minutes ago
                // if there is anything to send
                    // prepare string for sending
                    // send sms
                    // for every pending-msg and sms-gap just sent - set "sent_via_sms = true" 
                // set "cron_sms = false"

//==============================================================================
