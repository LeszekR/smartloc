
var mapaTrasy;

function pokazMapeTrasy(zlecenie) {
	if (mapaSamochodow == undefined){
		var mapaElement = $("#trasa_mapa");
		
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
		
		mapaSamochodow = new google.maps.Map(mapaElement.get(0), mapaOpcje);
	}
	$("#samoch_mapa").css('display', 'none');
	$("#trasa_mapa").css('display', 'block');
}