<?php


/* UWAGA - zmienić 
 * - usunąć liczenie cron - tylko raz push i raz sms potem śpi
 * - dodać czas wyłączenia wiadomości z cron-sms - taki, żeby zdążyła przyjść odpowiedź
 *      po pushu zanim wiadomość pójdzie smsem, 
 * - pozostałe mają iść smsem, żeby nowe wiadomości nie blokowały wysyłania starych gdy telefon poza siecią
 */



//==============================================================================

/* Założenia
 * - każda wiadomość tekstowa ma w bazie info czy była wysłana przez sms: "sent_via_sms = true/false"
 * - dzięki temu przez sms wysyłamy każdą wiadomość tylko raz
 * - ale może ona być wysyłana dowolnie dużo razy siecią
 * - wiadomość uznawana jest za doręczoną, gdy w bazie pojawi się pozycja jej odbioru przez telefon,
 * 
 * - cron pracuje w 3 fazach, identyfikowanych przez zmienną globalną dla danego telefonu "cron_net_counter": 
 *      push        (cron_net_counter > 1) - zbiera wszystko, co nie ma pozycji odbioru i wysyła przez push
 *      sms         (cron_net_counter = 1) - zbiera tylko to, co jeszcze nie poszło smsem i wysyła przez sms
 *      uśpienie    (cron_net_counter = 0) - nic nie robi
 * 
 * - kazdy push cron-a dekrementuje cron_net_counter
 * - cron przestawia cron_net_counter na 0 zawsze, gdy:
 *      wyśle sms
 *      lub nie znajdzie nic do wysłania 
 * 
 * - wysłanie nowej wiadomości
 *      najpierw zawsze wywołuje jej push, a następnie:
 *      jeżeli cron jest w stanie > 0 - pozostawia go bez zmian - dzięki temu nie powstanie
 *          sytuacja gdy kolejne próby wysłania wiadomości spowodują utrzymywanie cron w stanie > 1
 *          przez co narastająca liczba wiadomości będzie w nieskończoność oczekiwać na wysłanie przez sms 
 *          (np. wiadomość wysłana, w fazie cron_net_counter = 1 po pierwszym push zaraz zostanie wysłana przez sms)
 *      jeżeli cron jest w stanie 0 - przestawia cron_net_counter na max, dzięki temu cron będzie 
 *          próbował ją wysłać kilka razy przez push, a na końcu przez sms
 * 
 * - otrzymanie czegokolwiek siecią przestawia cron_net_counter na max, bo znaczy że telefon jest w sieci
 * 
 * - zdjęcia wysyłamy tylko przez push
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
        // get "cron_net_counter" 
        // if "cron_net_counter === 0" 
            // set "cron_net_counter = max (3)"
    
    // response to received msg from the phone 
        // if the msg came via http
            // set "cron_net_counter = max (3)"
            // get string + pix from http message
            // get pending-msgs + sms-gaps + pix - all
            // prepare string for sending
            // prepare pix for sending
        // else
            // get string from sms message
        // record the message in db and prepare reception confs.
        // if the msg came via http
            // add reception confs. to the string to be sent back
            // send string + pix via http
        // else
            // send only reception confs. via sms

    // cron
        // get all phones and sort them
        // for each phone:
            // get "cron_net_counter" 
            // if "cron_net_counter > 1"
                // get pending-msgs + sms-gaps + pix - all
                // if there is anything to send
                    // prepare string for sending
                    // prepare pix for sending
                    // push string + pix
                    // decrement "cron_net_counter"
                // else 
                    // set "cron_net_counter = 0"
            // else if "cron_net_counter === 1"
                // get pending-msgs + sms-gaps - only where "sent_via_sms === false"
                // if there is anything to send
                    // prepare string for sending
                    // send sms
                    // for every pending-msg and sms-gap just sent - set "sent_via_sms = true" 
                // set "cron_net_counter = 0"

//==============================================================================

