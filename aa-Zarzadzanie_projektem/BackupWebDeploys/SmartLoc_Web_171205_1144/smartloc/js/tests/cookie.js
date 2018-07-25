// źródło:
// http://www.quirksmode.org/js/cookies.html

//------------------------------------------------------------------------------
function tworzCookie(nazwa, wart, dni) {
    if (dni) {
        var date = new Date();
        date.setTime(date.getTime() + (dni * 24 * 60 * 60 * 1000));
        var expires = "; expires=" + date.toGMTString();
    }
    else
        var expires = "";
    document.cookie = nazwa + "=" + wart + expires + "; path=/";
}

//------------------------------------------------------------------------------
function dajCookie(nazwa) {
//	var nameEQ = name + "=";
    var ca = document.cookie.split(';');
    for (var i = 0; i < ca.length; i++) {
        var c = ca[i];
        while (c.charAt(0) == ' ')
            c = c.substring(1, c.length);
//		if (c.indexOf(nameEQ) == 0) return c.substring(nameEQ.length,c.length);
        if (c.indexOf(nazwa) == 0)
            return c.split("=")[1];
    }
    return null;
}

//------------------------------------------------------------------------------
function usunCookie(nazwa) {
    tworzCookie(nazwa, "", -1);
}