/* 
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


var mapaSamochody;

function WstawMape() {
    var mapaOkno = document.getElementById("samoch_mapa");
    var mapaOpcje  = {
        center: new google.maps.LatLng(51.508742,-0.120850),
        zoom:7,
        mapTypeId: google.maps.MapTypeId.ROADMAP,
        panControl: true,
        zoomControl: true,
        mapTypeControl: true,
        scaleControl: true,
        streetViewControl: true,
        overviewMapControl: true,
        rotateControl: true 
    }
    mapaSamochody = new google.maps.Map(mapaOkno, mapaOpcje);
}

