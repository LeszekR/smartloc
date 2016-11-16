var mapaSamochodow;
var mapaTrasy;

var directionsService;
var directionsRenderer;

//------------------------------------------------------------------------------
function tworzMapeSamochodow() {

    if (mapaSamochodow == undefined) {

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

        mapaSamochodow = new google.maps.Map($("#samoch_mapa").get(0), mapaOpcje);
    }
}

//------------------------------------------------------------------------------
function tworzMapeTrasy() {

    if (mapaTrasy == undefined) {

        var mapaOpcje2 = {
            center: new google.maps.LatLng(51.508742, -0.120850),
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

        mapaTrasy = new google.maps.Map($("#trasa_mapa").get(0), mapaOpcje2);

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
function pokazMape(mapa) {
    if (mapa == "samochody") {
        $("#samoch_mapa").css('display', 'block');
        $("#trasa_mapa").css('display', 'none');
    } else if (mapa == "trasa") {
        $("#samoch_mapa").css('display', 'none');
        $("#trasa_mapa").css('display', 'block');
    }
}
