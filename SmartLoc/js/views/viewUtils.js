
//  SHOWING AND HIDING OF NODES
//==============================================================================
function pokazElement(nazwa, centrujOkno = true) {
    var elementy = nazwa.split(",");
    pokazElementy(elementy, centrujOkno, false);
}
function pokazElementy(elementy, centrujOkno, jquer = true) {
    for (var i = 0; i < elementy.length; i++)
        pokazJedenElem(elementy[i], centrujOkno, jquer);
}

//------------------------------------------------------------------------------
function ukryjElement(nazwa) {
    var elementy = nazwa.split(",");
    ukryjElementy(elementy, false);
}
function ukryjElementy(elementy, jquer = true) {
    for (var i = 0; i < elementy.length; i++)
        ukryjJedenElem(elementy[i], jquer);
}

//------------------------------------------------------------------------------
function pokazJedenElem(nazwa, centrujOkno, jquer) {
    if (nazwa === 'szyba')
        openedDialogs++;

    if (jquer)
        $('#' + nazwa).show();
    else
        document.getElementById(nazwa).classList.remove("ukryj");

    if (nazwa.indexOf('okno') > -1 && centrujOkno)
        setTimeout(centrujElement(nazwa), 1);
}

//------------------------------------------------------------------------------
function ukryjJedenElem(nazwa, jquer) {
    if (nazwa === 'szyba') {
        openedDialogs--;
        if (openedDialogs > 0)
            return;
    }
    if (jquer)
        $('#' + nazwa).hide();
    else
        document.getElementById(nazwa).classList.add("ukryj");
}

//==============================================================================
function centrujElement(nazwa) {
    var elem = document.getElementById(nazwa);

    var szer = elem.offsetWidth;
    var szerEkr = document.body.clientWidth;

    var wys = elem.offsetHeight;
    var wysEkr = document.body.clientHeight;

    elem.style.left = (szerEkr - szer) / 2 + 'px';
    elem.style.top = (wysEkr - wys) / 2 + 'px';
}


// SCROLLING OF THE TRUCK LIST
//==============================================================================
function moznaPrzewinac(elem) {
    return $(elem).get(0).scrollHeight > $(elem).height();
}

//------------------------------------------------------------------------------
function czyWidocznyNaEkranie(node, rodzic) {
    if ($(node).offsetParent() == null)
        return true;

    var goraWidoku = $(rodzic).offset().top;
    var dolWidoku = goraWidoku + $(rodzic).height();

    var goraElementu = $(node).offset().top;
    var dolElementu = goraElementu + $(node).height();

    return ((dolElementu <= dolWidoku) && (goraElementu >= goraWidoku));
}

//------------------------------------------------------------------------------
function przewinDoElementu(node, rodzic) {

    if (czyWidocznyNaEkranie(node, rodzic))
        return;

    var wysWidoku = $(rodzic).height();
    var wysElementu = $(node).height();

    if (wysElementu >= wysWidoku)
        wysElementu = wysWidoku;

    var oldPosition = $(node).offset().top - $(rodzic).offset().top;
    var newPosition = (wysWidoku - wysElementu) / 2;

    setTimeout(function () {
        $(rodzic).get(0).scrollTop += oldPosition - newPosition;
    }, 500);
//    $(rodzic).get(0).scrollTop += oldPosition - newPosition;
}


// HIDING AND SHOWING LEFT SIDE OF THE SCREEN
//==============================================================================
var oldLeftWidth = null;
var oldRightWidth = null;

function showLeftPanel() {

    $("#prawa").animate({
        width: oldRightWidth
    }, 400, function () {
        refreshMap(truckMap);
        if (routeMap != null) 
            refreshMap(routeMap);
        positionWindAddrStatus();
    });

    $("#prawa_przyciski").animate({
        width: oldRightWidth
    }, 400);



    $(".lewa_glowna").animate({
        width: oldLeftWidth
    }, 400);

    $("#lewa_przyciski").animate({
        width: oldLeftWidth
    }, 400);


//    $(".lewa_glowna").animate({
//        width: oldLeftWidth
//    }, 400, function () {
////        $("#lewa>*").css("width", "100%");
//    });
//
//    $("#lewa_przyciski").animate({
//        width: oldLeftWidth
//    }, 400, function () {
////        $("#lewa_przyciski").css("overflow", "auto");
//    });


    ukryjElement("prz_showLeftPanel");
    pokazElement("prz_hideLeftPanel");
}

//------------------------------------------------------------------------------
function hideLeftPanel() {
    if (oldLeftWidth === null) {
        oldLeftWidth = $("#lewa").css("width");
        oldRightWidth = $("#prawa").css("width");
    }


    $("#lewa").animate({
        width: '0%'
    }, 400);

    $("#lewa_przyciski").css("overflow", "hidden");
    $("#lewa_przyciski").animate({
        width: '0%'
    }, 400);


    $("#prawa").animate({
        width: '100%'
    }, 400, function () {
        google.maps.event.trigger(truckMap, "resize");
        if (routeMap != null)
            google.maps.event.trigger(routeMap, "resize");
        positionWindAddrStatus();
    });

    $("#prawa_przyciski").animate({
        width: '100%'
    }, 400);

    ukryjElement("prz_hideLeftPanel");
    pokazElement("prz_showLeftPanel");
}

