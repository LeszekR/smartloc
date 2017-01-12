//------------------------------------------------------------------------------
function dialog(tekst, x, y, centruj) {
	if (x === undefined){
		x = 80;
	}
	if (y === undefined){
		y = 80;
	}
	if (centruj === undefined){
		centruj = false;
	}
    
    if (tekst != '') {
        var di = dajElemPoId("okno_dialog");
        
        var szer = x / 100 * $(document).width();
        var wys =  y / 100 * $(document).height();
        var jedn = parseFloat(getComputedStyle(di).fontSize);

        $(di).css({
            width:   szer + "px", 
            height:  wys + "px", 
            left:   (100-x)/2 + "%", 
            top:    (100-y)/2 + "%"
        });
        
        $("#dialog_przyc").width(szer - jedn);
        $("#dialog_tresc").height(wys - 2 * jedn - $("#dialog_przyc").height());

        $("#dialog_tekst").html(tekst);

        if (centruj)
            $("#dialog_tresc").css({'text-align': 'center', 'vertical_align': 'center'});

        pokazDialog();
    }
}
