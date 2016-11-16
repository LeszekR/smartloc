var mapaSamochodow;
var mapaTrasy;

var directionsService;
var directionsRenderer;

//------------------------------------------------------------------------------
function tworzMapeSamochodow(html) {
    if (mapaSamochodow == undefined)
        mapaSamochodow = tworzMape("#samoch_mapa");
}

//------------------------------------------------------------------------------
function tworzMapeTrasy() {
    if (mapaTrasy == undefined) {
        mapaTrasy = tworzMape("#trasa_mapa");
        directionsService = new google.maps.DirectionsService();
        directionsRenderer = new google.maps.DirectionsRenderer(
                {
                    polylineOptions: {
                        strokeColor: trasaNiePrzejKolor,
                        strokeWeight: trasaNiePrzejGrubosc,
                        strokeOpacity: trasaNiePrzejPrzezrocz
                    }
                }
        );
        directionsRenderer.setMap(mapaTrasy);
    }
}

//------------------------------------------------------------------------------
function tworzMape(html) {
    var mapaOpcje = {
        center: new google.maps.LatLng(51.508742, -0.120850), // Bez znaczenia, i tak potem jest fitBounds
        zoom: 8,
        mapTypeId: google.maps.MapTypeId.ROADMAP,
        panControl: true,
        zoomControl: true,
        mapTypeControl: true,
        scaleControl: true,
        streetViewControl: true,
        overviewMapControl: true,
        rotateControl: true
    };
    return new google.maps.Map($(html).get(0), mapaOpcje);
}

//------------------------------------------------------------------------------
function pokazMape(mapa) {
    if (mapa == "samochody") {
        $("#samoch_mapa").css('display', 'block');
        $("#trasa_mapa").css('display', 'none');
    } else if (mapa == "trasa") {
        $("#samoch_mapa").css('display', 'none');
        $("#trasa_mapa").css('display', 'block');
    }
}
