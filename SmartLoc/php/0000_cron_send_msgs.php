<?php

/* 0021_wyslij_wiad_telef.php
 * zapisać do kierowca_monitorowany id wszystkich wysyłanych msg i sms-gaps 
 * przy każdym wysłaniu przez http lub push (nie przez sms)
 */


// get global: n_prob_wyslania_siec


// get all: monitored drivers + their http_send_counter(s) (3-2-1-0) + their pending_msgs_sms


// for each driver

    // get all pending msgs + all sms-gaps


    // if there are none
        // if http_send_counter < n_prob_wyslania_siec
            // reset http_send_counter back to n_prob_wyslania_siec
        
        // if pending_msgs_sms !=== ''
            // reset pending_msgs_sms to ''


    // else

        // loop-check whether a confirmation has been received for any in pending_msgs_sms

        // if yes - reset http_send_counter back to n_prob_wyslania_siec
        // else - decrement the driver's http-send counter

        // if http-counter > 0
            // record new set of pending msgs
            updPendingIds($phone, $pendingIds);
            // create new http msg 
            // push it to the phone
            // decrement the driver's http_send_counter

        // else
            // create new sms msg 
            // sms it to the phone
            // reset http_send_counter back to n_prob_wyslania_siec
            // clear pending_msgs_sms to empty





//=====================================

    /* Założenia
     * - każda wiadomość tekstowa ma w bazie info czy była wysłana przez sms (sent_via_sms = true/false)
     * - dzięki temu przez sms wysyłamy każdą wiadomość tylko raz
     * - ale może ona być wysyłana dowolnie dużo razy siecią
     * 
     * - zdjęcia wysyłamy tylko przez push
     * 
     * - cron próbuje wysyłać siecią wszystkie zaległości i za każdym razem obniża licznik (cron_net_counter)
     * - gdy licznik dojdzie do 0 - cron wysyla sms wszystko co jeszcze nie było wysyłane sms
     * - każda wiadomość spushowana w czasie gdy cron odlicza w dół zostanie dołączona do pozostałych oczekujących,
     * niekiedy spowoduje to, że po pierwszym push zaraz zostanie wysłana sms
     * - po wysłaniu sms cron będzie od nowa próbował wysyłać wszystko siecią, aż licznik zejdzie do 0
     * - po otrzymaniu czegokolwiek siecią lub po wysłaniu czegokolwiek sms - cron przestawia cron_net_counter na max, 
     * - otrzymanie czegokolwiek siecią przestawia cron_net_counter na max
     */
            
            
    // sending new message to the phone
        // record new message in db - sent_via_sms = false
        // prepare string for sending
        // prepare pictures for sending
        // push
        // set cron_net_counter = max (2)
    
    // response to received msg from the phone 
        // prepare reception confs.
        // if the msg came via http
            // get pending-msgs and sms-gaps 
            // prepare string for sending - including reception confs.
            // send string via http
            // set cron_net_counter = max (2)
        // else
            // send only reception confs. via sms

    // cron
        // if cron_net_counter > 0
            // get pending-msgs + sms-gaps + pics - all
            // if there is anything to send
                // prepare string for sending
                // prepare pictures for sending
                // push
                // decrement cron_net_counter
        // else
            // get pending-msgs + sms-gaps - only where sent_via_sms === false
            // if there is anything to send
                // prepare string for sending
                // send sms
                // set sent_via_sms = true for every msg just sent


