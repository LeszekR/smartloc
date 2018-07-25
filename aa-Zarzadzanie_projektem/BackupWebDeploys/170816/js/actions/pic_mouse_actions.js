//------------------------------------------------------------------------------
function zdjecieMouseDown(e) {

    // obsługa IE
    przyciskMyszy(e);
    pozycjaMyszy(e);

    // standard W3C
    przycisk = e.which;

    // switch po funkcjach
    switch (przycisk) {
        case 1:
                przesunZdjecieStart(e);
            break;
        case 2:
            break;
        case 3:
            break;
    }
}

//------------------------------------------------------------------------------
function zdjecieMouseMove(e) {
    if (czytajRuchMyszy) {
        pozycjaMyszy(e);
        switch (przycisk) {
            case 1:
                przesunZdjecie(e);
                break;
            case 2:
                break;
            case 3:
                break;
        }
    }
}

//------------------------------------------------------------------------------
function zdjecieMouseUp(e) {
    if (czytajRuchMyszy) {
        pozycjaMyszy(e);
        switch (przycisk) {
            case 1:
                przesunZdjecieStop(e)
                break;
            case 2:
                break;
            case 3:
                break;
        }
    }
}

//------------------------------------------------------------------------------
function zdjecieMouseOut(e) {
    if (czytajRuchMyszy) {

        switch (przycisk) {
            case 1:
                break;
            case 2:
                break;
            case 3:
                przesunZdjecieStop()
                return false;
                break;
        }
    }
}
