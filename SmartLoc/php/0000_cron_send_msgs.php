<?php

/* 0021_wyslij_wiad_telef.php
 * zapisać do kierowca_monitorowany id wszystkich wysyłanych msg i sms-gaps 
 * przy każdym wysłaniu przez push (nie przez sms)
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








