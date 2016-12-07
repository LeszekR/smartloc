//------------------------------------------------------------------------------
function mapaTrasyMouseDown(e) {

    // odczytanie i zapamiętanie który to przycisk myszy
    // obsługa IE
    if (!e.which && e.button) {
        if (e.button & 1)
            e.which = 1
        else if (e.button & 4)
            e.which = 2
        else if (e.button & 2)
            e.which = 3
    }

    korektaIE(e);

    // standard W3C
    przycisk = e.which;

    // switch po funkcjach
    switch (przycisk) {
        case 1:
            break;
        case 2:
            break;
        case 3:
            tworzGeofencing(e);
            break;
    }
}

//------------------------------------------------------------------------------
function mapaTrasyMouseMove(e) {
    if (czytajRuchMyszy) {
        korektaIE(e);
        switch (przycisk) {
            case 1:
                break;
            case 2:
                break;
            case 3:
                skalujOkragGeofenc(e);
                break;
        }
    }
}

//------------------------------------------------------------------------------
function mapaTrasyMouseUp(e) {
    if (czytajRuchMyszy) {
        korektaIE(e);
        switch (przycisk) {
            case 1:
                break;
            case 2:
                break;
            case 3:
                zapiszGeofencing(e);
                break;
        }
    }
}

//------------------------------------------------------------------------------
function mapaTrasyOut(e) {
    if (czytajRuchMyszy) {

        switch (przycisk) {
            case 1:
                break;
            case 2:
                break;
            case 3:
                anulujGeofencing();
                return false;
                break;
        }
    }
}
