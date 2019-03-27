<!--
    Created on : 2016-10-26, 19:32:48
    Author     : LR
-->
<?php $gr = $_SESSION['grupa_id']; 
//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../utils/dictionary.php';
$slownik = dajSlownik(false);
?>

<!DOCTYPE html>
<html>
    <head>
        <title>SmartLoc</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
        <!-- WYŁĄCZENIE pobiernia ikony programu do zakładki przeglądarki -->
        <!-- konwerter obrazów do ikon tutaj: http://convertico.com/ -->
        <link rel="icon" href="data:,">
        
        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
        <link id="css_kolory" rel="stylesheet" type="text/css" href="../php/colors/get_color_file.php"> 
        <!--<link id="css_kolory" rel="stylesheet" type="text/css" href="../php/colors/get_color_arr_templ.php">--> 
        <link rel="stylesheet" type="text/css" href="../css/0000_smartloc.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0001_wymiary.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0002_wymiary_okno.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0003_przyciski.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0100_logowanie.css">
        <link rel="stylesheet" type="text/css" href="../css/0101_samochody.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0103_mapa.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0404_okna_male.css"> 

        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
        <!--<script src="https://ajax.aspnetcdn.com/ajax/jQuery/jquery-3.3.1.min.js"></script>-->
        <!--<script src="https://ajax.googleapis.com/ajax/libs/jquery/3.3.1/jquery.min.js"></script>-->
        <script type="text/javascript" src="../js/lib/jquery-3.1.1.min.js"></script>

        <!--<script src="http://ajax.googleapis.com/ajax/libs/jquery/2.1.1/jquery.min.js"></script>-->
        <script type="text/javascript" src="../js/lib/jquery-ui.min.js"></script>
        <script type="text/javascript" src="../js/lib/md5.js"></script>
        
<!--        <script type="text/javascript" src="./php/webpage/google_api.php"></script>-->
        <script src="./php/webpage/google_api.php"></script>

        <!--<script src="../js/tests/event_source.js"></script>-->
        <script src="../js/testingFuncs/test_php.js"></script>
 
        <script src="../js/utils/arrayComparator.js"></script>
        <script src="../js/utils/database.js"></script>
        <script src="../js/utils/debugLog.js"></script>
        <script src="../js/utils/filterList.js"></script>
        <script src="../js/utils/httpError.js"></script>
        <script src="../js/utils/ie.js"></script>
        <script src="../js/utils/setKeyAction.js"></script>
        <script src="../js/utils/sort.js"></script>
        <script src="../js/utils/variables.js"></script>

        <script src="../js/utils/css_toggler.js"></script>

        <script src="../js/views/viewParams.js"></script>
        <script src="../js/views/viewSwitch.js"></script>
        <script src="../js/views/viewUtils.js"></script>
        <script src="../js/views/views.js"></script>

        <script src="../js/actions/actions.js"></script>
        <script src="../js/screen_trucks/actions_truck_list.js"></script>

        <script src="../js/map/map_utils.js"></script>

        <script src="../js/map/marker.js"></script>
        <script src="../js/map/markerRoute.js"></script>
        <script src="../js/map/markerTrucks.js"></script>
        <script src="../js/map/marker_group.js"></script>
        <script src="../js/map/marker_info_node.js"></script>
        <script src="../js/map/marker_layer.js"></script>
        <script src="../js/map/marker_manager.js"></script>
        <script src="../js/map/marker_utils.js"></script>
        <script src="../js/map/marker_icon_params.js"></script>
      
        <script src="../js/screen_trucks/truck_map.js"></script>
        <script src="../js/screen_trucks/truck_list.js"></script>
        
        <script src="../js/screen_route/route_map.js"></script>
        <script src="../js/screen_route/actions_route_mouse.js"></script>
        <script src="../js/screen_route/geofencing.js"></script>

        <script src="../js/dialog/dialog.js"></script>
        <script src="../js/screen_trucks/truck_data.js"></script>
        <script src="../js/screen_route/route_data.js"></script>
        <script src="../js/screen_orders/new_order.js"></script>
        <script src="../js/dialog/window_colors.js"></script>
        <script src="../js/dialog/window_log_in.js"></script>
        <script src="../js/dialog/window_orders_closed.js"></script>
        <script src="../js/dialog/window_truck_actions.js"></script>
        <script src="../js/components/form_field.js"></script>

        
        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
        <?php if ($gr < 3 || $gr == 100) { ?>
            <script src="../js/screen_orders/order_list.js"></script>
            <script src="../js/screen_orders/actions_order_list.js"></script>

        <?php } if ($gr < 3 || $gr == 100 || $gr == 5) { ?>
            <link rel="stylesheet" type="text/css" href="../css/0001_wymiary_sped.css"> 
            <script src="../js/views/viewParamsForw.js"></script>
            <script src="../js/actions/actions_forwarder.js"></script>
            <script src="../js/screen_trucks/truck_list_forwarder.js"></script>
            <script src="../js/screen_route/msg_list_forwarder.js"></script>
        
        <?php } else if ($gr == 3) { ?>
            <link rel="stylesheet" type="text/css" href="../css/0001_wymiary_klient.css"> 
            <script src="../js/utils/viewParamsCust.js"></script>
            <script src="../js/actions/actions_customer.js"></script>
            <script src="../js/screen_trucks/truck_list_customer.js"></script>
            
        <?php } else if ($gr == 4) { ?>
            <link rel="stylesheet" type="text/css" href="../css/0001_wymiary_przew.css"> 
            <!--<script src="../js/views/viewParamsCarr.js"></script>-->
            <script src="../js/actions/actions_carrier.js"></script>
            <script src="../js/screen_trucks/truck_list_carrier.js"></script>
            <script src="../js/screen_route/msg_list_carrier.js"></script>
        <?php } ?>


        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
        <?php if($gr!=3){ ?>
        <link rel="stylesheet" type="text/css" href="../css/0102_wiadomosci.css"> 
        <link rel="stylesheet" type="text/css" href="../css/0104_zdjecie.css"> 
        <script src="../js/screen_route/actions_msg_list.js"></script>
        <script src="../js/actions/pic_mouse_actions.js"></script>
        <script src="../js/actions/pic_actions.js"></script>
        <script src="../js/dialog/window_message.js"></script>
        <script src="../js/screen_route/msg_list.js"></script>
        <?php } ?>

        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
        <?php if($gr < 3 || $gr == 100){ ?>
        <script src="../js/dialog/window_add_user.js"></script>
        <script src="../js/dialog/window_addr_status.js"></script>
        <?php } ?>

    </head>

    <body onload="smartloc_init()">

        <div id="smartloc">

            <!-- lewa =======================================================-->
            <div id="lewa" class="lewa_glowna">

                <!-- samochody ==============================================-->
                <div id="samochody">
                    <div id="samoch_naglowki" class="naglowki">
                        <table id="samoch_nag" class="nag">
                        <tbody id="samoch_nag_body" class="nag_body">
                        <tr>
                            <td id="nag_wybierz" class="td_wybierz"></td>
                            <td id="nag_ost_odpyt" class="td_ost_odpyt" data-tx="czas_od_odpyt"></td>


                            <?php if($gr!=3){ ?>
                            <td id="nag_nr_zlec_naszego" class="td_nr_zlec_naszego" data-tx="nr_zlec_naszego"></td>
                            <?php } ?>

                            <?php if($gr < 3 || $gr == 100){ ?>
                            <td id="nag_klient" class="td_klient" data-tx="klient"></td>
                            <?php } ?>

                            <?php if($gr!=4){ ?>
                            <td id="nag_nr_zlec_klienta" class="td_nr_zlec_klienta" data-tx="nr_zlec_klienta"></td>
                            <?php } ?>

                            <?php if($gr < 3 || $gr == 100){ ?>
                            <td id="nag_przewoznik" class="td_przewoznik" data-tx="przewoznik"></td>
                            <?php } ?>

                            <?php if($gr!=3){ ?>
                            <td id="nag_kierowca" class="td_kierowca" data-tx="kierowca"></td>
                            <?php } ?>

                            <td id="nag_sam_nr_rej" class="td_sam_nr_rej" data-tx="samochod"></td>
                            <td id="nag_status" class="td_status" data-tx="status_zalad_rozlad"></td>
                            <td id="nag_czas_dojazdu" class="td_czas_dojazdu" data-tx="czas_dojazdu"></td>
                            <td id="nag_spedytorzy" class="td_spedytorzy" data-tx="spedytor"></td>

                            <?php if($gr!=3){ ?>
                            <td id="nag_nowa_wiadom" class="td_nowa_wiadom" data-tx="wiadom_nieodczyt"></td>
                            <?php } ?>

                            <td id="nag_tel_aktywny" class="td_tel_aktywny" data-tx="apk_tel_aktywna"></td>
                            <td id="nag_ostatni" class="td_ostatni"></td>
                        </tr>
                        </tbody>
                        </table>
                    </div>
                    <div id="samoch_lista" class="lista">
                        <!--<table id="samoch_lista_tab" class="lista_tab"></table>-->
                    </div>
                </div>

                <?php if($gr < 3 || $gr == 100){ ?>
                <!-- zlecenia ===============================================-->
                <div id="zlecenia" class="ukryj">
                    <div id="zlec_naglowki" class="naglowki">
                        <table id="zlec_nag" class="nag">
                        <tbody id="zlec_nag_body" class="nag_body">
                        <tr>
                            <td id="zlec_klient" class="zlec_klient" data-tx="klient"></td>
                            <td id="zlec_nr_klienta" class="zlec_nr_klienta" data-tx="nr_zlec._klienta"></td>
                            
                            <td id="zlec_term_zalad" class="zlec_term_zalad" data-tx="zalad_termin"></td>
                            <td id="zlec_zalad_kod" class="zlec_zalad_kod" data-tx="zalad_kod"></td>
                            <td id="zlec_miasto_zalad" class="zlec_miasto_zalad" data-tx="zalad_miasto"></td>
                            
                            <td id="zlec_termin_rozlad" class="zlec_termin_rozlad" data-tx="rozlad_termin"></td>
                            <td id="zlec_rozlad_kod" class="zlec_rozlad_kod" data-tx="rozlad_kod"></td>
                            <td id="zlec_miasto_rozlad" class="zlec_miasto_rozlad" data-tx="rozlad_miasto"></td>
                            
                            <td id="zlec_cena" class="zlec_cena" data-tx="cena"></td>
                            <td id="zlec_przewoz" class="zlec_przewoz" data-tx="przewoźnik"></td>
                            
                            <td id="zlec_status" class="zlec_status" data-tx="s"></td>
                            <td id="zlec_spd" class="zlec_spd" data-tx="spd."></td>
                            <td id="nag_ostatni" class="td_ostatni"></td>
                        </tr>
                        </tbody>
                        </table>
                    </div>
                    <div id="zlec_lista" class="lista">
                        <table id="zlec_lista_tab" class="lista_tab">
                            <tbody id="zlec_lista_body" class="lista_body"></tbody>
                        </table>
                    </div>
                </div>
                <?php } ?>

                <?php if($gr!=3){ ?>
                <!-- wiadom_naglowki ========================================-->
                <div id="wiadom_naglowki" class="ukryj">
                    <div id="wiadom_zlec_nasze" class="wiadom_naglow">
                        <h2 data-tx="zlecenie"></h2>
                        <h3 id="wiad_nr_zlec_naszego"></h3>
                        <?php if($gr < 3 || $gr == 100){ ?>
                        <h3 id="wiad_przewoznik"></h3>
                        <?php } ?>
                    </div>

                    <?php if($gr < 3 || $gr == 100){ ?>
                    <div id="wiadom_klient" class="wiadom_naglow">
                        <h2 data-tx="klient"></h2>
                        <h3 id="wiad_klient"></h3>
                        <h3 id="wiad_nr_zlec_klienta"></h3>
                    </div>
                    <?php } ?>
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
                <?php } ?>
            </div>

            <!-- prawa ======================================================-->
            <div id="prawa" class="prawa_glowna">

                <!-- prawa_menu =============================================-->
                <div id="prawa_menu">
                    <input id="prz_showLeftPanel" type="button" class="przyc_maly przyc_lewy ukryj" value=">">
                    <input id="prz_hideLeftPanel" type="button" class="przyc_maly przyc_lewy" value="<">
                    
                    <!--<input id="prz_zamknij" type="button" class="przyc_sredni" data-tx="zamknij" value=" ">-->
                    <input id="prz_ustawienia" type="button" class="przyc_sredni" data-tx="ustawienia" value=" ">

                    <input id="prz_fr" type="button" class="przyc_maly" data-tx="fr" value=" ">
                    <input id="prz_en" type="button" class="przyc_maly" data-tx="en" value=" ">
                    <input id="prz_pl" type="button" class="przyc_maly" data-tx="pl" value=" ">

                    <?php if($gr == 100){ ?>
                    <input id="prz_jscolor" type="button" class="przyc_sredni" value="JSColor">
                    <?php } ?>
                </div>

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="samoch_mapa"></div>

                <?php if($gr!=3){ ?>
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
                    <div id="wiad_adresy">
                        <div id="wiad_adr_zal">
                            <div class="okno_opis"><h3 data-tx="zaladunek"></h3></div>
                            <div id="wiad_zaladunek" class="okno_tekst"><h2></h2></div>
                        </div>
                        <div id="wiad_adr_rozl">
                            <div class="okno_opis"><h3 data-tx="rozladunek"></h3></div>
                            <div id="wiad_rozladunek" class="okno_tekst"><h2></h2></div>
                        </div>
                    </div>

                    <div id="wiad_liczba_odb" class="ukryj">
                        <div class="okno_tekst"><h2 data-tx="wiad_do_n_aut"></h2></div>
                        <div class="okno_tekst"><h2 id="n_samoch_wybranych"></h2></div>
                        <div class="okno_tekst"><h2 data-tx="samochodow."></h2></div>
                    </div>

                    <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                    <div id="div_wiad_tekst">
                        <textarea id="wiad_tekst" class="textarea enable_select"></textarea>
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
                        <input id="prz_dodaj_zdjecia" type="button" class="przycisk" data-tx="dodaj_zdjecie" value=" ">
                        <input id="wybor_plikow" type="file"  multiple>
                    </div>
                </div>
                <?php } ?>

            </div>

            <!-- przyciski_dol ==============================================-->
            <div id="przyciski_dol">

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="lewa_przyciski" class="pokaz">
                    <input id="prz_wiad_samochody" type="button" class="przycisk ukryj" data-tx="samochody" value=" ">
                    <input id="prz_sam_zaznacz" type="button" class="przycisk" data-tx="wszystkie" value=" ">
                    <input id="prz_sam_pozycja" type="button" class="przycisk" data-tx="sprawdz_pozycje" value=" ">
                    
                    <?php if($gr!=3){ ?>
                    <input id="prz_sam_wiadomosc" type="button" class="przycisk" data-tx="wyslij_wiadom" value=" ">
                    <?php } ?>

                    <input id="prz_sam_zlecenia" type="button" class="przycisk" data-tx="zlecenia" value=" ">

                    <?php if($gr < 3 || $gr == 100){ ?> 
                    <input id="prz_zlec_szukaj" type="button" class="przycisk ukryj" data-tx="szukaj" value=" ">
                    <input id="prz_zlec_odswiez" type="button" class="przycisk ukryj" data-tx="odswiez_zlecenia">
                    <?php } ?>

                    <input id="prz_sam_odswiez" type="button" class="przycisk" data-tx="odswiez_dane" value=" ">

                    <?php if($gr!=3){ ?>
                    <input id="prz_wiad_akcje" type="button" class="przycisk ukryj" data-tx="akcje" value=" ">
                    <input id="prz_wiad_mapa" type="button" class="przycisk ukryj" data-tx="mapa" value=" ">
                    <?php } ?>
                </div>

                <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
                <div id="prawa_przyciski">
                    <?php if ($gr != 3) { ?>
                        <input id="prz_przeslij_dalej" type="button" class="przycisk ukryj" data-tx="przeslij_dalej" value=" ">
                        <input id="prz_wiad_ok" type="button" class="przycisk ukryj" data-tx="wyslij" value=" ">
                        <input id="prz_wiad_anuluj" type="button" class="przycisk ukryj" data-tx="anuluj" value=" ">

                        <input id="prz_poprzednie" type="button" class="przyc_maly ukryj" value="<">
                        <input id="prz_powieksz" type="button" class="przyc_maly ukryj" value="+">
                        <input id="prz_zmniejsz" type="button" class="przyc_maly ukryj" value="-">
                        <input id="prz_nastepne" type="button" class="przyc_maly ukryj" value=">">
                    <?php } ?>
                </div>


            </div>

            <!-- szyba i dialogi ============================================-->
            <div id="szyba" class="ukryj">

                <!-- okno_filtr_samochodow ================================= -->
                <div id="okno_filtr_samochodow" class="okno ukryj">

                    <!-- div_filtr_lewa  - - - - - - - - - - - - - - - - - - -->
                    <div id="div_filtr_lewa">
                        <input id="prz_wszystkie" type="button" class="przycisk prz_filtr" data-tx="wszystkie"  value=" ">
                        <input id="prz_moje" type="button" class="przycisk prz_filtr" data-tx="moje" value=" ">
                        <input id="prz_niepuste" type="button" class="przycisk prz_filtr" data-tx="niepuste" value=" ">
                        <input id="prz_puste" type="button" class="przycisk prz_filtr" data-tx="puste" value=" ">
                    </div>

                    <!-- div_filtr_prawa - - - - - - - - - - - - - - - - - - -->
                    <div id="div_filtr_prawa">

                        <div class="div_filtr_kryteria">
                            <select id="combo_filtr_sam_operator_1"></select>
                            <select id="combo_filtr_sam_elementy_1"></select>
                            <input id="txt_filtr_sam_elementy_1" class="ukryj" type="text">
                            <input id="prz_text_combo_1" class="prz_regex przyc_sredni" data-tx="pole_tekst">
                        </div>

                        <div class="div_filtr_spojnik">
                            <input id="radio_filtr_sam_oraz_1" name="radio_filtr_sam_1" type="radio" class="radio_oraz" value="oraz">
                            <label for="radio_filtr_sam_oraz_1" class="label_oraz" data-tx="oraz"></label>
                            <input id="radio_filtr_sam_lub_1" name="radio_filtr_sam_1" type="radio" class="radio_lub" value="lub">
                            <label for="radio_filtr_sam_lub_1" class="label_lub"  data-tx="lub"></label>
                        </div>

                        <div class="div_filtr_kryteria">
                            <select id="combo_filtr_sam_operator_2"></select>
                            <select id="combo_filtr_sam_elementy_2"></select>
                            <input id="txt_filtr_sam_elementy_2" class="ukryj" type="text">
                            <input id="prz_text_combo_2" class="prz_regex przyc_sredni" data-tx="pole_tekst">
                        </div>

                        <div class="div_filtr_spojnik">
                            <input id="radio_filtr_sam_oraz_2" name="radio_filtr_sam_2" type="radio" class="radio_oraz" value="oraz">
                            <label for="radio_filtr_sam_oraz_2" class="label_oraz" data-tx="oraz"></label>
                            <input id="radio_filtr_sam_lub_2" name="radio_filtr_sam_2" type="radio" class="radio_lub" value="lub">
                            <label for="radio_filtr_sam_lub_2" class="label_lub"  data-tx="lub"></label>
                        </div>

                        <div class="div_filtr_kryteria">
                            <select id="combo_filtr_sam_operator_3"></select>
                            <select id="combo_filtr_sam_elementy_3"></select>
                            <input id="txt_filtr_sam_elementy_3" class="ukryj" type="text">
                            <input id="prz_text_combo_3" class="prz_regex przyc_sredni" data-tx="pole_tekst" value=" ">
                        </div>


                        <div class="div_filtr_ok">
                            <div id="div_blad_filtra"><h2 data-tx="podaj_kryt_filtra"></h2></div>
                            <input id="prz_filtr_sam_ok" type="button" class="przycisk" data-tx="ok" value=" ">
                        </div>
                    </div>

                    <!-- div_filtr_sam_dol - - - - - - - - - - - - - - - - - -->
                    <div id="div_filtr_sam_dol">
                        <input id="prz_filtr_sam_anuluj" type="button" class="przycisk" data-tx="anuluj" value=" ">
                        <input id="prz_filtr_wyczysc_wszystkie" type="button" class="przycisk" data-tx="filtr_wyczysc_wszystkie" value=" ">
                    </div>
                </div>

                <?php if ($gr < 3 || $gr == 100) { ?>
                <!--=========================================================-->
                <div id="okno_akcje_samochodu" class="okno ukryj">
                    <div id="div_akc_sam_nagl">
                        <div class="okno_opis"><h3 data-tx="przewoznik"></h3></div>
                        <div class="okno_tekst" id="akc_sam_przewoznik"><h2></h2></div>
                        <div class="okno_opis"><h3 data-tx="kierowca"></h3></div>
                        <div class="okno_tekst" id="akc_sam_kierowca"><h2></h2></div>
                        <div class="okno_opis"><h3 data-tx="zestaw"></h3></div>
                        <div class="okno_tekst" id="akc_sam_zestaw"><h2></h2></div>
                    </div>
                    <input id="prz_wyslij_zlecenie" type="button" class="przycisk prz_akcje_samoch" data-tx="wyslij_zlecenie" value=" ">
                    <input id="prz_zamknij_zlecenie" type="button" class="przycisk prz_akcje_samoch" data-tx="zamknij_zlecenie" value=" ">
                    <div class="akcje_sam_odstep"></div>
                    <input id="prz_zadzwon_kierowca" type="button" class="przycisk prz_akcje_samoch" data-tx="zadzwon_kierowca" value=" ">
                    <input id="prz_zadzwon_przewoznik" type="button" class="przycisk prz_akcje_samoch" data-tx="zadzwon_przewoznik" value=" ">
                    <div class="akcje_sam_odstep"></div>
<!--                    <input id="prz_monitoruj_start" type="button" class="przycisk prz_akcje_samoch" data-tx="monitoruj_start" value=" ">
                    <input id="prz_monitoruj_stop" type="button" class="przycisk prz_akcje_samoch" data-tx="monitoruj_stop" value=" ">-->
                    <input id="prz_sms_aktywacja" type="button" class="przycisk prz_akcje_samoch" data-tx="sms_aktywacja" value=" ">
                    <div id="div_akc_sam_anuluj">
                        <input id="prz_akc_sam_anuluj" type="button" class="przycisk" data-tx="anuluj" value=" ">
                    </div>
                </div>
                <?php } ?>

                <!-- okno_menu ==============================================-->
                <div id="okno_menu" class="okno ukryj">
                    <input id="prz_zmien_haslo" type="button" class="przyc_menu" data-tx="zmien_haslo" value=" ">

                    <?php if ($gr < 3 || $gr == 100) { ?>
                    <input id="prz_ust_kontr_aut" type="button" class="przyc_menu" data-tx="ustawienia_kontroli_aut" value=" ">
                    <input id="prz_alarmy" type="button" class="przyc_menu" data-tx="alarmy" value=" ">
                    <input id="prz_dodaj_uzytk" type="button" class="przyc_menu" data-tx="dodaj_uzytkownika" value=" ">
                    <?php } ?>

                    <input id="prz_kolory" type="button" class="przyc_menu" data-tx="kolory" value=" ">
                </div>

                <!-- okno_menu_zlec_zamkn ===================================-->
                <div id="okno_menu_zlec_zamkn" class="okno ukryj">
                    <input id="prz_zlec_w_toku" type="button" class="przyc_menu" data-tx="zlec_w_toku">
                    <input id="prz_zlec_zamkniete" type="button" class="przyc_menu" data-tx="zlec_zamkniete">
                    <input id="prz_zlec_otwarte" type="button" class="przyc_menu" data-tx="zlec_otwarte">
                </div>

                <!-- okno_kolory ============================================-->
                <div id="okno_kolory" class="okno ukryj">
                    <div id="okno_kolory_gora">                 
                        <!--<input id="prz_szary" type="button" class="przycisk" data-tx="szary" value=" ">-->
                        <!--<input id="prz_zielony" type="button" class="przycisk" data-tx="zielony" value=" ">-->
                        <!--<input id="prz_rozowy" type="button" class="przycisk" data-tx="rozowy" value=" ">-->
                        <!--<input id="prz_blekitny" type="button" class="przycisk" data-tx="blekitny" value=" ">-->
                        <div id="kolory_lista" class="lista">
                            <table id="kolory_lista_tab" class="lista_tab">
                                <tbody id="kolory_lista_body" class="lista_body"></tbody>
                            </table>
                        </div>
                    </div>
                    <div id="okno_kolory_dol">                        
                        <input id="prz_kolory_anuluj" type="button" class="przyc_sredni" data-tx="anuluj" value=" ">
                        <input id="prz_kolory_ok" type="button" class="przyc_sredni" data-tx="ok" value=" ">
                    </div>
                    <?php if ($gr == 100) { ?>
                    <div id="dev_okno_kolory">
                        <input id="dev_txt_motyw_nazwa" type="text" class="textarea">
                        <div id="dev_okno_kolory_zapisz">
                            <!--<input id="dev_prz_motyw_pokaz_nowy" type="button" class="przyc_sredni" data-tx="theme_toggle">-->
                            <input id="dev_prz_motyw_zapisz_nowy" type="button" class="przyc_sredni" data-tx="theme_save_new">
                            <input id="dev_prz_motyw_zapisz_zmiany" type="button" class="przyc_sredni" data-tx="theme_save_chng">
                            <input id="dev_prz_motyw_usun" type="button" class="przyc_sredni" data-tx="theme_delete">
                        </div>                      
                    </div>
                    <?php } ?>                  
                </div>

                <!-- okno_dodaj_uzytk =======================================-->
                <div id="okno_dodaj_uzytk" class="okno ukryj">

                    <div id="tytul_nowy_uzytk" class="okno_tytul" data-tx="dodaj_uzytk"></div>
                    <div id="tytul_zmien_haslo" class="okno_tytul" data-tx="tytul_zmien_haslo"></div>

                    <form id="form_nowy_uzytk" class="form_dane">

                        <?php if ($gr < 3 || $gr == 100) { ?>
                        <div id="div_nowy_uzytk" class="form_dane">

                            <!-- ........................................... --> 
                            <h2 data-tx="grupa" class="form_opis_pola"></h2>
                            <select id="grupa" class="pole_tekst wymagane"></select>

                            <h2 data-tx="firma" class="form_opis_pola"></h2>
                            <select id="firma" class="pole_tekst wymagane"></select>

                            <h3 class="blad_form"></h3>

                            <!-- ........................................... --> 
                            <h2 data-tx="imie" class="form_opis_pola"></h2>
                            <input id="imie" type="text" class="pole_tekst wymagane">

                            <h2 data-tx="nazwisko" class="form_opis_pola"></h2>
                            <input id="nazwisko" type="text" class="pole_tekst wymagane">

                            <h2 data-tx="mail" class="form_opis_pola"></h2>
                            <input id="mail" type="text" class="pole_tekst wymagane">

                            <h3 id="blad_email" class="blad_form"></h3>


                        </div>
                        <?php } ?>

                        <div id="div_nowy_login" class="form_dane">
                            <!-- ........................................... --> 
                            <h2 data-tx="nowy_login" class="form_opis_pola"></h2>
                            <input id="login" type="text" class="pole_tekst wymagane" form="form_logowanie form_zapomnialem">

                            <h2 data-tx="nowe_haslo" class="form_opis_pola"></h2>
                            <input id="haslo" type="password" class="pole_tekst wymagane">

                            <h2 data-tx="powtorz_haslo" class="form_opis_pola"></h2>
                            <input id="powtorz_haslo" type="password" class="pole_tekst wymagane">

                            <h3 id="blad_haslo_nowe" class="blad_form"></h3>
                        </div>

                        <h2 id="tytul_autentyk" class="sub_tytul" data-tx="tytul_autentyk"></h2>
                        
                        <?php require __DIR__ . '/../log_in/log_in_html.php'; ?>
                </div>

                <!-- oko_zlec-zamkn =========================================-->
                <div id="okno_zlec_zamkn" class="okno ukryj">

                    <div id="tytul_zlec_zamkn" class="okno_tytul" data-tx="wybierz_zlec_zamkn"></div>

                    <form id="form_zlec_zamkn" class="form_dane">

                        <!-- div_nr_zlecenia ............................... --> 
                        <?php  if ($gr != 4) { ?>
                        <div id="div_nr_zlecenia" class="form_dane krawedz_dolna">

                            <h2 id="lab_zlec_zamkn_nr" data-tx="tyt_zlec_zamkn_nr" class="sub_tytul"></h2>

                            <?php  if ($gr < 3 || $gr == 100) { ?>
                            <h2 id="zlec_zamkn_nr_nasz_lab" data-tx="nr_zlec_zamkn_naszego" class="form_opis_pola"></h2>
                            <input id="zlec_zamkn_nr_nasz" type="text" pattern="[1-2]{1}[0-9]{6}" class="pole_tekst"></select>
                            <?php } ?>
                            
                            <h2 id="zlec_zamkn_nr_klienta_lab" data-tx="nr_zlec_zamkn_klienta" class="form_opis_pola"></h2>
                            <input id="zlec_zamkn_nr_klienta" type="text" class="pole_tekst"></select>
                            
                            <h3 id="blad_zlec_zamkn_nr" class="blad_form"></h3>
                        </div>
                        <?php } ?>

                        <!-- div_zlec_zamkn_okres .......................... --> 
                        <div id="div_zlec_zamkn_okres" class="form_dane krawedz_dolna">

                            <h2 id="lab_zlecen_zamkn_okres" data-tx="tyt_zlec_zamkn_okres" class="sub_tytul"></h2>

                            <h2 id="zlec_zamkn_od_lab" data-tx="od" class="form_opis_pola"></h2>
                            <input id="zlec_zamkn_od" type="date" class="pole_tekst wymagane">

                            <h2 id="zlec_zamkn_do_lab" data-tx="do" class="form_opis_pola"></h2>
                            <input id="zlec_zamkn_do" type="date" class="pole_tekst wymagane">
                            
                            <h3 id="blad_zlec_zamkn_okres" class="blad_form"></h3>

                        </div>

                        <!-- div_zlec_zamkn_kryteria ....................... --> 
                        <div id="div_zlec_zamkn_kryteria" class="form_dane krawedz_dolna">

                            <h2 id="lab_zlec_zamkn_kryteria" data-tx="tyt_zlec_zamkn_kryteria" class="sub_tytul"></h2>

                            <?php  if ($gr < 3 || $gr == 100) { ?>
                            <h2 id="zlec_zamkn_klient_lab" data-tx="klient" class="form_opis_pola"></h2>
                            <select id="zlec_zamkn_klient" class="pole_tekst"></select>

                            <h2 id="zlec_zamkn_przewoznik_lab" data-tx="przewoznik" class="form_opis_pola"></h2>
                            <select id="zlec_zamkn_przewoznik" class="pole_tekst"></select>
                            <?php } ?>

                            <h2 id="zlec_zamkn_samochod_lab" data-tx="samochod" class="form_opis_pola"></h2>
                            <select id="zlec_zamkn_samochod" class="pole_tekst"></select>

                            <h2 id="zlec_zamkn_naczepa_lab" data-tx="naczepa" class="form_opis_pola"></h2>
                            <select id="zlec_zamkn_naczepa" class="pole_tekst"></select>

                            <?php  if ($gr !== 3) { ?>
                            <h2 id="zlec_zamkn_kierowca_lab" data-tx="kierowca" class="form_opis_pola"></h2>
                            <select id="zlec_zamkn_kierowca" class="pole_tekst"></select>
                            <?php } ?>

                            <?php  if ($gr < 3 || $gr == 100) { ?>
                            <h2 id="zlec_zamkn_spedytor_lab" data-tx="zlec_zamkn_sped" class="form_opis_pola"></h2>
                            <select id="zlec_zamkn_spedytor" class="pole_tekst"></select>
                            <?php } ?>

                            <h3 id="blad_zlec_zamkn_kryteria" class="blad_form"></h3>

                        </div>

                        <!-- div_zlec_zamkn_przyc .......................... --> 
                        <div id="div_zlec_zamkn_przyc">
                            <input id="prz_zlec_zamkn_moje" type="button" class="przycisk" data-tx="moje" value=" ">
                            <input id="prz_zlec_zamkn_ok" type="button" class="przycisk" data-tx="ok" value=" ">
                            <input id="prz_zlec_zamkn_anuluj" type="button" class="przycisk" data-tx="anuluj" value=" ">
                        </div>
                    </form>
                </div>

                <!-- okno_adres_zlec ========================================-->
                <?php if($gr < 3 || $gr == 100){ ?>
                <div id="okno_adres_zlec" class="okno ukryj">
                    <h2 id="lab_adr_zlec_kolejn" class="dialog_lab">załadunek 2</h2>
                    <h2 id="lab_adr_zlec_kontrah" class="dialog_lab">Roquette Freres SA</h2>
                    <h2 id="lab_adr_zlec_adres" class="dialog_lab">SAS DIXI-CO / 311 RUE DE LA REVOLUTION FRANCAISE / 60740 SAINT MAXIMIN</h2>
                    <input id="prz_adr_status" type="button" class="przycisk">
                    <!--<input id="prz_adr_niezrealizowany" class="ukryj" type="button" class="przycisk" data-tx="adr_niezrealizow">-->
                    <input id="prz_adr_anuluj" type="button" class="przycisk" data-tx="zamknij">
                </div>
                <?php } ?>

                <!--= okno_dialog ===========================================-->
                <div id="okno_dialog" class="okno ukryj">
                    <div id="dialog_tresc">
                        <h2 id="dialog_tekst"></h2>
                    </div>
                    <div id="dialog_przyc">
                        <input id="prz_dialog_no" type="button" class="przycisk ukryj" data-tx="nie" value=" ">
                        <input id="prz_dialog_yes" type="button" class="przycisk ukryj" data-tx="tak" value=" ">
                        <input id="prz_dialog_ok" type="button" class="przycisk" data-tx="ok" value=" ">
                    </div>
                </div>

                <!-- okno_progres ===========================================-->
                <div id="okno_progres" class="okno ukryj">
                    <div id="progres_tresc">
                        <h2 id="progres_tekst" data-tx="wczytuje"></h2>
                    </div>
                </div>

            </div>
        </div>

        <! - DEVELOPER'S TOOLS - - - - - - - - - - - - - - - - - - - - - - - -->
        <?php if($gr == 100){ ?>
        <link rel="stylesheet" type="text/css" href="../css/9000_dev_wymiary_motyw.css"> 
        <script src="../dev/js/jscolor_add_in.js"></script>
        <script src="../dev/js/jscolor_callbacks.js"></script>
        <script src="../dev/js/jscolor_DOM_elements.js"></script>
        <script src="../dev/js/jscolor_get_set.js"></script>
        <script src="../dev/js/jscolor_radio_div.js"></script>
        <script src="../dev/js/jscolor.js"></script>
        <script src="../dev/js/css_toggler_init_dev.js"></script>
        <?php } ?>
        <!-- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -->
    </body>
</html>
    