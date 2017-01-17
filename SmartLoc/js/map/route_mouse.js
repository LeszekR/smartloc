//------------------------------------------------------------------------------
function mapaTrasyMouseDown(e) {

    // obsługa IE
    przyciskMyszy(e);
    pozycjaMyszy(e);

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
        pozycjaMyszy(e);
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
        pozycjaMyszy(e);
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
