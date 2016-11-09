/* 
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

//------------------------------------------------------------------------------
var daneJSON = '{ "sam_nr_rejy_z_bazy":[' +
'{"ost_odpyt":"24584928","nr_zlec_naszego":"1600001","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Gama","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24576840","rozlad_termin":"24582330","czas_do_zal":"2347","czas_do_rozl":"4261","ost_poz_x":"41,3883588793892","ost_poz_y":"-3,83954505098773"},' +
'{"ost_odpyt":"24584314","nr_zlec_naszego":"1600002","klient":"Sofibo LP","nr_zlec_klienta":"95","przewoznik":"JTM Begier","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24581905","rozlad_termin":"24584580","czas_do_zal":"145","czas_do_rozl":"2244","ost_poz_x":"45,634165347673","ost_poz_y":"9,10140668076656"},' +
'{"ost_odpyt":"24585387","nr_zlec_naszego":"1600003","klient":"Filtron","nr_zlec_klienta":"20008203 / 59990  +59985  +59989","przewoznik":"Tryba","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"WGM4RN2","nacz_nr_rej":"SMATLAN","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24576840","rozlad_termin":"24582810","czas_do_zal":"652","czas_do_rozl":"2996","ost_poz_x":"49,8931172384212","ost_poz_y":"6,21279792757793"},' +
'{"ost_odpyt":"24584946","nr_zlec_naszego":"1600004","klient":"Sofibo LP","nr_zlec_klienta":"96","przewoznik":"Begier","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24585830","rozlad_termin":"24592815","czas_do_zal":"2851","czas_do_rozl":"3956","ost_poz_x":"52,2882404532923","ost_poz_y":"15,9184167217518"},' +
'{"ost_odpyt":"24585540","nr_zlec_naszego":"1600005","klient":"Sofibo LP","nr_zlec_klienta":"98","przewoznik":"Begier","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24586225","rozlad_termin":"24593200","czas_do_zal":"1976","czas_do_rozl":"4190","ost_poz_x":"50,1564984142411","ost_poz_y":"18,3482889740587"},' +
'{"ost_odpyt":"24584229","nr_zlec_naszego":"1600006","klient":"magetralux","nr_zlec_klienta":"569 766.","przewoznik":"Trans-Speed SP","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"z","zalad_termin":"24573600","rozlad_termin":"24577293","czas_do_zal":"1689","czas_do_rozl":"4334","ost_poz_x":"48,6041117873533","ost_poz_y":"9,27403053119042"},' +
'{"ost_odpyt":"24585389","nr_zlec_naszego":"1600007","klient":"SGGL","nr_zlec_klienta":"6041 3869.","przewoznik":"Kuznia sp","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"true","status":"r","zalad_termin":"24577585","rozlad_termin":"24583085","czas_do_zal":"2035","czas_do_rozl":"3704","ost_poz_x":"51,7261467044859","ost_poz_y":"14,6515133849812"},' +
'{"ost_odpyt":"24584638","nr_zlec_naszego":"1600008","klient":"SGGL","nr_zlec_klienta":"6041 2752.","przewoznik":"epo","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24580980","rozlad_termin":"24584580","czas_do_zal":"2082","czas_do_rozl":"2472","ost_poz_x":"40,1239127555688","ost_poz_y":"-4,53931232993075"},' +
'{"ost_odpyt":"24585088","nr_zlec_naszego":"1600009","klient":"Sofibo LP","nr_zlec_klienta":"86","przewoznik":"Majda","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24586000","rozlad_termin":"24592320","czas_do_zal":"2200","czas_do_rozl":"4432","ost_poz_x":"41,1471506024858","ost_poz_y":"-5,24410152488446"},' +
'{"ost_odpyt":"24584433","nr_zlec_naszego":"1600010","klient":"Filtron","nr_zlec_klienta":"20008204 / 60206  +60209","przewoznik":"Stanuch","kierowca":"Elwira Buzdygan","sam_nr_rej":"PP0412E","nacz_nr_rej":"MATEUSZ","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24577585","rozlad_termin":"24583345","czas_do_zal":"2701","czas_do_rozl":"5210","ost_poz_x":"52,4185804644142","ost_poz_y":"18,2735455201964"},' +
'{"ost_odpyt":"24584673","nr_zlec_naszego":"1600011","klient":"Forest","nr_zlec_klienta":"GRPE 0020170","przewoznik":"Pawłowski","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24575730","rozlad_termin":"24580890","czas_do_zal":"2587","czas_do_rozl":"4338","ost_poz_x":"49,9399211677339","ost_poz_y":"21,5544520052009"},' +
'{"ost_odpyt":"24584180","nr_zlec_naszego":"1600012","klient":"Euro-Solution","nr_zlec_klienta":"4280309","przewoznik":"MAMIMA","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"DW3C284","nacz_nr_rej":" PWA60SJ","spedytorzy":"KB MD","nowa_wiadom":"true","tel_aktywny":"true","status":"z","zalad_termin":"24576480","rozlad_termin":"24581370","czas_do_zal":"2656","czas_do_rozl":"3821","ost_poz_x":"52,0634959434474","ost_poz_y":"9,50009480888325"},' +
'{"ost_odpyt":"24584539","nr_zlec_naszego":"1600013","klient":"DSV 76","nr_zlec_klienta":"30361","przewoznik":"Mazur","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AP MD","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24575130","rozlad_termin":"24581205","czas_do_zal":"1899","czas_do_rozl":"3089","ost_poz_x":"50,0782149899602","ost_poz_y":"11,9899074041245"},' +
'{"ost_odpyt":"24584176","nr_zlec_naszego":"1600014","klient":"SGGL","nr_zlec_klienta":"6041 2763.","przewoznik":"epo","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24575460","rozlad_termin":"24579930","czas_do_zal":"679","czas_do_rozl":"1402","ost_poz_x":"50,7577634860123","ost_poz_y":"13,7135548142926"},' +
'{"ost_odpyt":"24584173","nr_zlec_naszego":"1600015","klient":"SGGL","nr_zlec_klienta":"6041 2755.","przewoznik":"Ryng","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24577050","rozlad_termin":"24582000","czas_do_zal":"572","czas_do_rozl":"2233","ost_poz_x":"39,4650425937648","ost_poz_y":"-4,4536762214702"},' +
'{"ost_odpyt":"24584595","nr_zlec_naszego":"1600016","klient":"Forest","nr_zlec_klienta":"GRPE 0020182.","przewoznik":"Trans-Mix","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24581370","rozlad_termin":"24581680","czas_do_zal":"2112","czas_do_rozl":"3172","ost_poz_x":"51,6544750084502","ost_poz_y":"17,1717595963839"},' +
'{"ost_odpyt":"24585249","nr_zlec_naszego":"1600017","klient":"SGGL","nr_zlec_klienta":"6040 9537.","przewoznik":"Ryng","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24576840","rozlad_termin":"24579450","czas_do_zal":"1700","czas_do_rozl":"2031","ost_poz_x":"52,8514746329582","ost_poz_y":"12,3657214911612"},' +
'{"ost_odpyt":"24584551","nr_zlec_naszego":"1600018","klient":"Arctic SA","nr_zlec_klienta":"166 026.","przewoznik":"Bring","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24577190","rozlad_termin":"24582000","czas_do_zal":"770","czas_do_rozl":"1618","ost_poz_x":"51,7426414781945","ost_poz_y":"16,6477811008259"},' +
'{"ost_odpyt":"24584228","nr_zlec_naszego":"1600019","klient":"Arctic SA","nr_zlec_klienta":"166027","przewoznik":"Kietlinski","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24575885","rozlad_termin":"24581160","czas_do_zal":"1099","czas_do_rozl":"3068","ost_poz_x":"48,7574778198344","ost_poz_y":"3,14204371207592"},' +
'{"ost_odpyt":"24584795","nr_zlec_naszego":"1600020","klient":"Arctic SA","nr_zlec_klienta":"166 029,.","przewoznik":"Astar","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24576900","rozlad_termin":"24583440","czas_do_zal":"2797","czas_do_rozl":"4171","ost_poz_x":"51,8654580450841","ost_poz_y":"13,6959231619676"},' +
'{"ost_odpyt":"24584245","nr_zlec_naszego":"1600021","klient":"Chevalier","nr_zlec_klienta":"","przewoznik":"MAMIMA","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AP MD","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24572715","rozlad_termin":"24574800","czas_do_zal":"1200","czas_do_rozl":"1386","ost_poz_x":"46,1548266913166","ost_poz_y":"10,6140520339387"},' +
'{"ost_odpyt":"24584290","nr_zlec_naszego":"1600022","klient":"Cemet","nr_zlec_klienta":"151 6898.","przewoznik":"Rafcon","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"PNT 48834","nacz_nr_rej":"DPL 4P23 ROBERT","spedytorzy":"AP AP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24573615","rozlad_termin":"24575595","czas_do_zal":"1474","czas_do_rozl":"2138","ost_poz_x":"51,0000798337322","ost_poz_y":"13,0114829400117"},' +
'{"ost_odpyt":"24585445","nr_zlec_naszego":"1600023","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Ar-Pol","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24574413","rozlad_termin":"24581905","czas_do_zal":"1505","czas_do_rozl":"4104","ost_poz_x":"49,8923957125781","ost_poz_y":"16,1217763710172"},' +
'{"ost_odpyt":"24585084","nr_zlec_naszego":"1600024","klient":"magetralux","nr_zlec_klienta":"im Auftrag von Soluziona SPRL.","przewoznik":"G-Trans","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24573780","rozlad_termin":"24577380","czas_do_zal":"971","czas_do_rozl":"1932","ost_poz_x":"39,8927948428048","ost_poz_y":"-4,72606955336073"},' +
'{"ost_odpyt":"24584919","nr_zlec_naszego":"1600025","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Kuznia sp","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24574800","rozlad_termin":"24581160","czas_do_zal":"1040","czas_do_rozl":"2924","ost_poz_x":"51,1553762551243","ost_poz_y":"5,93024035150923"},' +
'{"ost_odpyt":"24584934","nr_zlec_naszego":"1600026","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie MaGETRA.","przewoznik":"Łukaszewska","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24577190","rozlad_termin":"24581490","czas_do_zal":"2589","czas_do_rozl":"4453","ost_poz_x":"42,7735278627896","ost_poz_y":"-8,19251353579685"},' +
'{"ost_odpyt":"24585030","nr_zlec_naszego":"1600027","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24577380","rozlad_termin":"24581645","czas_do_zal":"2726","czas_do_rozl":"3871","ost_poz_x":"46,2305175050578","ost_poz_y":"10,1917553596413"},' +
'{"ost_odpyt":"24585435","nr_zlec_naszego":"1600028","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Łukaszewska","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24577293","rozlad_termin":"24580800","czas_do_zal":"299","czas_do_rozl":"565","ost_poz_x":"49,2570371897814","ost_poz_y":"5,26914060391682"},' +
'{"ost_odpyt":"24585379","nr_zlec_naszego":"1600029","klient":"Filtron","nr_zlec_klienta":"20008216 / 60001  +60603  +60739","przewoznik":"Bardziński","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"FG8277A","nacz_nr_rej":"","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24577080","rozlad_termin":"24582255","czas_do_zal":"2130","czas_do_rozl":"3169","ost_poz_x":"52,4593933272705","ost_poz_y":"10,3002333118386"},' +
'{"ost_odpyt":"24585481","nr_zlec_naszego":"1600030","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pucek Bis","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"true","status":"r","zalad_termin":"24575610","rozlad_termin":"24581400","czas_do_zal":"251","czas_do_rozl":"1999","ost_poz_x":"47,7232299093562","ost_poz_y":"1,84940467911381"},' +
'{"ost_odpyt":"24584526","nr_zlec_naszego":"1600031","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pucek Bis","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24577170","rozlad_termin":"24582420","czas_do_zal":"2509","czas_do_rozl":"3584","ost_poz_x":"46,9277801773899","ost_poz_y":"4,81413897690497"},' +
'{"ost_odpyt":"24584401","nr_zlec_naszego":"1600032","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Ar-Pol","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24575940","rozlad_termin":"24581613","czas_do_zal":"1910","czas_do_rozl":"3343","ost_poz_x":"46,9838519508194","ost_poz_y":"8,56791548600447"},' +
'{"ost_odpyt":"24584517","nr_zlec_naszego":"1600033","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Ar-Pol","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24576900","rozlad_termin":"24582660","czas_do_zal":"1391","czas_do_rozl":"1887","ost_poz_x":"50,1111617475802","ost_poz_y":"11,2584481143484"},' +
'{"ost_odpyt":"24584832","nr_zlec_naszego":"1600034","klient":"ROQUETTE","nr_zlec_klienta":"RUDNICCY CRU38X1","przewoznik":"Stanuch","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"SZYMON","nacz_nr_rej":"","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24575445","rozlad_termin":"24581370","czas_do_zal":"1451","czas_do_rozl":"1825","ost_poz_x":"52,6487458419342","ost_poz_y":"16,9034661393631"},' +
'{"ost_odpyt":"24584759","nr_zlec_naszego":"1600035","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pieronek","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24576885","rozlad_termin":"24582810","czas_do_zal":"1725","czas_do_rozl":"3705","ost_poz_x":"51,5678691565381","ost_poz_y":"16,6180500794656"},' +
'{"ost_odpyt":"24584735","nr_zlec_naszego":"1600036","klient":"Sofibo LP","nr_zlec_klienta":"128","przewoznik":"Transer","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"false","tel_aktywny":"true","status":"p","zalad_termin":"24591285","rozlad_termin":"24594330","czas_do_zal":"816","czas_do_rozl":"1619","ost_poz_x":"47,732262114271","ost_poz_y":"6,46096915337444"},' +
'{"ost_odpyt":"24585590","nr_zlec_naszego":"1600037","klient":"ROQUETTE","nr_zlec_klienta":"RUDNICCY CYV26X1","przewoznik":"Trans-Mix","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"DB7737E","nacz_nr_rej":" DB2347P","spedytorzy":"KB MD","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24576975","rozlad_termin":"24581205","czas_do_zal":"2356","czas_do_rozl":"3646","ost_poz_x":"49,2315747451341","ost_poz_y":"6,46440088753901"},' +
'{"ost_odpyt":"24584310","nr_zlec_naszego":"1600038","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pieronek","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24575610","rozlad_termin":"24582950","czas_do_zal":"2428","czas_do_rozl":"3923","ost_poz_x":"52,4981935911205","ost_poz_y":"20,6806666802918"},' +
'{"ost_odpyt":"24584559","nr_zlec_naszego":"1600039","klient":"Sofibo LP","nr_zlec_klienta":"134","przewoznik":"Chrobak","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24591375","rozlad_termin":"24593940","czas_do_zal":"837","czas_do_rozl":"2092","ost_poz_x":"52,4987041645909","ost_poz_y":"17,8709327253115"},' +
'{"ost_odpyt":"24584192","nr_zlec_naszego":"1600040","klient":"Sofibo LP","nr_zlec_klienta":"126","przewoznik":"Chrobak","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"true","tel_aktywny":"true","status":"p","zalad_termin":"24591435","rozlad_termin":"24594960","czas_do_zal":"2786","czas_do_rozl":"5551","ost_poz_x":"51,175726163019","ost_poz_y":"12,1835247941948"},' +
'{"ost_odpyt":"24584930","nr_zlec_naszego":"1600041","klient":"Sofibo LP","nr_zlec_klienta":"129","przewoznik":"Chrobak","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24591300","rozlad_termin":"24594165","czas_do_zal":"871","czas_do_rozl":"962","ost_poz_x":"42,2278997730348","ost_poz_y":"-7,62432964696677"},' +
'{"ost_odpyt":"24584409","nr_zlec_naszego":"1600042","klient":"Sofibo LP","nr_zlec_klienta":"113","przewoznik":"Chrobak","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24591693","rozlad_termin":"24594865","czas_do_zal":"216","czas_do_rozl":"1392","ost_poz_x":"50,1943310961125","ost_poz_y":"9,7540765701116"},' +
'{"ost_odpyt":"24584769","nr_zlec_naszego":"1600043","klient":"Sofibo LP","nr_zlec_klienta":"110","przewoznik":"Chrobak","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24593165","rozlad_termin":"24595890","czas_do_zal":"1493","czas_do_rozl":"1878","ost_poz_x":"50,9756423513519","ost_poz_y":"6,52616656060911"},' +
'{"ost_odpyt":"24584722","nr_zlec_naszego":"1600044","klient":"Sofibo LP","nr_zlec_klienta":"114","przewoznik":"Chrobak","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24592890","rozlad_termin":"24595770","czas_do_zal":"2529","czas_do_rozl":"2958","ost_poz_x":"42,5622018702793","ost_poz_y":"-3,32935934933395"},' +
'{"ost_odpyt":"24585337","nr_zlec_naszego":"1600045","klient":"Roquette","nr_zlec_klienta":"RUDNICCY CX277C1 +CX275A1 + CX274Z1","przewoznik":"Stanuch","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"PP8742F","nacz_nr_rej":"PCT20R5","spedytorzy":"KB MD","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24577585","rozlad_termin":"24583500","czas_do_zal":"1391","czas_do_rozl":"4042","ost_poz_x":"41,4658534218807","ost_poz_y":"-6,68551123259395"},' +
'{"ost_odpyt":"24584220","nr_zlec_naszego":"1600046","klient":"SGGL","nr_zlec_klienta":"6041 1679.","przewoznik":"Stanuch","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP MD","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24577740","rozlad_termin":"24582330","czas_do_zal":"1923","czas_do_rozl":"3806","ost_poz_x":"51,2623774585302","ost_poz_y":"14,48479141473"},' +
'{"ost_odpyt":"24584223","nr_zlec_naszego":"1600047","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Aczer","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24576145","rozlad_termin":"24582840","czas_do_zal":"1908","czas_do_rozl":"3083","ost_poz_x":"42,7419574235333","ost_poz_y":"-3,97671114708368"},' +
'{"ost_odpyt":"24584646","nr_zlec_naszego":"1600048","klient":"Arctic SA","nr_zlec_klienta":"166028","przewoznik":"Meble sosnowe","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24575730","rozlad_termin":"24583053","czas_do_zal":"2753","czas_do_rozl":"5230","ost_poz_x":"45,8900889543961","ost_poz_y":"6,76866348999301"},' +
'{"ost_odpyt":"24584822","nr_zlec_naszego":"1600049","klient":"Forest","nr_zlec_klienta":"grpe 0020189.","przewoznik":"Rafcon","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24576495","rozlad_termin":"24583500","czas_do_zal":"460","czas_do_rozl":"877","ost_poz_x":"46,0649928016449","ost_poz_y":"6,5745622918841"},' +
'{"ost_odpyt":"24585344","nr_zlec_naszego":"1600050","klient":"ROQUETTE","nr_zlec_klienta":"RUDNICCY CWF43T1","przewoznik":"Stalex","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"PO5H765","nacz_nr_rej":"KBRNA88","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"true","status":"r","zalad_termin":"24576840","rozlad_termin":"24582660","czas_do_zal":"1996","czas_do_rozl":"2161","ost_poz_x":"50,3211032126585","ost_poz_y":"13,3270436733756"},' +
'{"ost_odpyt":"24584636","nr_zlec_naszego":"1600051","klient":"magetralux","nr_zlec_klienta":"NMC 565927 + 570756.","przewoznik":"Sped-Trans","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"z","zalad_termin":"24577360","rozlad_termin":"24582600","czas_do_zal":"2368","czas_do_rozl":"4611","ost_poz_x":"37,9916173246462","ost_poz_y":"-4,92811640677523"},' +
'{"ost_odpyt":"24585386","nr_zlec_naszego":"1600052","klient":"KOLANKO","nr_zlec_klienta":"","przewoznik":"Editrans","kierowca":"Elwira Buzdygan","sam_nr_rej":"PO8E993","nacz_nr_rej":"","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24577380","rozlad_termin":"24582795","czas_do_zal":"1610","czas_do_rozl":"4099","ost_poz_x":"37,8993075031461","ost_poz_y":"-7,53497762233538"},' +
'{"ost_odpyt":"24585107","nr_zlec_naszego":"1600053","klient":"EM2S 18","nr_zlec_klienta":"37 66.","przewoznik":"Bring","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"PO 9S212","nacz_nr_rej":"PO 3Y155","spedytorzy":"AP MD","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24575040","rozlad_termin":"24576975","czas_do_zal":"1162","czas_do_rozl":"2516","ost_poz_x":"51,7301635681084","ost_poz_y":"14,9535546938713"},' +
'{"ost_odpyt":"24585549","nr_zlec_naszego":"1600054","klient":"Roquette","nr_zlec_klienta":"LESTREM: CYX52T1+CYX36Y1, LORGIES: CYX49P1","przewoznik":"Logimax","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"WR1950L","nacz_nr_rej":"WR2121P","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24576480","rozlad_termin":"24581205","czas_do_zal":"2783","czas_do_rozl":"5450","ost_poz_x":"46,3004821423424","ost_poz_y":"2,75134458767378"},' +
'{"ost_odpyt":"24584817","nr_zlec_naszego":"1600055","klient":"Forest","nr_zlec_klienta":"grpe 0020217.","przewoznik":"Ostry","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24577680","rozlad_termin":"24583345","czas_do_zal":"1198","czas_do_rozl":"1652","ost_poz_x":"50,8206380364567","ost_poz_y":"12,8269086740934"},' +
'{"ost_odpyt":"24584199","nr_zlec_naszego":"1600056","klient":"ROQUETTE","nr_zlec_klienta":"RUDNICCY CYX61E1","przewoznik":"Euro-Pegaz","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"WGM3XF7","nacz_nr_rej":"WE796AK","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24576975","rozlad_termin":"24581680","czas_do_zal":"979","czas_do_rozl":"1679","ost_poz_x":"51,1892821225527","ost_poz_y":"11,8785636019312"},' +
'{"ost_odpyt":"24584660","nr_zlec_naszego":"1600057","klient":"magetralux","nr_zlec_klienta":"105 9337.","przewoznik":"Szymon","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24577190","rozlad_termin":"24581905","czas_do_zal":"801","czas_do_rozl":"1965","ost_poz_x":"39,5042762898225","ost_poz_y":"-2,85964326238695"},' +
'{"ost_odpyt":"24584257","nr_zlec_naszego":"1600058","klient":"ROQUETTE","nr_zlec_klienta":"Santes: CYY98K1 + CYY94E1 + CYY90A1, LESTREM: CYY97J1 + CYY95G1","przewoznik":"Krosta","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"DSWFM99","nacz_nr_rej":"DSWYJ99","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"true","status":"r","zalad_termin":"24576495","rozlad_termin":"24582240","czas_do_zal":"726","czas_do_rozl":"1688","ost_poz_x":"51,1357850139961","ost_poz_y":"18,4547475041305"},' +
'{"ost_odpyt":"24584533","nr_zlec_naszego":"1600059","klient":"Flying","nr_zlec_klienta":"załad. 48189/ rozład. L9322 ","przewoznik":"Magpol Magdziak","kierowca":"Krowa Zenon","sam_nr_rej":"ELA20C3","nacz_nr_rej":"EBECS33","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24576570","rozlad_termin":"24582240","czas_do_zal":"1197","czas_do_rozl":"1399","ost_poz_x":"42,6545112855598","ost_poz_y":"-3,77385391207823"},' +
'{"ost_odpyt":"24585597","nr_zlec_naszego":"1600060","klient":"Flying","nr_zlec_klienta":"załad. 48252/ rozład. LL60106","przewoznik":"AXO","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24576570","rozlad_termin":"24580800","czas_do_zal":"1419","czas_do_rozl":"2860","ost_poz_x":"51,2625548342013","ost_poz_y":"21,7936256395449"},' +
'{"ost_odpyt":"24585238","nr_zlec_naszego":"1600061","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Łukaszewska","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24576480","rozlad_termin":"24582840","czas_do_zal":"997","czas_do_rozl":"1382","ost_poz_x":"47,196111072401","ost_poz_y":"9,32847817239675"},' +
'{"ost_odpyt":"24584990","nr_zlec_naszego":"1600062","klient":"Flying","nr_zlec_klienta":"załad. 48258/ rozład. LL13494","przewoznik":"AXO","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24577325","rozlad_termin":"24581645","czas_do_zal":"1614","czas_do_rozl":"3082","ost_poz_x":"37,851118460501","ost_poz_y":"-6,22132745005331"},' +
'{"ost_odpyt":"24584674","nr_zlec_naszego":"1600063","klient":"Flying","nr_zlec_klienta":"załad. 48190/ rozład. L9328","przewoznik":"Euro-Bruk","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"WR9292R","nacz_nr_rej":" WR1033P","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24580980","rozlad_termin":"24585675","czas_do_zal":"1706","czas_do_rozl":"3539","ost_poz_x":"48,1150756314232","ost_poz_y":"8,5063434959961"},' +
'{"ost_odpyt":"24584214","nr_zlec_naszego":"1600064","klient":"Roquette","nr_zlec_klienta":"RUDNICCY CX278D1","przewoznik":"HD","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"PZ 121FX","nacz_nr_rej":"PZ543FS","spedytorzy":"KB MD","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24576660","rozlad_termin":"24584370","czas_do_zal":"2460","czas_do_rozl":"4720","ost_poz_x":"39,3007636665698","ost_poz_y":"-6,60134123626247"},' +
'{"ost_odpyt":"24585166","nr_zlec_naszego":"1600065","klient":"Flying","nr_zlec_klienta":"załad. 48252/ rozład. LL60106","przewoznik":"Amorek","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24576495","rozlad_termin":"24581370","czas_do_zal":"2439","czas_do_rozl":"3628","ost_poz_x":"40,2763295610174","ost_poz_y":"-5,98946595697698"},' +
'{"ost_odpyt":"24585481","nr_zlec_naszego":"1600066","klient":"Flying","nr_zlec_klienta":"załad. 48258/ rozład. LL13494","przewoznik":"Amorek","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24577293","rozlad_termin":"24581490","czas_do_zal":"1660","czas_do_rozl":"2063","ost_poz_x":"48,7967278083771","ost_poz_y":"3,03848385091889"},' +
'{"ost_odpyt":"24585560","nr_zlec_naszego":"1600067","klient":"DHL 45","nr_zlec_klienta":"nr zał 116J9DLJ3","przewoznik":"Tryba","kierowca":"Elwira Buzdygan","sam_nr_rej":"WGM 00623","nacz_nr_rej":"","spedytorzy":"AP MD","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24575055","rozlad_termin":"24576975","czas_do_zal":"1310","czas_do_rozl":"2650","ost_poz_x":"42,4543301169337","ost_poz_y":"-5,55433508657383"},' +
'{"ost_odpyt":"24584486","nr_zlec_naszego":"1600068","klient":"Flying","nr_zlec_klienta":"załad. 48229 / rozład.L 9329","przewoznik":"Magpol Magdziak","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24581510","rozlad_termin":"24585720","czas_do_zal":"558","czas_do_rozl":"2133","ost_poz_x":"51,6479865952522","ost_poz_y":"14,7936322791753"},' +
'{"ost_odpyt":"24584443","nr_zlec_naszego":"1600069","klient":"magetralux","nr_zlec_klienta":"452687 1609.","przewoznik":"Tryba","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP MD","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24577740","rozlad_termin":"24581490","czas_do_zal":"2395","czas_do_rozl":"3257","ost_poz_x":"48,3198033740667","ost_poz_y":"2,85621072841047"},' +
'{"ost_odpyt":"24585121","nr_zlec_naszego":"1600070","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24582000","rozlad_termin":"24584100","czas_do_zal":"1936","czas_do_rozl":"2874","ost_poz_x":"48,0006595053478","ost_poz_y":"4,05286229300326"},' +
'{"ost_odpyt":"24585160","nr_zlec_naszego":"1600071","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24581645","rozlad_termin":"24584493","czas_do_zal":"1570","czas_do_rozl":"4275","ost_poz_x":"51,4690302876708","ost_poz_y":"12,0289704627151"},' +
'{"ost_odpyt":"24585114","nr_zlec_naszego":"1600072","klient":"sggl","nr_zlec_klienta":"6040 3045.","przewoznik":"Kuznia sp","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"z","zalad_termin":"24584370","rozlad_termin":"24586740","czas_do_zal":"723","czas_do_rozl":"2601","ost_poz_x":"51,9554527131894","ost_poz_y":"12,5402963937777"},' +
'{"ost_odpyt":"24585336","nr_zlec_naszego":"1600073","klient":"SGGL","nr_zlec_klienta":"6041 2763.","przewoznik":"epo","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24583770","rozlad_termin":"24587440","czas_do_zal":"1247","czas_do_rozl":"3291","ost_poz_x":"49,6128385566222","ost_poz_y":"2,44056648606902"},' +
'{"ost_odpyt":"24585542","nr_zlec_naszego":"1600074","klient":"sggl","nr_zlec_klienta":"6040 1477.","przewoznik":"Jarko","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24585690","rozlad_termin":"24591780","czas_do_zal":"1407","czas_do_rozl":"3521","ost_poz_x":"51,3756380365893","ost_poz_y":"19,6444451728486"},' +
'{"ost_odpyt":"24584741","nr_zlec_naszego":"1600075","klient":"Sofibo LP","nr_zlec_klienta":"83","przewoznik":"Duo","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"true","tel_aktywny":"true","status":"z","zalad_termin":"24584880","rozlad_termin":"24587820","czas_do_zal":"789","czas_do_rozl":"2554","ost_poz_x":"52,793865479453","ost_poz_y":"21,2953372807109"},' +
'{"ost_odpyt":"24585138","nr_zlec_naszego":"1600076","klient":"ROQUETTE","nr_zlec_klienta":"RUDNICCY CWF45X1","przewoznik":"epo","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"ST4460G","nacz_nr_rej":"SK875AJ","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24580800","rozlad_termin":"24583680","czas_do_zal":"1055","czas_do_rozl":"2618","ost_poz_x":"52,8666047766508","ost_poz_y":"7,19523951074713"},' +
'{"ost_odpyt":"24584739","nr_zlec_naszego":"1600077","klient":"magetralux","nr_zlec_klienta":"452687 1609.","przewoznik":"Emko","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24577585","rozlad_termin":"24581645","czas_do_zal":"2666","czas_do_rozl":"3934","ost_poz_x":"50,9152983922203","ost_poz_y":"12,2080825532299"},' +
'{"ost_odpyt":"24585169","nr_zlec_naszego":"1600078","klient":"Filtron","nr_zlec_klienta":"20008250 / 60272  +60509  +60637  +60703  +60993","przewoznik":"Kaprys","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"PO760VJ","nacz_nr_rej":"","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24581295","rozlad_termin":"24584100","czas_do_zal":"1141","czas_do_rozl":"4006","ost_poz_x":"46,6184640986714","ost_poz_y":"8,94631719726206"},' +
'{"ost_odpyt":"24585229","nr_zlec_naszego":"1600079","klient":"Filtron","nr_zlec_klienta":"20008251 / 59769","przewoznik":"Editrans","kierowca":"Elwira Buzdygan","sam_nr_rej":"PCT55501","nacz_nr_rej":"RADEK","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24581680","rozlad_termin":"24583860","czas_do_zal":"306","czas_do_rozl":"2535","ost_poz_x":"49,6957414777838","ost_poz_y":"15,9804291329812"},' +
'{"ost_odpyt":"24585225","nr_zlec_naszego":"1600080","klient":"Filtron","nr_zlec_klienta":"20008270 / 60995  +61002","przewoznik":"Editrans","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"PCT53455","nacz_nr_rej":"RYSZARD","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24583085","rozlad_termin":"24585540","czas_do_zal":"1597","czas_do_rozl":"2354","ost_poz_x":"40,6503489590925","ost_poz_y":"-4,7730357075669"},' +
'{"ost_odpyt":"24585218","nr_zlec_naszego":"1600081","klient":"Sofibo LP","nr_zlec_klienta":"82","przewoznik":"Chrobak","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24584250","rozlad_termin":"24586560","czas_do_zal":"1532","czas_do_rozl":"1982","ost_poz_x":"51,7215910973774","ost_poz_y":"11,4760194760074"},' +
'{"ost_odpyt":"24585324","nr_zlec_naszego":"1600082","klient":"Roquette","nr_zlec_klienta":"F-80: CX128G1 + CX127E1 ,  SANTES: CX124B1","przewoznik":"Ryng","kierowca":"Elwira Buzdygan","sam_nr_rej":"DWR50684","nacz_nr_rej":"EWI 9PK8","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582060","rozlad_termin":"24584085","czas_do_zal":"2080","czas_do_rozl":"3980","ost_poz_x":"38,1737816852959","ost_poz_y":"-5,86049454520892"},' +
'{"ost_odpyt":"24585091","nr_zlec_naszego":"1600083","klient":"magetralux","nr_zlec_klienta":"1063889","przewoznik":"Wedzikowski SP","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24581700","rozlad_termin":"24583860","czas_do_zal":"2083","czas_do_rozl":"2118","ost_poz_x":"50,9991887562641","ost_poz_y":"14,4163613647917"},' +
'{"ost_odpyt":"24584258","nr_zlec_naszego":"1600084","klient":"ROQUETTE","nr_zlec_klienta":"ARQUES: CYY04L1, LESTREM: CYY02J1","przewoznik":"Ryng","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"DWR82312 ","nacz_nr_rej":"EWI84P7","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"true","status":"z","zalad_termin":"24582060","rozlad_termin":"24584390","czas_do_zal":"2390","czas_do_rozl":"3103","ost_poz_x":"50,3391245235961","ost_poz_y":"18,2261657447472"},' +
'{"ost_odpyt":"24584513","nr_zlec_naszego":"1600085","klient":"Filtron","nr_zlec_klienta":"20008272 / 61015  +60090  +61103  +60494. Nr rozładunku: Cowley- 053934AS, Desford- 797680.","przewoznik":"Henzel","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24583053","rozlad_termin":"24587270","czas_do_zal":"1111","czas_do_rozl":"3055","ost_poz_x":"46,7266174657946","ost_poz_y":"3,3099067476987"},' +
'{"ost_odpyt":"24584553","nr_zlec_naszego":"1600086","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Emko","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"true","status":"r","zalad_termin":"24577293","rozlad_termin":"24583085","czas_do_zal":"2292","czas_do_rozl":"3621","ost_poz_x":"50,7866821854023","ost_poz_y":"13,04153085659"},' +
'{"ost_odpyt":"24585561","nr_zlec_naszego":"1600087","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Rafcon","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24581220","rozlad_termin":"24585210","czas_do_zal":"962","czas_do_rozl":"1883","ost_poz_x":"48,272808392824","ost_poz_y":"8,79822365667717"},' +
'{"ost_odpyt":"24585051","nr_zlec_naszego":"1600088","klient":"magetralux","nr_zlec_klienta":"Auftrag Kutno Polen / order Karin Brancart.","przewoznik":"Wedzikowski SP","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24581400","rozlad_termin":"24583770","czas_do_zal":"2126","czas_do_rozl":"2341","ost_poz_x":"51,8871615981665","ost_poz_y":"17,1316431848673"},' +
'{"ost_odpyt":"24584740","nr_zlec_naszego":"1600089","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24583500","rozlad_termin":"24586965","czas_do_zal":"1218","czas_do_rozl":"1571","ost_poz_x":"48,8011637060712","ost_poz_y":"7,32092415734313"},' +
'{"ost_odpyt":"24585233","nr_zlec_naszego":"1600090","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24582645","rozlad_termin":"24586980","czas_do_zal":"221","czas_do_rozl":"1467","ost_poz_x":"39,4600774694421","ost_poz_y":"-6,20611152472445"},' +
'{"ost_odpyt":"24584285","nr_zlec_naszego":"1600091","klient":"magetralux","nr_zlec_klienta":"1034657/47.","przewoznik":"Kaja","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24584235","rozlad_termin":"24586560","czas_do_zal":"1311","czas_do_rozl":"4012","ost_poz_x":"51,0924036357967","ost_poz_y":"7,03107641197657"},' +
'{"ost_odpyt":"24584902","nr_zlec_naszego":"1600092","klient":"Forest","nr_zlec_klienta":"GRPE 0020221.","przewoznik":"Pawłowski","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24581680","rozlad_termin":"24586000","czas_do_zal":"2741","czas_do_rozl":"4151","ost_poz_x":"50,1717481373332","ost_poz_y":"15,2453398664507"},' +
'{"ost_odpyt":"24584249","nr_zlec_naszego":"1600093","klient":"magetralux","nr_zlec_klienta":"653","przewoznik":"Marko-Trans","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24582660","rozlad_termin":"24585300","czas_do_zal":"143","czas_do_rozl":"2630","ost_poz_x":"51,2571957301528","ost_poz_y":"8,34247074352518"},' +
'{"ost_odpyt":"24584452","nr_zlec_naszego":"1600094","klient":"ROQUETTE","nr_zlec_klienta":"ARQUES: CYY04L1, LESTREM: CYY02J1","przewoznik":"Bart-Trans","kierowca":"Krowa Zenon","sam_nr_rej":"PSZ37979","nacz_nr_rej":"PSZPV55","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24583053","rozlad_termin":"24584560","czas_do_zal":"2459","czas_do_rozl":"4788","ost_poz_x":"49,8239890472243","ost_poz_y":"10,825321112269"},' +
'{"ost_odpyt":"24584856","nr_zlec_naszego":"1600095","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Kuznia sp","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24581295","rozlad_termin":"24584390","czas_do_zal":"193","czas_do_rozl":"513","ost_poz_x":"50,110316005018","ost_poz_y":"14,035616874748"},' +
'{"ost_odpyt":"24584757","nr_zlec_naszego":"1600096","klient":"Forest","nr_zlec_klienta":"grpe 0020270.","przewoznik":"Pawłowski","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24583440","rozlad_termin":"24585933","czas_do_zal":"452","czas_do_rozl":"2687","ost_poz_x":"42,6193389207786","ost_poz_y":"-5,05331626638377"},' +
'{"ost_odpyt":"24585362","nr_zlec_naszego":"1600097","klient":"ROQUETTE","nr_zlec_klienta":"RUDNICCY CZM70N1","przewoznik":"Tryba","kierowca":"Bykowski Bronisław","sam_nr_rej":"WGM00623  ","nacz_nr_rej":"WGM9YV9","spedytorzy":"KB MD","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24581370","rozlad_termin":"24584940","czas_do_zal":"1295","czas_do_rozl":"2054","ost_poz_x":"37,4098926852876","ost_poz_y":"-4,51198056997825"},' +
'{"ost_odpyt":"24585238","nr_zlec_naszego":"1600098","klient":"Forest","nr_zlec_klienta":"GRPE 0020196.","przewoznik":"Bring","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"true","status":"r","zalad_termin":"24582840","rozlad_termin":"24585540","czas_do_zal":"1097","czas_do_rozl":"2444","ost_poz_x":"51,1115094067369","ost_poz_y":"6,4764237153714"},' +
'{"ost_odpyt":"24585582","nr_zlec_naszego":"1600099","klient":"Forest","nr_zlec_klienta":"GRPE 0020324","przewoznik":"Trans-Mix","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24583120","rozlad_termin":"24585540","czas_do_zal":"387","czas_do_rozl":"2813","ost_poz_x":"43,3794500235202","ost_poz_y":"-7,01135276308935"},' +
'{"ost_odpyt":"24584636","nr_zlec_naszego":"1600100","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pucek Bis","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24583053","rozlad_termin":"24586000","czas_do_zal":"2600","czas_do_rozl":"4361","ost_poz_x":"50,4207615967772","ost_poz_y":"17,6334993214469"},' +
'{"ost_odpyt":"24585170","nr_zlec_naszego":"1600101","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582330","rozlad_termin":"24585675","czas_do_zal":"959","czas_do_rozl":"2539","ost_poz_x":"49,8389141386888","ost_poz_y":"10,3146660132135"},' +
'{"ost_odpyt":"24585044","nr_zlec_naszego":"1600102","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24582735","rozlad_termin":"24587820","czas_do_zal":"48","czas_do_rozl":"1099","ost_poz_x":"50,2765395201019","ost_poz_y":"3,64690498928722"},' +
'{"ost_odpyt":"24584653","nr_zlec_naszego":"1600103","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"true","status":"r","zalad_termin":"24583085","rozlad_termin":"24585135","czas_do_zal":"307","czas_do_rozl":"1342","ost_poz_x":"41,4488895259109","ost_poz_y":"-4,48624244737301"},' +
'{"ost_odpyt":"24585442","nr_zlec_naszego":"1600104","klient":"Arctic SA","nr_zlec_klienta":"166 138.","przewoznik":"Stanuch","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24581205","rozlad_termin":"24585525","czas_do_zal":"2024","czas_do_rozl":"3904","ost_poz_x":"52,4817604799757","ost_poz_y":"13,6248122843068"},' +
'{"ost_odpyt":"24585102","nr_zlec_naszego":"1600105","klient":"Arctic SA","nr_zlec_klienta":"166 140.","przewoznik":"Stanuch","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24581205","rozlad_termin":"24585615","czas_do_zal":"352","czas_do_rozl":"867","ost_poz_x":"38,9006147759212","ost_poz_y":"-7,69090142918146"},' +
'{"ost_odpyt":"24584665","nr_zlec_naszego":"1600106","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"true","status":"r","zalad_termin":"24583440","rozlad_termin":"24586000","czas_do_zal":"1274","czas_do_rozl":"3627","ost_poz_x":"51,7729524049914","ost_poz_y":"14,6519508396217"},' +
'{"ost_odpyt":"24585232","nr_zlec_naszego":"1600107","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pucek Bis","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582795","rozlad_termin":"24586020","czas_do_zal":"1846","czas_do_rozl":"3352","ost_poz_x":"49,3876476114931","ost_poz_y":"3,55220780196383"},' +
'{"ost_odpyt":"24585419","nr_zlec_naszego":"1600108","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Ceglecki","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582950","rozlad_termin":"24585810","czas_do_zal":"286","czas_do_rozl":"1365","ost_poz_x":"51,6326915113317","ost_poz_y":"21,4010728856309"},' +
'{"ost_odpyt":"24585275","nr_zlec_naszego":"1600109","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pucek Bis","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582795","rozlad_termin":"24585830","czas_do_zal":"2385","czas_do_rozl":"4568","ost_poz_x":"39,8412477504373","ost_poz_y":"-7,93464562012559"},' +
'{"ost_odpyt":"24585581","nr_zlec_naszego":"1600110","klient":"Filtron","nr_zlec_klienta":"załadunek 20008342 / 60775 . Nr rozładunku 20432","przewoznik":"Henzel","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"true","status":"p","zalad_termin":"24584280","rozlad_termin":"24591060","czas_do_zal":"1593","czas_do_rozl":"2340","ost_poz_x":"52,3302709826958","ost_poz_y":"8,18305956409742"},' +
'{"ost_odpyt":"24584540","nr_zlec_naszego":"1600111","klient":"Arctic SA","nr_zlec_klienta":"166 142.","przewoznik":"MAMIMA","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24582840","rozlad_termin":"24587373","czas_do_zal":"408","czas_do_rozl":"505","ost_poz_x":"44,9285312099211","ost_poz_y":"8,6593620520071"},' +
'{"ost_odpyt":"24585538","nr_zlec_naszego":"1600112","klient":"Arctic SA","nr_zlec_klienta":"166 163.","przewoznik":"Bring","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24583440","rozlad_termin":"24585690","czas_do_zal":"538","czas_do_rozl":"2228","ost_poz_x":"40,9973225051416","ost_poz_y":"-2,50051646024632"},' +
'{"ost_odpyt":"24585048","nr_zlec_naszego":"1600113","klient":"magetralux","nr_zlec_klienta":"A16035954   Biemar Bois Belgien – Kunden n° 209446 CF216096970.","przewoznik":"Van Cargo","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24580815","rozlad_termin":"24584250","czas_do_zal":"934","czas_do_rozl":"1230","ost_poz_x":"47,4434691645484","ost_poz_y":"2,51028223556669"},' +
'{"ost_odpyt":"24584740","nr_zlec_naszego":"1600114","klient":"Ecorail","nr_zlec_klienta":"Camion nr: 73","przewoznik":"Telman","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582645","rozlad_termin":"24585525","czas_do_zal":"432","czas_do_rozl":"2866","ost_poz_x":"50,7974404774644","ost_poz_y":"10,7843377232622"},' +
'{"ost_odpyt":"24584761","nr_zlec_naszego":"1600115","klient":"Roquette","nr_zlec_klienta":"RUDNICCY CRI72Z1","przewoznik":"Bart-Trans","kierowca":"Krowa Zenon","sam_nr_rej":"PSZ53773","nacz_nr_rej":"PSZPL37","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582600","rozlad_termin":"24584370","czas_do_zal":"1798","czas_do_rozl":"3399","ost_poz_x":"40,7025800847643","ost_poz_y":"-7,31561901025625"},' +
'{"ost_odpyt":"24584550","nr_zlec_naszego":"1600116","klient":"Arctic SA","nr_zlec_klienta":"166 246.","przewoznik":"Stanuch","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24582255","rozlad_termin":"24585690","czas_do_zal":"182","czas_do_rozl":"1305","ost_poz_x":"50,5218079728555","ost_poz_y":"8,10819022635324"},' +
'{"ost_odpyt":"24584622","nr_zlec_naszego":"1600117","klient":"magetralux","nr_zlec_klienta":"1064570","przewoznik":"Rafcon","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582930","rozlad_termin":"24585480","czas_do_zal":"1480","czas_do_rozl":"3907","ost_poz_x":"38,0089082609988","ost_poz_y":"-6,62591856415594"},' +
'{"ost_odpyt":"24584836","nr_zlec_naszego":"1600118","klient":"ROQUETTE","nr_zlec_klienta":"RUDNICCY CZR83N1","przewoznik":"Bart-Trans","kierowca":"Elwira Buzdygan","sam_nr_rej":"PSZ53150","nacz_nr_rej":"PSZPV50","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24583120","rozlad_termin":"24585135","czas_do_zal":"1190","czas_do_rozl":"3152","ost_poz_x":"49,3313646771936","ost_poz_y":"5,88489384539779"},' +
'{"ost_odpyt":"24584366","nr_zlec_naszego":"1600119","klient":"Roquette","nr_zlec_klienta":"RUDNICCY CYU23K1","przewoznik":"Ryng","kierowca":"Elwira Buzdygan","sam_nr_rej":"WGM6LC2","nacz_nr_rej":" EWI8PA7","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"true","status":"r","zalad_termin":"24583120","rozlad_termin":"24585210","czas_do_zal":"2024","czas_do_rozl":"3319","ost_poz_x":"42,827740084806","ost_poz_y":"-5,99759828704736"},' +
'{"ost_odpyt":"24585406","nr_zlec_naszego":"1600120","klient":"SGGL","nr_zlec_klienta":"6041 2755.","przewoznik":"Ryng","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24585540","rozlad_termin":"24588600","czas_do_zal":"1459","czas_do_rozl":"2064","ost_poz_x":"52,4542023065598","ost_poz_y":"13,3719438299172"},' +
'{"ost_odpyt":"24584830","nr_zlec_naszego":"1600121","klient":"sggl","nr_zlec_klienta":"6040 5215.","przewoznik":"Kuznia sp","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"true","status":"p","zalad_termin":"24594255","rozlad_termin":"24596655","czas_do_zal":"1326","czas_do_rozl":"1508","ost_poz_x":"45,9434173388379","ost_poz_y":"4,09234033626884"},' +
'{"ost_odpyt":"24584801","nr_zlec_naszego":"1600122","klient":"sggl","nr_zlec_klienta":"6040 9487.","przewoznik":"Kuznia sp","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24595890","rozlad_termin":"24601530","czas_do_zal":"1014","czas_do_rozl":"2832","ost_poz_x":"47,2460225140754","ost_poz_y":"10,6435434320125"},' +
'{"ost_odpyt":"24585266","nr_zlec_naszego":"1600123","klient":"magetralux","nr_zlec_klienta":"4526873921","przewoznik":"Cel-Trans","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24583140","rozlad_termin":"24586020","czas_do_zal":"699","czas_do_rozl":"3408","ost_poz_x":"45,6827554641155","ost_poz_y":"7,78251538057514"},' +
'{"ost_odpyt":"24585545","nr_zlec_naszego":"1600124","klient":"sggl","nr_zlec_klienta":"6040 9504.","przewoznik":"Stalex","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24597240","rozlad_termin":"24603110","czas_do_zal":"683","czas_do_rozl":"2805","ost_poz_x":"41,5975187018529","ost_poz_y":"-7,72811841853224"},' +
'{"ost_odpyt":"24584635","nr_zlec_naszego":"1600125","klient":"ROQUETTE","nr_zlec_klienta":"RUDNICCY CUQ14L1","przewoznik":"Logimax","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"WR9778T","nacz_nr_rej":"WR0682P","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24584370","rozlad_termin":"24586380","czas_do_zal":"2431","czas_do_rozl":"4205","ost_poz_x":"39,0712342091343","ost_poz_y":"-5,4359485264052"},' +
'{"ost_odpyt":"24584370","nr_zlec_naszego":"1600126","klient":"Roquette","nr_zlec_klienta":"RUDNICCY CX280G1","przewoznik":"Editrans","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"PCT50233 ","nacz_nr_rej":"PO878YU ","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24583770","rozlad_termin":"24585525","czas_do_zal":"2323","czas_do_rozl":"4415","ost_poz_x":"40,7183021705375","ost_poz_y":"-7,92694238477564"},' +
'{"ost_odpyt":"24585116","nr_zlec_naszego":"1600127","klient":"Magetralux","nr_zlec_klienta":"FRA-POFRA16-1137.","przewoznik":"Kuznia sp","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24583770","rozlad_termin":"24587460","czas_do_zal":"964","czas_do_rozl":"2566","ost_poz_x":"41,8683904022451","ost_poz_y":"-7,58297298060562"},' +
'{"ost_odpyt":"24584285","nr_zlec_naszego":"1600128","klient":"Magetralux","nr_zlec_klienta":"FRA-POFRA16-1138.","przewoznik":"Kuznia sp","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24585675","rozlad_termin":"24591985","czas_do_zal":"724","czas_do_rozl":"1210","ost_poz_x":"50,9927686622693","ost_poz_y":"12,9294819889112"},' +
'{"ost_odpyt":"24585091","nr_zlec_naszego":"1600129","klient":"Roquette","nr_zlec_klienta":"RUDNICCY CX283K1","przewoznik":"Stanuch","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"PP0412E","nacz_nr_rej":" PP0860E","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"true","status":"z","zalad_termin":"24584250","rozlad_termin":"24587130","czas_do_zal":"2730","czas_do_rozl":"5025","ost_poz_x":"47,9565585926771","ost_poz_y":"4,7499715349794"},' +
'{"ost_odpyt":"24584804","nr_zlec_naszego":"1600130","klient":"magetralux","nr_zlec_klienta":"106 4642.","przewoznik":"Wedzikowski SP","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"z","zalad_termin":"24583860","rozlad_termin":"24587760","czas_do_zal":"1347","czas_do_rozl":"3002","ost_poz_x":"48,7986808047503","ost_poz_y":"3,98412980171047"},' +
'{"ost_odpyt":"24584301","nr_zlec_naszego":"1600131","klient":"Arctic SA","nr_zlec_klienta":"166 161.","przewoznik":"CEDE","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24582240","rozlad_termin":"24587115","czas_do_zal":"57","czas_do_rozl":"2688","ost_poz_x":"52,8645411796522","ost_poz_y":"7,19057832672351"},' +
'{"ost_odpyt":"24585188","nr_zlec_naszego":"1600132","klient":"METIMPEX","nr_zlec_klienta":"wg tabelki","przewoznik":"Darex","kierowca":"Krowa Zenon","sam_nr_rej":"SK429FW","nacz_nr_rej":"SK790FW","spedytorzy":"MP MP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24584525","rozlad_termin":"24586920","czas_do_zal":"1689","czas_do_rozl":"2158","ost_poz_x":"46,7829634118276","ost_poz_y":"3,28311435504742"},' +
'{"ost_odpyt":"24584639","nr_zlec_naszego":"1600133","klient":"Arctic SA","nr_zlec_klienta":"166 162.","przewoznik":"Tryba","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24582840","rozlad_termin":"24587055","czas_do_zal":"1682","czas_do_rozl":"2390","ost_poz_x":"50,5581794002126","ost_poz_y":"10,4313738407823"},' +
'{"ost_odpyt":"24584812","nr_zlec_naszego":"1600134","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24583770","rozlad_termin":"24587665","czas_do_zal":"914","czas_do_rozl":"2167","ost_poz_x":"48,5959449709049","ost_poz_y":"8,63391449900329"},' +
'{"ost_odpyt":"24585497","nr_zlec_naszego":"1600135","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"z","zalad_termin":"24584580","rozlad_termin":"24587373","czas_do_zal":"1913","czas_do_rozl":"3382","ost_poz_x":"42,7497007298036","ost_poz_y":"-7,52433920177612"},' +
'{"ost_odpyt":"24585540","nr_zlec_naszego":"1600136","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Marko-Trans","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"r","zalad_termin":"24582255","rozlad_termin":"24585615","czas_do_zal":"2522","czas_do_rozl":"4160","ost_poz_x":"47,8311865871288","ost_poz_y":"4,59631807922383"},' +
'{"ost_odpyt":"24584999","nr_zlec_naszego":"1600137","klient":"As-Pol","nr_zlec_klienta":"","przewoznik":"Mazur","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AP AP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582735","rozlad_termin":"24584235","czas_do_zal":"267","czas_do_rozl":"647","ost_poz_x":"50,654683419196","ost_poz_y":"19,4524591993029"},' +
'{"ost_odpyt":"24584322","nr_zlec_naszego":"1600138","klient":"magetralux","nr_zlec_klienta":"Auftrag Skechers Herstal  -  customer store 27650-0001 + 27650-0002.","przewoznik":"Marko-Trans","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24585830","rozlad_termin":"24593165","czas_do_zal":"2693","czas_do_rozl":"5022","ost_poz_x":"49,7498603061618","ost_poz_y":"5,32961871384831"},' +
'{"ost_odpyt":"24585179","nr_zlec_naszego":"1600139","klient":"Seifert PL","nr_zlec_klienta":"","przewoznik":"Rafcon","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AP AP","nowa_wiadom":"false","tel_aktywny":"false","status":"r","zalad_termin":"24582810","rozlad_termin":"24584560","czas_do_zal":"1694","czas_do_rozl":"3715","ost_poz_x":"50,8911720334503","ost_poz_y":"10,6884630657354"},' +
'{"ost_odpyt":"24585096","nr_zlec_naszego":"1600140","klient":"Forest","nr_zlec_klienta":"GRPE 0020317.","przewoznik":"Mazur","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24584785","rozlad_termin":"24591240","czas_do_zal":"74","czas_do_rozl":"1050","ost_poz_x":"52,2881715840379","ost_poz_y":"16,6524103627597"},' +
'{"ost_odpyt":"24585294","nr_zlec_naszego":"1600141","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"p","zalad_termin":"24585810","rozlad_termin":"24590880","czas_do_zal":"1970","czas_do_rozl":"2127","ost_poz_x":"47,7811716804118","ost_poz_y":"5,55137597778512"},' +
'{"ost_odpyt":"24584905","nr_zlec_naszego":"1600142","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pieronek","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24584235","rozlad_termin":"24591375","czas_do_zal":"348","czas_do_rozl":"2477","ost_poz_x":"50,5942139771412","ost_poz_y":"8,47973768278162"},' +
'{"ost_odpyt":"24584492","nr_zlec_naszego":"1600143","klient":"Flanders","nr_zlec_klienta":"11622181","przewoznik":"Trans-Mix","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"DB 58954","nacz_nr_rej":"A. PROSIENIUK","spedytorzy":"AP MD","nowa_wiadom":"true","tel_aktywny":"false","status":"r","zalad_termin":"24584525","rozlad_termin":"24585965","czas_do_zal":"691","czas_do_rozl":"2428","ost_poz_x":"52,6347826278737","ost_poz_y":"5,79768412178917"},' +
'{"ost_odpyt":"24584183","nr_zlec_naszego":"1600144","klient":"SGGL","nr_zlec_klienta":"6041 6017.","przewoznik":"epo","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24591375","rozlad_termin":"24593760","czas_do_zal":"1268","czas_do_rozl":"4051","ost_poz_x":"40,0258112634589","ost_poz_y":"-3,96628670001951"},' +
'{"ost_odpyt":"24584667","nr_zlec_naszego":"1600145","klient":"Magetra EUPEN","nr_zlec_klienta":"8399","przewoznik":"Poltrans sp","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24585300","rozlad_termin":"24587820","czas_do_zal":"1112","czas_do_rozl":"2857","ost_poz_x":"52,6973927238136","ost_poz_y":"10,2907593357089"},' +
'{"ost_odpyt":"24585057","nr_zlec_naszego":"1600146","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Marko-Trans","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24585690","rozlad_termin":"24590895","czas_do_zal":"1104","czas_do_rozl":"3674","ost_poz_x":"50,6726914705407","ost_poz_y":"13,1670199325109"},' +
'{"ost_odpyt":"24584481","nr_zlec_naszego":"1600147","klient":"sggl","nr_zlec_klienta":"6040 1477.","przewoznik":"Kuznia sp","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24586020","rozlad_termin":"24587460","czas_do_zal":"73","czas_do_rozl":"715","ost_poz_x":"41,961572459501","ost_poz_y":"-5,90629363792127"},' +
'{"ost_odpyt":"24584984","nr_zlec_naszego":"1600148","klient":"sggl","nr_zlec_klienta":"6040 1479.","przewoznik":"Jarko","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"p","zalad_termin":"24595770","rozlad_termin":"24602160","czas_do_zal":"1738","czas_do_rozl":"2599","ost_poz_x":"38,0304311166417","ost_poz_y":"-6,64663219686037"},' +
'{"ost_odpyt":"24585419","nr_zlec_naszego":"1600149","klient":"magetralux","nr_zlec_klienta":"NMC 572905.","przewoznik":"Jarko","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"z","zalad_termin":"24586000","rozlad_termin":"24591450","czas_do_zal":"905","czas_do_rozl":"1670","ost_poz_x":"47,3952377808271","ost_poz_y":"3,83114077998294"},' +
'{"ost_odpyt":"24584869","nr_zlec_naszego":"1600150","klient":"Filtron","nr_zlec_klienta":"20008388 / 61547. Nr rozładunku 17845.","przewoznik":"Henzel","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24585480","rozlad_termin":"24592890","czas_do_zal":"964","czas_do_rozl":"2906","ost_poz_x":"39,7446771537736","ost_poz_y":"-2,88880023138567"},' +
'{"ost_odpyt":"24584292","nr_zlec_naszego":"1600151","klient":"Filtron","nr_zlec_klienta":"20008389 / 62041  +62044","przewoznik":"Editrans","kierowca":"Elwira Buzdygan","sam_nr_rej":"PCT50233","nacz_nr_rej":"KRZYSZTOF","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24586740","rozlad_termin":"24592335","czas_do_zal":"622","czas_do_rozl":"1339","ost_poz_x":"40,0754482945407","ost_poz_y":"-5,32096039851475"},' +
'{"ost_odpyt":"24585556","nr_zlec_naszego":"1600152","klient":"magetralux","nr_zlec_klienta":"Order Trendy Foods Petit Rechain Belgium.","przewoznik":"Rab","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"p","zalad_termin":"24586740","rozlad_termin":"24591450","czas_do_zal":"1873","czas_do_rozl":"2719","ost_poz_x":"52,2510519473881","ost_poz_y":"19,5500972408933"},' +
'{"ost_odpyt":"24584458","nr_zlec_naszego":"1600153","klient":"Filtron","nr_zlec_klienta":"20008388 / 61547. Nr rozładunku 17845.","przewoznik":"Editrans","kierowca":"Krowa Zenon","sam_nr_rej":"PCT50233","nacz_nr_rej":"","spedytorzy":"MP MP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24587250","rozlad_termin":"24592890","czas_do_zal":"1044","czas_do_rozl":"3596","ost_poz_x":"50,5169110507862","ost_poz_y":"14,9958531559684"},' +
'{"ost_odpyt":"24585376","nr_zlec_naszego":"1600154","klient":"Sofibo LP","nr_zlec_klienta":"207","przewoznik":"Majda","kierowca":"Elwira Buzdygan","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"AA AA","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24591590","rozlad_termin":"24595695","czas_do_zal":"1339","czas_do_rozl":"3156","ost_poz_x":"50,3362612476725","ost_poz_y":"6,55205489746257"},' +
'{"ost_odpyt":"24585570","nr_zlec_naszego":"1600155","klient":"KOLANKO","nr_zlec_klienta":"","przewoznik":"Editrans","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"PO8E993","nacz_nr_rej":"","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"true","status":"p","zalad_termin":"24592140","rozlad_termin":"24594360","czas_do_zal":"2730","czas_do_rozl":"3075","ost_poz_x":"46,0365693490861","ost_poz_y":"9,59949613906007"},' +
'{"ost_odpyt":"24584970","nr_zlec_naszego":"1600156","klient":"SGGL","nr_zlec_klienta":"6041 6010.","przewoznik":"Zasada-Trans","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24592140","rozlad_termin":"24594573","czas_do_zal":"2294","czas_do_rozl":"3497","ost_poz_x":"40,477437272203","ost_poz_y":"-4,79596889544017"},' +
'{"ost_odpyt":"24584695","nr_zlec_naszego":"1600157","klient":"SGGL","nr_zlec_klienta":"6041 6010.","przewoznik":"Ryng","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"true","status":"p","zalad_termin":"24592080","rozlad_termin":"24594165","czas_do_zal":"1494","czas_do_rozl":"2764","ost_poz_x":"37,8207950022492","ost_poz_y":"-3,92888423733804"},' +
'{"ost_odpyt":"24585145","nr_zlec_naszego":"1600158","klient":"Roquette","nr_zlec_klienta":"RUDNICCY CZ403A1","przewoznik":"Tryba","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"WGM4RN2","nacz_nr_rej":" PP6181G","spedytorzy":"KB KB","nowa_wiadom":"false","tel_aktywny":"false","status":"z","zalad_termin":"24585690","rozlad_termin":"24591570","czas_do_zal":"69","czas_do_rozl":"837","ost_poz_x":"37,7656263770193","ost_poz_y":"-5,62471746758491"},' +
'{"ost_odpyt":"24584447","nr_zlec_naszego":"1600159","klient":"Roquette","nr_zlec_klienta":"ZAŁAD I ROZŁAD. UZUPEŁNIĘ","przewoznik":"Pol-All-Max","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"true","status":"p","zalad_termin":"24590880","rozlad_termin":"24594605","czas_do_zal":"1272","czas_do_rozl":"2848","ost_poz_x":"51,0106844630715","ost_poz_y":"17,4917653892478"},' +
'{"ost_odpyt":"24584359","nr_zlec_naszego":"1600160","klient":"Filtron","nr_zlec_klienta":"20008389 / 62041  +62044","przewoznik":"Stanuch","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"PP0412E","nacz_nr_rej":"MATEUSZ","spedytorzy":"MP MP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24586965","rozlad_termin":"24594470","czas_do_zal":"2475","czas_do_rozl":"3938","ost_poz_x":"50,8197629996487","ost_poz_y":"17,7540745775804"},' +
'{"ost_odpyt":"24584355","nr_zlec_naszego":"1600161","klient":"Arctic SA","nr_zlec_klienta":"166 309.","przewoznik":"Meble sosnowe","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24587055","rozlad_termin":"24593940","czas_do_zal":"2093","czas_do_rozl":"2230","ost_poz_x":"38,1157143516991","ost_poz_y":"-6,28095470047539"},' +
'{"ost_odpyt":"24585371","nr_zlec_naszego":"1600162","klient":"Arctic SA","nr_zlec_klienta":"166 330.","przewoznik":"Meble sosnowe","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24587130","rozlad_termin":"24592500","czas_do_zal":"2554","czas_do_rozl":"3837","ost_poz_x":"41,2371613454198","ost_poz_y":"-6,21099125110408"},' +
'{"ost_odpyt":"24585313","nr_zlec_naszego":"1600163","klient":"Arctic SA","nr_zlec_klienta":"166 335.","przewoznik":"Meble sosnowe","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24586560","rozlad_termin":"24594470","czas_do_zal":"1632","czas_do_rozl":"4043","ost_poz_x":"46,9184146296456","ost_poz_y":"8,99279697155143"},' +
'{"ost_odpyt":"24585500","nr_zlec_naszego":"1600164","klient":"Arctic SA","nr_zlec_klienta":"166 310.","przewoznik":"Meble sosnowe","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"true","status":"p","zalad_termin":"24586740","rozlad_termin":"24594120","czas_do_zal":"656","czas_do_rozl":"3503","ost_poz_x":"40,4611863902646","ost_poz_y":"-4,32332410624203"},' +
'{"ost_odpyt":"24584566","nr_zlec_naszego":"1600165","klient":"Arctic SA","nr_zlec_klienta":"166 333.","przewoznik":"Bąkowski","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24587115","rozlad_termin":"24593520","czas_do_zal":"2140","czas_do_rozl":"4695","ost_poz_x":"49,9200588319473","ost_poz_y":"9,32972371253557"},' +
'{"ost_odpyt":"24585540","nr_zlec_naszego":"1600166","klient":"Arctic SA","nr_zlec_klienta":"166 311.","przewoznik":"Simple","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24587440","rozlad_termin":"24591375","czas_do_zal":"1928","czas_do_rozl":"2570","ost_poz_x":"51,9574710775972","ost_poz_y":"6,73610476538376"},' +
'{"ost_odpyt":"24584432","nr_zlec_naszego":"1600167","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pieronek","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"true","status":"z","zalad_termin":"24585720","rozlad_termin":"24592875","czas_do_zal":"256","czas_do_rozl":"375","ost_poz_x":"38,7277356224789","ost_poz_y":"-8,04478571312684"},' +
'{"ost_odpyt":"24584734","nr_zlec_naszego":"1600168","klient":"Arctic SA","nr_zlec_klienta":"166 331.","przewoznik":"Simple","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24587270","rozlad_termin":"24592920","czas_do_zal":"360","czas_do_rozl":"2077","ost_poz_x":"52,907681769334","ost_poz_y":"10,8243485084048"},' +
'{"ost_odpyt":"24584377","nr_zlec_naszego":"1600169","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Pieronek","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24587130","rozlad_termin":"24591375","czas_do_zal":"234","czas_do_rozl":"2473","ost_poz_x":"51,8226907075098","ost_poz_y":"16,957452933261"},' +
'{"ost_odpyt":"24584494","nr_zlec_naszego":"1600170","klient":"Arctic SA","nr_zlec_klienta":"166 334.","przewoznik":"Lahn","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"MD MD","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24588000","rozlad_termin":"24593425","czas_do_zal":"81","czas_do_rozl":"2160","ost_poz_x":"50,562781164018","ost_poz_y":"20,2848190140165"},' +
'{"ost_odpyt":"24584540","nr_zlec_naszego":"1600171","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24585300","rozlad_termin":"24592875","czas_do_zal":"2383","czas_do_rozl":"4192","ost_poz_x":"50,7078018303913","ost_poz_y":"3,77862715986148"},' +
'{"ost_odpyt":"24584175","nr_zlec_naszego":"1600172","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Marko-Trans","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24585690","rozlad_termin":"24591480","czas_do_zal":"1636","czas_do_rozl":"3204","ost_poz_x":"37,173576963458","ost_poz_y":"-4,4349355002565"},' +
'{"ost_odpyt":"24585497","nr_zlec_naszego":"1600173","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Marko-Trans","kierowca":"Krowa Zenon","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24587130","rozlad_termin":"24593425","czas_do_zal":"2062","czas_do_rozl":"2461","ost_poz_x":"50,0975427890797","ost_poz_y":"9,39435076741087"},' +
'{"ost_odpyt":"24585240","nr_zlec_naszego":"1600174","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Wedzikowski SP","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24586920","rozlad_termin":"24592875","czas_do_zal":"1911","czas_do_rozl":"2309","ost_poz_x":"50,8487041495859","ost_poz_y":"16,4357620292869"},' +
'{"ost_odpyt":"24585259","nr_zlec_naszego":"1600175","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Łukaszewska","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24587130","rozlad_termin":"24592890","czas_do_zal":"1611","czas_do_rozl":"2390","ost_poz_x":"46,0392325442907","ost_poz_y":"1,97965920905544"},' +
'{"ost_odpyt":"24585542","nr_zlec_naszego":"1600176","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Łukaszewska","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24587130","rozlad_termin":"24592890","czas_do_zal":"1306","czas_do_rozl":"2601","ost_poz_x":"41,4271676290533","ost_poz_y":"-4,60403201197068"},' +
'{"ost_odpyt":"24585532","nr_zlec_naszego":"1600177","klient":"Flying","nr_zlec_klienta":"załad. 48376/ nr rozładunku uzupełnię","przewoznik":"Fama","kierowca":"Elwira Buzdygan","sam_nr_rej":" PK8469E","nacz_nr_rej":"","spedytorzy":"KB KB","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24587460","rozlad_termin":"24592410","czas_do_zal":"924","czas_do_rozl":"2691","ost_poz_x":"47,331186364319","ost_poz_y":"10,683943229982"},' +
'{"ost_odpyt":"24585114","nr_zlec_naszego":"1600178","klient":"magetralux","nr_zlec_klienta":"452687 5022.","przewoznik":"Wedzikowski SP","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24586965","rozlad_termin":"24591060","czas_do_zal":"2166","czas_do_rozl":"4971","ost_poz_x":"50,5645567710858","ost_poz_y":"8,80224318360055"},' +
'{"ost_odpyt":"24585299","nr_zlec_naszego":"1600179","klient":"Arctic SA","nr_zlec_klienta":"452687 5022.","przewoznik":"Lahn","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24586650","rozlad_termin":"24590895","czas_do_zal":"2696","czas_do_rozl":"3728","ost_poz_x":"51,7861325178725","ost_poz_y":"9,2651147337312"},' +
'{"ost_odpyt":"24584824","nr_zlec_naszego":"1600180","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Lahn","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24588420","rozlad_termin":"24594120","czas_do_zal":"134","czas_do_rozl":"740","ost_poz_x":"50,744546911316","ost_poz_y":"19,8331785710174"},' +
'{"ost_odpyt":"24584196","nr_zlec_naszego":"1600181","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Lahn","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24590700","rozlad_termin":"24591590","czas_do_zal":"2830","czas_do_rozl":"3228","ost_poz_x":"42,2518252551557","ost_poz_y":"-3,56359015541849"},' +
'{"ost_odpyt":"24585003","nr_zlec_naszego":"1600182","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Fama","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"WW65983","nacz_nr_rej":"XC5007","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24594165","rozlad_termin":"24596730","czas_do_zal":"802","czas_do_rozl":"1957","ost_poz_x":"47,2705552939531","ost_poz_y":"4,61908214183011"},' +
'{"ost_odpyt":"24585012","nr_zlec_naszego":"1600183","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Fama","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"WRU0099","nacz_nr_rej":"AAAMYSIO","spedytorzy":"DP DP","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24602065","rozlad_termin":"24608850","czas_do_zal":"2315","czas_do_rozl":"3095","ost_poz_x":"49,4159922254163","ost_poz_y":"5,95283519616633"},' +
'{"ost_odpyt":"24584873","nr_zlec_naszego":"1600184","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Lahn","kierowca":"Krowa Zenon","sam_nr_rej":"BRDA6666","nacz_nr_rej":"GUCIEK18","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24586920","rozlad_termin":"24593580","czas_do_zal":"1389","czas_do_rozl":"2666","ost_poz_x":"50,8710867961101","ost_poz_y":"9,791077271803"},' +
'{"ost_odpyt":"24584758","nr_zlec_naszego":"1600185","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Stanuch","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"GDA1818","nacz_nr_rej":"WEW3333A","spedytorzy":"DP DP","nowa_wiadom":"true","tel_aktywny":"false","status":"p","zalad_termin":"24608715","rozlad_termin":"24612495","czas_do_zal":"193","czas_do_rozl":"1468","ost_poz_x":"51,026575962384","ost_poz_y":"9,78553934494409"},' +
'{"ost_odpyt":"24585098","nr_zlec_naszego":"1600186","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Fama","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"WRU0099","nacz_nr_rej":"GDA1000","spedytorzy":"AP MD","nowa_wiadom":"false","tel_aktywny":"false","status":"p","zalad_termin":"24607080","rozlad_termin":"24612840","czas_do_zal":"1462","czas_do_rozl":"3858","ost_poz_x":"50,8171926103372","ost_poz_y":"9,63721555599679"}' +
']}';

//daneJSON = '{ "sam_nr_rejy_z_bazy":[' +
//'{"ost_odpyt":"24585260","nr_zlec_naszego":"1600176","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Łukaszewska","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom.":"true","tel_aktywny":"false","status":"p","zalad_termin":"24587130","rozlad_termin":"24592890","czas_do_zal":"1918","czas_do_rozl":"3841","ost_poz_x":"41,4271676290533","ost_poz_y":"-4,60403201197068"},' +
//'{"ost_odpyt":"24584319","nr_zlec_naszego":"1600177","klient":"Flying","nr_zlec_klienta":"załad. 48376/ nr rozładunku uzupełnię","przewoznik":"Fama","kierowca":"Elwira Buzdygan","sam_nr_rej":" PK8469E","nacz_nr_rej":"","spedytorzy":"KB KB","nowa_wiadom.":"false","tel_aktywny":"true","status":"p","zalad_termin":"24587460","rozlad_termin":"24592410","czas_do_zal":"64","czas_do_rozl":"350","ost_poz_x":"47,331186364319","ost_poz_y":"10,683943229982"},' +
//'{"ost_odpyt":"24584263","nr_zlec_naszego":"1600178","klient":"magetralux","nr_zlec_klienta":"452687 5022.","przewoznik":"Wedzikowski SP","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom.":"false","tel_aktywny":"false","status":"p","zalad_termin":"24586965","rozlad_termin":"24591060","czas_do_zal":"2257","czas_do_rozl":"3007","ost_poz_x":"50,5645567710858","ost_poz_y":"8,80224318360055"},' +
//'{"ost_odpyt":"24585454","nr_zlec_naszego":"1600179","klient":"Arctic SA","nr_zlec_klienta":"452687 5022.","przewoznik":"Lahn","kierowca":"Bykowski Bronisław","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom.":"true","tel_aktywny":"false","status":"p","zalad_termin":"24586650","rozlad_termin":"24590895","czas_do_zal":"672","czas_do_rozl":"3076","ost_poz_x":"51,7861325178725","ost_poz_y":"9,2651147337312"},' +
//'{"ost_odpyt":"24584258","nr_zlec_naszego":"1600180","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Lahn","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom.":"true","tel_aktywny":"false","status":"p","zalad_termin":"24588420","rozlad_termin":"24594120","czas_do_zal":"1346","czas_do_rozl":"3405","ost_poz_x":"50,744546911316","ost_poz_y":"19,8331785710174"},' +
//'{"ost_odpyt":"24585371","nr_zlec_naszego":"1600181","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Lahn","kierowca":"Jabłówka-Ziarno Henia","sam_nr_rej":"","nacz_nr_rej":"","spedytorzy":"DP DP","nowa_wiadom.":"false","tel_aktywny":"true","status":"p","zalad_termin":"24590700","rozlad_termin":"24591590","czas_do_zal":"1799","czas_do_rozl":"2559","ost_poz_x":"42,2518252551557","ost_poz_y":"-3,56359015541849"},' +
//'{"ost_odpyt":"24585472","nr_zlec_naszego":"1600182","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Fama","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"WW65983","nacz_nr_rej":"XC5007","spedytorzy":"DP DP","nowa_wiadom.":"false","tel_aktywny":"false","status":"p","zalad_termin":"24594165","rozlad_termin":"24596730","czas_do_zal":"680","czas_do_rozl":"2714","ost_poz_x":"47,2705552939531","ost_poz_y":"4,61908214183011"},' +
//'{"ost_odpyt":"24585122","nr_zlec_naszego":"1600183","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Fama","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"WRU0099","nacz_nr_rej":"AAAMYSIO","spedytorzy":"DP DP","nowa_wiadom.":"false","tel_aktywny":"false","status":"p","zalad_termin":"24602065","rozlad_termin":"24608850","czas_do_zal":"183","czas_do_rozl":"529","ost_poz_x":"49,4159922254163","ost_poz_y":"5,95283519616633"},' +
//'{"ost_odpyt":"24584379","nr_zlec_naszego":"1600184","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Lahn","kierowca":"Krowa Zenon","sam_nr_rej":"BRDA6666","nacz_nr_rej":"GUCIEK18","spedytorzy":"DP DP","nowa_wiadom.":"false","tel_aktywny":"false","status":"p","zalad_termin":"24586920","rozlad_termin":"24593580","czas_do_zal":"2197","czas_do_rozl":"3602","ost_poz_x":"50,8710867961101","ost_poz_y":"9,791077271803"},' +
//'{"ost_odpyt":"24585235","nr_zlec_naszego":"1600185","klient":"magetralux","nr_zlec_klienta":"dostanie w firmie Magetra.","przewoznik":"Stanuch","kierowca":"Buzdygan-Pirć Elwira","sam_nr_rej":"GDA1818","nacz_nr_rej":"WEW3333A","spedytorzy":"DP DP","nowa_wiadom.":"true","tel_aktywny":"false","status":"p","zalad_termin":"24608715","rozlad_termin":"24612495","czas_do_zal":"750","czas_do_rozl":"863","ost_poz_x":"51,026575962384","ost_poz_y":"9,78553934494409"},' +
//'{"ost_odpyt":"24584285","nr_zlec_naszego":"1600186","klient":"Arctic SA","nr_zlec_klienta":"","przewoznik":"Fama","kierowca":"Stefaniak-Młot Stanisław","sam_nr_rej":"WRU0099","nacz_nr_rej":"GDA1000","spedytorzy":"AP MD","nowa_wiadom.":"false","tel_aktywny":"false","status":"p","zalad_termin":"24607080","rozlad_termin":"24612840","czas_do_zal":"899","czas_do_rozl":"3384","ost_poz_x":"50,8171926103372","ost_poz_y":"9,63721555599679"}' +
//']}';

var dane = JSON.parse(daneJSON).sam_nr_rejy_z_bazy;

var wielkosc_liter_skok = 0;
var wielkosc_liter = 0;
var wielkosc_liter_max = 0;
var wielkosc_liter_min = 0;

var czas_dojazdu_zolty = 3;    //godz wyprzedzenia spodziewanego dojazdu przed terminem
var czas_dojazdu_czerwony = 1;  //godz jw

var min_odleglosc_znacznikow = 0;
var czekaj_na_odbior_wiad = 0;
var prog_czasu_czytania = 0;
var max_dlugosc_sms = 0;
var nr_tel_kontaktowy_dla_kierowcow = 0;
var max_n_zlecen_zamknietych = 0;
var godz_kontroli_aut = 0;
var interwal_kontroli_wlaczenia_apk = 0;
var info_które_pola_wymagane = 0;

var min_bez_odbioru_wiad_czerwony = 0;

var godz_od_odpyt_czerwony = 6;
var min_od_odpyt_czerwony = 0;
var godz_od_odpyt_zolty = 3;
var min_od_odpyt_zolty = 0;

// przeliczenie progowych czasów na minuty
czas_dojazdu_zolty = czas_dojazdu_zolty * 60; 
czas_dojazdu_czerwony = czas_dojazdu_czerwony * 60; 

godz_od_odpyt_czerwony = godz_od_odpyt_czerwony * 60;
godz_od_odpyt_zolty = godz_od_odpyt_zolty * 60;


var sortMem = {
    nag_wybierz: 1,
    nag_ost_odpyt: 1,
    nag_nr_zlec_naszego: 1,
    nag_klient: 1,
    nag_nr_zlec_klienta: 1,
    nag_przewoznik: 1,
    nag_kierowca: 1,
    nag_sam_nr_rej: 1,
    nag_status: 1,
    nag_czas_dojazdu: 1,
    nag_spedytorzy: 1,
    nag_nowa_wiadom: 1,
    nag_tel_aktywny: 1,
        
    kolumna: "",
    kierunek: 1,
    teraz: 0
}

//==============================================================================
function tworzListe() {
    
    // czas bieżący w minutach
    //==> POPRAWIĆ po testach
    //    var teraz = (new Date()).getTime();
        var teraz = Date.parse("Sep 29, 2016, 8:00");
    //==<
    teraz = Math.round(teraz / 1000 / 60);

    var lista = "";
    for (i = 0; i < dane.length; i++)
        lista = lista + tworzWiersz(i, teraz);
    
    document.getElementById("samoch_lista_tab_body").innerHTML = lista;

    ustawKolory(teraz);
    dodajAkcje();
}

//------------------------------------------------------------------------------
function tworzWiersz(i, teraz) {
    
    var wrsz = dane[i];

    // czas odpytania ostatniej pozycji
    // zakładam, ze czas odpytania będzie rejestrowany w bazie w minutach
    var czasOdpyt = dajCzasTxt((teraz - parseInt(wrsz["ost_odpyt"])));
    
    // szacowany przez Google czas dojazdu do miejsca zał lub rozł (zależnie od statusu)
    // zakładam, że czas zostanie pobrany z Google Maps w minutach
    var status = wrsz["status"];
    var czasDojazdu = "";
    if (status != "r") {
        if (status == "p")
            czasDojazdu = wrsz["czas_do_zal"];
        else if (status == "z")
            czasDojazdu = wrsz["czas_do_rozl"];
        czasDojazdu = dajCzasTxt(czasDojazdu); 
    }
    
    var wr = "<tr id=\"wiersz_" + i + "\">\n";
    wr = wr + wstawChkb("wybierz", i);
    wr = wr + wstawPoleKolor("ost_odpyt", i, czasOdpyt);
    wr = wr + wstawTekst("nr_zlec_naszego", i, wrsz["nr_zlec_naszego"]);
    wr = wr + wstawTekst("klient", i, wrsz["klient"]);
    wr = wr + wstawTekst("nr_zlec_klienta", i, wrsz["nr_zlec_klienta"]);
    wr = wr + wstawTekst("przewoznik", i, wrsz["przewoznik"]);
    wr = wr + wstawTekst("kierowca", i, wrsz["kierowca"]);
    wr = wr + wstawTekst("sam_nr_rej", i, wrsz["sam_nr_rej"] + " " + wrsz["nacz_nr_rej"]);
    wr = wr + wstawTekst("status", i, wrsz["status"]);
    wr = wr + wstawPoleKolor("czas_dojazdu", i, czasDojazdu);
    wr = wr + wstawTekst("spedytorzy", i, wrsz["spedytorzy"]);
    wr = wr + wstawPoleKolor("nowa_wiadom", i, "");
    wr = wr + wstawPoleKolor("tel_aktywny", i, "");
    wr = wr + "</tr>\n\n";
    return wr;
}

//------------------------------------------------------------------------------
function wstawTekst(id, i, tekst) {
    var pole = "";
    pole = pole + "<td id=\"td_" + id + "_" + i + "\">";
    pole = pole + tekst;
    pole = pole + "</td>\n";
    return pole;
}

//------------------------------------------------------------------------------
function wstawPoleKolor(id, i, tekst) {
    var pole = "";
    pole = pole + "<td  id=\"td_" + id + "_" + i + "\">";
    pole = pole + "<div id=\""    + id + "_" + i + "\">";
    pole = pole + tekst;
    pole = pole + "</div></td>\n";
    return pole;
}
    
//------------------------------------------------------------------------------
function wstawChkb(id, i){
    var chk = "";
    chk = chk + "<td  id=\"td_"  + id + "_" + i + "\">";
    chk = chk + "<div id=\"div_" + id + "_" + i + "\">";
    chk = chk + "<input id=\""   + id + "_" + i + "\" type=\"checkbox\"></input>";
    chk = chk + "</div></td>\n";
    return chk;
}

//------------------------------------------------------------------------------
function ustawKolory(teraz) {

    var kolor;
    
    var czasOdpytania;
    
    var wartosc;
    var check;
    var pole;

    
    for (var i = 0; i < dane.length; i++){
        
        // sygnalizacja, że dawno nie odpytano pozycji
        pole = document.getElementById("ost_odpyt_" + i);
        czasOdpytania = parseInt(dane[i]["ost_odpyt"]);

        if (czasOdpytania < teraz - godz_od_odpyt_czerwony - min_od_odpyt_czerwony){
            pole.classList.remove("tloZolte");
            pole.classList.add("tloCzerwone");
        } else if (czasOdpytania < teraz - godz_od_odpyt_zolty - min_od_odpyt_zolty){
            pole.classList.add("tloZolte");
            pole.classList.remove("tloCzerwone");
        } else {
            pole.classList.remove("tloZolte");
            pole.classList.remove("tloCzerwone");
        }
        
        
        // informacja o nie odczytanej wiadomości
        pole = document.getElementById("nowa_wiadom_" + i);
    
        if (dane[i]["nowa_wiadom"] == 'true') {
            pole.classList.add("tloZielone");
        }
        else {
            pole.classList.remove("tloZielone");
        }
        

        // ostrzeżenie przed możliwym spóźnieniem
        pole = document.getElementById("czas_dojazdu_" + i);
        alarm = alarmSpoznienia(dane[i], teraz);
        
        if (alarm == 2){
            pole.classList.remove("tloZolte");
            pole.classList.add("tloCzerwone");
        } else if (alarm == 1){
            pole.classList.add("tloZolte");
            pole.classList.remove("tloCzerwone");
        } else {
            pole.classList.remove("tloZolte");
            pole.classList.remove("tloCzerwone");
        }

        
        // ostrzeżenie, że kierowca ma wyłączoną aplikację na smartfonie
        pole = document.getElementById("tel_aktywny_" + i);
    
        if (dane[i]["tel_aktywny"] == 'true') {
            pole.classList.add("tloZielone");
            pole.classList.remove("tloCzerwone");
        }
        else {
            pole.classList.add("tloCzerwone");
            pole.classList.remove("tloZielone");
        }
    }
}

//------------------------------------------------------------------------------
function alarmSpoznienia(wrsz, teraz) {

    var status;
    var czasDojazdu;
    var termin;

    status = wrsz["status"];

    if (status == "p") {
        termin = wrsz["zalad_termin"];
        czasDojazdu = wrsz["czas_do_zal"];
    } else if (status == "z") {
        wartosc = wrsz["rozlad_termin"];
        czasDojazdu = wrsz["czas_do_rozl"];
    }

    if (teraz + czasDojazdu + czas_dojazdu_czerwony > termin)
        return 2;
    else if (teraz + czasDojazdu + czas_dojazdu_zolty > termin)
        return 1;
    else 
        return 0;
}


//------------------------------------------------------------------------------
// pobiera czas w minutach - zwraca string ""gg:mm"
function dajCzasTxt(czas) {

    var czasMin = czas % 60;
    var czasGodz = (czas - czasMin) / 60;

    czasGodz = czasGodz.toString();
    czasMin = czasMin.toString();

    if (czasGodz.length < 2) 
        czasGodz = "0" + czasGodz;

    if (czasMin.length < 2) 
        czasMin = "0" + czasMin;
    
    return czasGodz + ":" + czasMin;
}

//------------------------------------------------------------------------------
function dodajAkcje() {
    var naglowki = document.getElementsByTagName("th");
    var nag = "";
    for (var i = 0; i < naglowki.length; i++) {
        nag = naglowki[i];
        nag.addEventListener("click", sortuj);
    }
}

//------------------------------------------------------------------------------
function sortuj(e) {
    var naglowek = e.target.id;

    sortMem.kolumna = naglowek.replace("nag_","");
    sortMem.kierunek = sortMem[naglowek];
    sortMem[naglowek] = -sortMem[naglowek];
    
    var sortFunc = sortTekst; 
    if (sortMem.kolumna == "czas_dojazdu") {
    //==> POPRAWIĆ po testach
    //    var teraz = (new Date()).getTime();
        var teraz = Date.parse("Sep 29, 2016, 8:00");
    //==<
        sortMem.teraz = Math.round(teraz / 1000 / 60);
        sortFunc = sortCzasDojazdu;
    }
    
    dane.sort(sortFunc);
    tworzListe();
}

//------------------------------------------------------------------------------
function sortTekst(wiersz_1, wiersz_2) {

    var tekst1 = wiersz_1[sortMem.kolumna];
    var tekst2 = wiersz_2[sortMem.kolumna];
    
    if (tekst1 == "")
        return 1;
    else if (tekst2 == "")
        return -1;
    
    else {
        if (sortMem.kierunek == 1) {
            return tekst1.toLowerCase().localeCompare(tekst2.toLowerCase());
        } else {
            return tekst2.toLowerCase().localeCompare(tekst1.toLowerCase());
        }
    }
}

//------------------------------------------------------------------------------
function sortCzasDojazdu(wiersz_1, wiersz_2) {
    
    if (wiersz_1["status"] == "r")
        return 1;
    else if (wiersz_2["status"] == "r")
        return -1;
    
    else {
        var alarm1 = alarmSpoznienia(wiersz_1, sortMem.teraz);
        var alarm2 = alarmSpoznienia(wiersz_2, sortMem.teraz);
        
        if (alarm1 != alarm2) {
            return alarm2 - alarm1;
        
        } else {
            var kol1 = wiersz_1["status"] == "p" ? "czas_do_zal" : "czas_do_rozl";
            var kol2 = wiersz_2["status"] == "p" ? "czas_do_zal" : "czas_do_rozl";

            if (sortMem.kierunek == 1)
                return wiersz_1[kol1] - (wiersz_2[kol2]);
            else
                return wiersz_2[kol2] - (wiersz_1[kol1]);
        }
    }
}
