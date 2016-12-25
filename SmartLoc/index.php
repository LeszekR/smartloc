<!--
    Created on : 2016-10-26, 19:32:48
    Author     : LR
-->
<!DOCTYPE html>
<html>
    <head>
        <title>SmartLoc</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
        <link rel="stylesheet" type="text/css" href="../css/0000_smartloc.css"> 

        <link rel="stylesheet" type="text/css" href="../css/0001_wymiary.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0002_wymiary_okno.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0003_przyciski.css"> 

        <link id="css_kolory" rel="stylesheet" type="text/css" href="php/0002_kolory.php?kolor=1"> 

        <link rel="stylesheet" type="text/css" href="../css/0101_samochody.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0102_wiadomosci.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0103_mapa.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0104_zdjecie.css"> 

        <link rel="stylesheet" type="text/css" href="../css/0404_okna_male.css"> 


        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
        <script src="../js/lib/jquery-3.1.1.min.js"></script>
        <script src="../js/lib/jquery-ui.min.js"></script>

        <!--==> odkomentować dla DEMO-->
        <!--<script src="https://maps.googleapis.com/maps/api/js?sensor=false&v=3&libraries=geometry"></script>-->

        <!--==> odkomentować dla RELEASE-->
        <!--<script src="../js/0000_slownik.js"></script>-->
<!--        <script src="../dane/json/0002_dane_wiad.js"></script>
        <script src="../dane/json/0003_dane_pozycje.js"></script>-->

        <script type="text/javascript" src="php/0001_google_api.php"></script>

        <script src="../dane/json/0004_dane_adresy.js"></script>

        <script src="../js/0000_aaa_test_php.js"></script>

        <script src="../js/0010_zmienne.js"></script>
        <script src="../js/0013_zmienne_mapa.js"></script>
        <script src="../js/0021_akcje.js"></script>
        <script src="../js/0022_baza_danych.js"></script>
        <script src="../js/0023_widoki.js"></script>

        <script src="../js/0102_sam_sortuj.js"></script>
        <script src="../js/0150_sam_akcje.js"></script>

        <script src="../js/0250_wiad_akcje.js"></script>
        <script src="../js/0251_zdjecie_mysz.js"></script>
        <script src="../js/0252_zdjecie_akcje.js"></script>

        <script src="../js/0300_mapa.js"></script>
        <script src="../js/0301_znacznik.js"></script>
        <script src="../js/0302_menedzer_znacznikow.js"></script>
        <script src="../js/0303_mapa_grupowanie.js"></script>
        <script src="../js/0304_mapa_informacje.js"></script>
        <script src="../js/0310_mapa_sam.js"></script>
        <script src="../js/0320_mapa_trasa.js"></script>
        <script src="../js/0325_mapa_trasa_mysz.js"></script>
        <script src="../js/0330_mapa_geofenc.js"></script>

        <script src="../js/0421_okno_sam_akcje.js"></script>
        <script src="../js/0422_okno_sam_filtr.js"></script>
        <script src="../js/0423_okno_sam_dane.js"></script>
        <script src="../js/0424_okno_trasa_dane.js"></script>
        <script src="../js/0425_okno_nowe_zlec.js"></script>
        <script src="../js/0426_okno_wiadomosc.js"></script>

        <script src="../js/6001_html_sam.js"></script>
        <script src="../js/6002_html_wiad.js"></script>

    </head>

    <body onload="smartloc_init()">

        <div id="smartloc">

            <!--=============================================================-->
            <div id="lewa">

                <!--=========================================================-->
                <div id="samochody">
                    <div id="naglowki">
                        <table id="samoch_nag">
                            <tbody id="samoch_nag_body">
                                <tr>
                                    <td id="nag_wybierz" class="td_wybierz"></td>
                                    <td id="nag_ost_odpyt" class="td_ost_odpyt" data-tx="czas_od_odpyt"></td>
                                    <td id="nag_nr_zlec_naszego" class="td_nr_zlec_naszego" data-tx="nr_zlec_naszego"></td>
                                    <td id="nag_klient" class="td_klient" data-tx="klient"></td>
                                    <td id="nag_nr_zlec_klienta" class="td_nr_zlec_klienta" data-tx="nr_zlec_klienta"></td>
                                    <td id="nag_przewoznik" class="td_przewoznik" data-tx="przewoznik"></td>
                                    <td id="nag_kierowca" class="td_kierowca" data-tx="kierowca"></td>
                                    <td id="nag_sam_nr_rej" class="td_sam_nr_rej" data-tx="samochod"></td>
                                    <td id="nag_status" class="td_status" data-tx="status_zalad_rozlad"></td>
                                    <td id="nag_czas_dojazdu" class="td_czas_dojazdu" data-tx="czas_dojazdu"></td>
                                    <td id="nag_spedytorzy" class="td_spedytorzy" data-tx="spedytor"></td>
                                    <td id="nag_nowa_wiadom" class="td_nowa_wiadom" data-tx="wiadom_nieodczyt"></td>
                                    <td id="nag_tel_aktywny" class="td_tel_aktywny" data-tx="apk_tel_aktywna"></td>
                                    <td id="nag_ostatni" class="td_ostatni"></td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                    <div id="lista">
                        <table id="samoch_lista">
                            <!--<tbody id="samoch_lista_body"></tbody>-->
                        </table>
                    </div>
                </div>

                <!--=========================================================-->
                <div id="wiadom_naglowki"  class="ukryj">
                    <div id="wiadom_zlec_nasze" class="wiadom_naglow">
                        <h2 data-tx="zlecenie"></h2>
                        <h3 id="wiad_nr_zlec_naszego"></h3>
                        <h3 id="wiad_przewoznik"></h3>
                    </div>
                    <div id="wiadom_klient" class="wiadom_naglow">
                        <h2 data-tx="klient"></h2>
                        <h3 id="wiad_klient"></h3>
                        <h3 id="wiad_nr_zlec_klienta"></h3>
                    </div>
                    <div id="wiadom_kierowca" class="wiadom_naglow">
                        <h2 data-tx="kierowca"></h2>
                        <h3 id="wiad_kierowca"></h3>
                    </div>
                    <div id="wiadom_samochod" class="wiadom_naglow">
                        <h2 data-tx="samochod"></h2>
                        <h3 id="wiad_sam_nr_rej"></h3>
                        <h3 id="wiad_nacz_nr_rej"></h3>
                    </div>
                    <div id="wiadom_zalad" class="wiadom_naglow">
                        <h2 data-tx="zaladunek"></h2>
                        <h3 id="zal_termin"></h3>
                        <h3 id="zal_miasto" style="float: left;"></h3>
                    </div>
                    <div id="wiadom_rozlad" class="wiadom_naglow">
                        <h2 data-tx="rozladunek"></h2>
                        <h3 id="rozl_termin"></h3>
                        <h3 id="rozl_miasto" style="float: left;"></h3>
                    </div>
                </div>

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="wiadom_lista" class="ukryj"></div>
            </div>


            <!--=============================================================-->
            <div id="prawa">

                <!--=========================================================-->
                <div id="prawa_menu">
                    <input id="prz_zamknij" type="button" class="przyc_sredni" data-tx="zamknij" value=" ">
                    <input id="prz_ustawienia" type="button" class="przyc_sredni" data-tx="ustawienia" value=" ">

                    <input id="prz_A" type="button" class="przyc_maly" data-tx="A" value=" ">
                    <input id="prz_a" type="button" class="przyc_maly" data-tx="a" value=" ">

                    <input id="prz_fr" type="button" class="przyc_maly" data-tx="fr" value=" ">
                    <input id="prz_en" type="button" class="przyc_maly" data-tx="en" value=" ">
                    <input id="prz_pl" type="button" class="przyc_maly" data-tx="pl" value=" ">

                </div>

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="samoch_mapa"></div>

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="trasa_mapa" class="ukryj"></div>

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="zdjecie_tekst" class="ukryj">                    
                    <canvas id="wiadomosc_zdjecie_duze"></canvas>
                </div>


                <!--=========================================================-->
                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="okno_wiadomosc" class="ukryj">

                    <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <!--<div id="div_wiadom_czas_prze_kli">
                        <div id="wiad_liczba_wyslan" class="wiad_info">
                            <div class="okno_opis"><h3 data-tx="czas_odb"></h3></div>
                            <div class="okno_tekst" id="wiad_czas_odb"><h2>2016-10-23 15:30</h2></div>
                            <div class="okno_opis"><h3 data-tx="liczba_wyslan"></h3></div>
                            <div class="okno_tekst" id="wiad_liczba_wyslan"><h2>2</h2></div>
                            <div class="okno_opis"><h3 data-tx="ostatnio_wyslano"></h3></div>
                            <div class="okno_tekst" id="wiad_ostatnio_wyslano"><h2>2016-10-22 15:28</h2></div>
                        </div>

                    </div>-->

                    <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                    <div id="wiad_adr_zal">
                        <div class="okno_opis"><h3 data-tx="zaladunek"></h3></div>
                        <div id="wiad_zaladunek" class="okno_tekst"><h2>Nutricia zakłady produkcyjne sp. z o.o. ul. Marka z Jemielnicy 1, PL- 45952 OPOLE-możliwy przestój na rozładunku >>GODZINA ROZŁADUNKU DO POTWIERDZENIA >>>  po rozładunku proszę o potwierdzenie godziny wjazdu i wyjazdu na miejscu rozładunku >>>>> 
                            </h2></div>
                    </div>
                    <div id="wiad_adr_rozl">
                        <div class="okno_opis"><h3 data-tx="rozladunek"></h3></div>
                        <div id="wiad_rozladunek" class="okno_tekst"><h2>AMAZON –POZ1, Ul. Poznanska 1d, PL- 62-080 SADY, fix termin: 08:20, 11.01.2016, nr rozład: 858 256 20. 
                            </h2></div>
                    </div>

                    <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                    <div id="div_wiad_tekst">
                        <textarea id="wiad_tekst" class="textarea"></textarea>
                    </div>

                    <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                    <div id="div_wiad_szybkie">
                        <input id="prz_czy_zal_skonczony" type="button" class="przycisk prz_wiadom_szybka" data-tx="czy_zal_skonczony" value=" ">
                        <input id="prz_czy_rozl_skonczony" type="button" class="przycisk prz_wiadom_szybka" data-tx="czy_rozl_skonczony" value=" ">
                        <input id="prz_skontaktuj_sie" type="button" class="przycisk prz_wiadom_szybka" data-tx="skontaktuj_sie" value=" ">
                        <input id="prz_wlacz_apk" type="button" class="przycisk prz_wiadom_szybka" data-tx="wlacz_apk" value=" ">
                    </div>

                    <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                    <div id="div_wiad_sms">
                        <h2>Smartloc na telefonie kierowcy jest wyłączony.</h2>
                        <h2>Wiadomość można teraz wysłac tylko przez sms. To może pociągnąć koszty dla przewoźnika.</h2>
                        <h2>Jeśli decydujesz wysłać wiadomość sms-em zaznacz ten checkbox:</h2> 
                        <br>
                        <h2 id="h_chkb_sms">
                            <label for="chkb_sms" data-tx="wyslij_przez_sms"></label>
                            <input id="chkb_wyslij_przez_sms" type="checkbox" name="chkb_sms">
                        </h2>
                    </div>
                </div>

            </div>

            <!--=============================================================-->
            <div id="przyciski_dol">

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="lewa_przyciski" class="pokaz">
                    <input id="prz_sam_pozycja" type="button" class="przycisk" data-tx="sprawdz_pozycje" value=" ">
                    <input id="prz_sam_wiadomosc" type="button" class="przycisk" data-tx="wyslij_wiadom" value=" ">
                    <input id="prz_sam_przydz_zlec" type="button" class="przycisk" data-tx="przydziel_zlecenia" value=" ">
                    <input id="prz_sam_odswiez" type="button" class="przycisk" data-tx="odswiez_dane" value=" ">

                    <input id="prz_wiad_akcje" type="button" class="przycisk ukryj" data-tx="akcje" value=" ">
                    <input id="prz_wiad_mapa" type="button" class="przycisk ukryj" data-tx="mapa" value=" ">
                    <input id="prz_wiad_samochody" type="button" class="przycisk ukryj" data-tx="samochody" value=" ">
                </div>

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="prawa_przyciski">
                    <input id="prz_przeslij_dalej" type="button" class="przycisk ukryj" data-tx="przeslij_dalej" value=" ">
                    <input id="prz_wiad_ok" type="button" class="przycisk ukryj" data-tx="wyslij" value=" ">
                    <input id="prz_wiad_anuluj" type="button" class="przycisk ukryj" data-tx="anuluj" value=" ">

                    <input id="prz_poprzednie" type="button" class="przyc_maly ukryj" value="<">
                    <input id="prz_powieksz" type="button" class="przyc_maly ukryj" value="+">
                    <input id="prz_zmniejsz" type="button" class="przyc_maly ukryj" value="-">
                    <input id="prz_nastepne" type="button" class="przyc_maly ukryj" value=">">
                </div>


            </div>

            <!--=============================================================-->
            <div id="szyba_filtr_samochodow" class="ukryj">

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="okno_filtr_samochodow" class="okno">

                    <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                    <div id="div_filtr_sam_lewa">
                        <input id="prz_wszystkie" type="button" class="przycisk prz_filtr_samoch" data-tx="wszystkie"  value=" ">
                        <input id="prz_moje" type="button" class="przycisk prz_filtr_samoch" data-tx="moje" value=" ">
                        <input id="prz_niepuste" type="button" class="przycisk prz_filtr_samoch" data-tx="niepuste" value=" ">
                        <input id="prz_puste" type="button" class="przycisk prz_filtr_samoch" data-tx="puste" value=" ">
                    </div>

                    <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                    <div id="div_filtr_sam_prawa">

                        <div class="div_filtr_sam_kryteria">
                            <select id="combo_filtr_sam_operator_1"></select>
                            <select id="combo_filtr_sam_elementy_1"></select>
                            <input id="txt_filtr_sam_elementy_1" class="ukryj" type="text">
                            <input id="prz_text_combo_1" class="prz_regex przyc_sredni" data-tx="pole_tekst">
                        </div>

                        <div class="div_filtr_sam_spojnik">
                            <input id="radio_filtr_sam_oraz_1" name="radio_filtr_sam_1" type="radio" class="radio_oraz" value="oraz">
                            <label for="radio_filtr_sam_oraz_1" class="label_oraz" data-tx="oraz"></label>
                            <input id="radio_filtr_sam_lub_1" name="radio_filtr_sam_1" type="radio" class="radio_lub" value="lub">
                            <label for="radio_filtr_sam_lub_1" class="label_lub"  data-tx="lub"></label>
                        </div>

                        <div class="div_filtr_sam_kryteria">
                            <select id="combo_filtr_sam_operator_2"></select>
                            <select id="combo_filtr_sam_elementy_2"></select>
                            <input id="txt_filtr_sam_elementy_2" class="ukryj" type="text">
                            <input id="prz_text_combo_2" class="prz_regex przyc_sredni" data-tx="pole_tekst">
                        </div>

                        <div class="div_filtr_sam_spojnik">
                            <input id="radio_filtr_sam_oraz_2" name="radio_filtr_sam_2" type="radio" class="radio_oraz" value="oraz">
                            <label for="radio_filtr_sam_oraz_2" class="label_oraz" data-tx="oraz"></label>
                            <input id="radio_filtr_sam_lub_2" name="radio_filtr_sam_2" type="radio" class="radio_lub" value="lub">
                            <label for="radio_filtr_sam_lub_2" class="label_lub"  data-tx="lub"></label>
                        </div>

                        <div class="div_filtr_sam_kryteria">
                            <select id="combo_filtr_sam_operator_3"></select>
                            <select id="combo_filtr_sam_elementy_3"></select>
                            <input id="txt_filtr_sam_elementy_3" class="ukryj" type="text">
                            <input id="prz_text_combo_3" class="prz_regex przyc_sredni" data-tx="pole_tekst" value=" ">
                        </div>


                        <div class="div_filtr_sam_ok">
                            <div id="div_blad_filtra"><h2 data-tx="podaj_kryt_filtra"></h2></div>
                            <input id="prz_filtr_sam_ok" type="button" class="przycisk" data-tx="ok" value=" ">
                        </div>
                    </div>

                    <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                    <div id="div_filtr_sam_dol">
                        <input id="prz_filtr_sam_anuluj" type="button" class="przycisk" data-tx="anuluj" value=" ">
                        <input id="prz_filtr_wyczysc_wszystkie" type="button" class="przycisk" data-tx="filtr_wyczysc_wszystkie" value=" ">
                    </div>
                </div>
            </div>

            <!--=============================================================-->
            <div id="szyba_akcje_samochodu" class="ukryj">

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="okno_akcje_samochodu" class="okno">
                    <div id="div_akc_sam_nagl">
                        <div class="okno_opis"><h3 data-tx="przewoznik"></h3></div>
                        <div class="okno_tekst" id="akc_sam_przewoznik"><h2></h2></div>
                        <div class="okno_opis"><h3 data-tx="kierowca"></h3></div>
                        <div class="okno_tekst" id="akc_sam_kierowca"><h2></h2></div>
                        <div class="okno_opis"><h3 data-tx="zestaw"></h3></div>
                        <div class="okno_tekst" id="akc_sam_zestaw"><h2></h2></div>
                    </div>
                    <input id="prz_zadzwon_kierowca" type="button" class="przycisk prz_akcje_samoch" data-tx="zadzwon_kierowca" value=" ">
                    <input id="prz_zadzwon_przewoznik" type="button" class="przycisk prz_akcje_samoch" data-tx="zadzwon_przewoznik" value=" ">
                    <input id="prz_monitoruj_start" type="button" class="przycisk prz_akcje_samoch" data-tx="monitoruj_start" value=" ">
                    <input id="prz_monitoruj_stop" type="button" class="przycisk prz_akcje_samoch" data-tx="monitoruj_stop" value=" ">
                    <input id="prz_sms_aktywacja" type="button" class="przycisk prz_akcje_samoch" data-tx="sms_aktywacja" value=" ">
                    <div id="div_akc_sam_anuluj">
                        <input id="prz_akc_sam_anuluj" type="button" class="przycisk" data-tx="anuluj" value=" ">
                    </div>
                </div>
            </div>

            <!--=============================================================-->
            <div id="szyba_menu" class="ukryj">

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="okno_menu" class="okno">
                    <input id="prz_zmien_haslo" type="button" class="przyc_menu" data-tx="zmien_haslo" value=" ">
                    <input id="prz_ust_kontr_aut" type="button" class="przyc_menu" data-tx="ustawienia_kontroli_aut" value=" ">
                    <input id="prz_alarmy" type="button" class="przyc_menu" data-tx="alarmy" value=" ">
                    <input id="prz_dodaj_uzytk" type="button" class="przyc_menu" data-tx="dodaj_uzytkownika" value=" ">
                    <input id="prz_kolory" type="button" class="przyc_menu" data-tx="kolory" value=" ">
                </div>
            </div>

            <!--=============================================================-->
            <div id="szyba_kolory" class="ukryj">

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="okno_kolory" class="okno">
                    <div id="okno_kolory_gora">                        
                        <input id="prz_szary" type="button" class="przycisk" data-tx="szary" value=" ">
                        <input id="prz_zielony" type="button" class="przycisk" data-tx="zielony" value=" ">
                        <input id="prz_rozowy" type="button" class="przycisk" data-tx="rozowy" value=" ">
                    </div>
                    <div id="okno_kolory_dol">                        
                        <input id="prz_kolory_anuluj" type="button" class="przycisk" data-tx="anuluj" value=" ">
                        <input id="prz_kolory_ok" type="button" class="przycisk" data-tx="ok" value=" ">
                    </div>
                </div>
            </div>
            
            <!--=============================================================-->
                    <!--OKNO WIADOMOŚĆ WERSJA PŁYWAJĄCA<!--
                        <div id="szyba_wiadomosc" class="ukryj">
            
                             - - - - - - - - - - - - - - - - - - - - - - - - - - - - 
                            <div id="okno_wiadomosc" class="okno">
            
                                 - - - - - - - - - - - - - - - - - - - - - - - - - - 
                                <div id="div_wiadom_czas_prze_kli">
                                    <div id="wiad_liczba_wyslan" class="wiad_info">
                                        <div class="okno_opis"><h3 data-tx="czas_odb"></h3></div>
                                        <div class="okno_tekst" id="wiad_czas_odb"><h2>2016-10-23 15:30</h2></div>
                                        <div class="okno_opis"><h3 data-tx="liczba_wyslan"></h3></div>
                                        <div class="okno_tekst" id="wiad_liczba_wyslan"><h2>2</h2></div>
                                        <div class="okno_opis"><h3 data-tx="ostatnio_wyslano"></h3></div>
                                        <div class="okno_tekst" id="wiad_ostatnio_wyslano"><h2>2016-10-22 15:28</h2></div>
                                    </div>
            
                                    <div id="wiad_info_przew" class="wiad_info">
                                        <div class="okno_opis"><h3 data-tx="nasze_zlecenie"></h3></div>
                                        <div class="okno_tekst" id="wiad_nasze_zlecenie"><h2>16000265</h2></div>
                                        <div class="okno_opis"><h3 data-tx="przewoznik"></h3></div>
                                        <div class="okno_tekst" id="wiad_przewoznik"><h2>Meble Sosnowe</h2></div>
                                        <div class="okno_opis"><h3 data-tx="kierowca"></h3></div>
                                        <div class="okno_tekst" id="wiad_kierowca"><h2>Stefania Józkowiak-Gałązka</h2></div>
                                        <div class="okno_opis"><h3 data-tx="zestaw"></h3></div>
                                        <div class="okno_tekst" id="wiad_zestaw"><h2>GDA8055/WX0039B</h2></div>
                                    </div>
            
                                    <div id="wiad_info_kli" class="wiad_info">
                                        <div class="okno_opis"><h3 data-tx="nr_zlecenia_klienta"></h3></div>
                                        <div class="okno_tekst" id="wiad_nr_zlecenia_klienta"><h2>9229a-19200</h2></div>
                                        <div class="okno_opis"><h3 data-tx="klient"></h3></div>
                                        <div class="okno_tekst" id="wiad_klient"><h2>Geodis Ama</h2></div>
                                    </div>
            
                                </div>
            
                                 - - - - - - - - - - - - - - - - - - - - - - - - - - 
                                <div id="div_wiad_adresy">
                                    <div id="wiad_adr_zal">
                                        <div class="okno_opis"><h3 data-tx="zaladunek"></h3></div>
                                        <div id="wiad_zaladunek" class="okno_tekst"><h2>Nutricia zakłady produkcyjne sp. z o.o. ul. Marka z Jemielnicy 1, PL- 45952 OPOLE-możliwy przestój na rozładunku >>GODZINA ROZŁADUNKU DO POTWIERDZENIA >>>  po rozładunku proszę o potwierdzenie godziny wjazdu i wyjazdu na miejscu rozładunku >>>>> 
                                            </h2></div>
                                    </div>
                                    <div id="wiad_adr_rozl">
                                        <div class="okno_opis"><h3 data-tx="rozladunek"></h3></div>
                                        <div id="wiad_rozladunek" class="okno_tekst"><h2>AMAZON –POZ1, Ul. Poznanska 1d, PL- 62-080 SADY, fix termin: 08:20, 11.01.2016, nr rozład: 858 256 20.
                                            </h2></div>
                                    </div>
                                </div>
            
                                 - - - - - - - - - - - - - - - - - - - - - - - - - - 
                                <div id="div_wiad_tresc">
                                    <div id="div_wiad_tekst">
                                        <textarea id="wiad_tekst" class="textarea"></textarea>
                                    </div>
            
                                     - - - - - - - - - - - - - - - - - - - - - - - - - - 
                                    <div id="div_wiad_szybkie">
                                        <input id="prz_czy_zal_skonczony" type="button" class="przycisk prz_wiadom_szybka" data-tx="czy_zal_skonczony" value=" ">
                                        <input id="prz_czy_rozl_skonczony" type="button" class="przycisk prz_wiadom_szybka" data-tx="czy_rozl_skonczony" value=" ">
                                        <input id="prz_wlacz_apk" type="button" class="przycisk prz_wiadom_szybka" data-tx="wlacz_apk" value=" ">
                                        <input id="prz_skontaktuj_sie" type="button" class="przycisk prz_wiadom_szybka" data-tx="skontaktuj_sie" value=" ">
                                        <input id="prz_przeslij_dalej" type="button" class="przycisk" data-tx="przeslij_dalej" value=" ">
                                        <input id="prz_wiad_ok" type="button" class="przycisk" data-tx="wyslij" value=" ">
                                    </div>
                                </div>
            
                                 - - - - - - - - - - - - - - - - - - - - - - - - - - 
                                <div id="div_wiad_sms">
                                    <h2>Smartloc na telefonie kierowcy jest wyłączony.</h2>
                                    <h2>Wiadomość można teraz wysłac tylko przez sms. To może pociągnąć koszty dla przewoźnika.</h2>
                                    <h2>Jeśli decydujesz wysłać wiadomość sms-em zaznacz ten checkbox:</h2> 
                                </div>
                                <div id="div_wiad_przyciski">
                                    <h2><label for="chkb_sms" data-tx="wyslij_przez_sms"></label></h2>
                                    <input id="chkb_wyslij_przez_sms" type="checkbox" name="chkb_sms">
                                    <input id="prz_wiad_anuluj" type="button" class="przycisk" data-tx="anuluj" value=" ">
                                </div>
                            </div>
                        </div>-->

            <!--=============================================================-->
            <div id="szyba_dialog" class="ukryj">

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="okno_dialog" class="okno">
                    <div id="dialog_tresc"></div>
                    <div id="dialog_przyc">
                        <input id="prz_dialog_ok" type="button" class="przycisk" data-tx="ok" value=" ">
                    </div>
                </div>
            </div>

        </div>
    </body>
</html>
