package smartloc.truckphone.info.infoForPhoneUser.controller;

import android.Manifest;

import org.jetbrains.annotations.NotNull;

import smartloc.truckphone.globals.components.model.ProblemArr;
import smartloc.truckphone.main.controller.main.AppState;
import smartloc.truckphone.main.controller.main.mainLoop.MainLoop;

/**
 * Only for use by {@link Info} - class created to separate lengthy code required by picking scenario
 * and showing tracking status from <tt>Info</tt>. All it does is actually <tt>Info's</tt>
 * concern.
 */
class InfoTrackingStatus {

    private final AppState appState;
    private final Info info;

    InfoTrackingStatus(
            @NotNull AppState appState,
            @NotNull Info info) {

        this.appState = appState;
        this.info = info;
    }

    public void doAskTrackingUpdateStatus(String txt, ProblemArr problems, boolean buttStop) {
        ETrackingStatus status = pickTrackingStatus();

        switch (status) {
            //* TRACKING ON
            // .................................................
            //** GPS ON
            //**** REQUIREMENTS OK
            case TRACKON_GPSON_REQSOK_APPHIDDEN: {
                break;
            }
            case TRACKON_GPSON_REQSOK_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKON_GPSON_REQSOK_APPVISIBLE_MAINVISIBLE: {
                break;
            }

            //**** REQUIREMENTS MISSING
            case TRACKON_GPSON_REQSBAD_APPHIDDEN: {
                break;
            }
            case TRACKON_GPSON_REQSBAD_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKON_GPSON_REQSBAD_APPVISIBLE_MAINVISIBLE: {
                break;
            }

            //**   GPS OFF
            //***  NET OFF
            //**** REQUIREMENTS MISSING
            // =================================================================
            case TRACKON_GPSOFF_NETOFF_REQSBAD_APPHIDDEN: {
                break;
            }
            case TRACKON_GPSOFF_NETOFF_REQSBAD_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKON_GPSOFF_NETOFF_REQSBAD_APPVISIBLE_MAINVISIBLE: {
                break;
            }

            //**** REQUIREMENTS OK
            case TRACKON_GPSOFF_NETOFF_REQSOK_APPHIDDEN: {
                break;
            }
            case TRACKON_GPSOFF_NETOFF_REQSOK_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKON_GPSOFF_NETOFF_REQSOK_APPVISIBLE_MAINVISIBLE: {
                break;
            }

            //***  NET ON
            //**** REQUIREMENTS MISSING
            case TRACKON_GPSOFF_NETON_REQSBAD_APPHIDDEN: {
                break;
            }
            case TRACKON_GPSOFF_NETON_REQSBAD_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKON_GPSOFF_NETON_REQSBAD_APPVISIBLE_MAINVISIBLE: {
                break;
            }

            //**** REQUIREMENTS OK
            case TRACKON_GPSOFF_NETON_REQSOK_APPHIDDEN: {
                break;
            }
            case TRACKON_GPSOFF_NETON_REQSOK_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKON_GPSOFF_NETON_REQSOK_APPVISIBLE_MAINVISIBLE: {
                break;
            }


            //* case TRACKING OFF
            //.................................................
            //**  ORDER NOT UNDER WAY
            case TRACKOFF_ORDEROFF_APPHIDDEN: {
                break;
            }
            case TRACKOFF_ORDEROFF_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKOFF_ORDEROFF_APPVISIBLE_MAINVISIBLE: {
                break;
            }

            //**   ORDER UNDER WAY
            //***  GPS ON
            //**** REQUIREMENTS MISSING
            case TRACKOFF_ORDERNOW_GPSON_REQSBAD_APPHIDDEN: {
                break;
            }
            case TRACKOFF_ORDERNOW_GPSON_REQSBAD_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKOFF_ORDERNOW_GPSON_REQSBAD_APPVISIBLE_MAINVISIBLE: {
                break;
            }

            //**** REQUIREMENTS OK
            case TRACKOFF_ORDERNOW_GPSON_REQSOK_APPHIDDEN: {
                break;
            }
            case TRACKOFF_ORDERNOW_GPSON_REQSOK_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKOFF_ORDERNOW_GPSON_REQSOK_APPVISIBLE_MAINVISIBLE: {
                break;
            }

            //***  GPS OFF
            //**** REQUIREMENTS MISSING
            case TRACKOFF_ORDERNOW_GPSOFF_REQSBAD_APPHIDDEN: {
                break;
            }
            case TRACKOFF_ORDERNOW_GPSOFF_REQSBAD_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKOFF_ORDERNOW_GPSOFF_REQSBAD_APPVISIBLE_MAINVISIBLE: {
                break;
            }

            //**** REQUIREMENTS OK
            case TRACKOFF_ORDERNOW_GPSOFF_REQSOK_APPHIDDEN: {
                break;
            }
            case TRACKOFF_ORDERNOW_GPSOFF_REQSOK_APPVISIBLE_MAINHIDDEN: {
                break;
            }
            case TRACKOFF_ORDERNOW_GPSOFF_REQSOK_APPVISIBLE_MAINVISIBLE: {
                break;
            }
        }
    }

    private enum ETrackingStatus {
        //* TRACKING ON
        // .................................................
        //** GPS ON
        //**** REQUIREMENTS OK
        TRACKON_GPSON_REQSOK_APPHIDDEN,
        TRACKON_GPSON_REQSOK_APPVISIBLE_MAINHIDDEN,
        TRACKON_GPSON_REQSOK_APPVISIBLE_MAINVISIBLE,

        //**** REQUIREMENTS MISSING
        TRACKON_GPSON_REQSBAD_APPHIDDEN,
        TRACKON_GPSON_REQSBAD_APPVISIBLE_MAINHIDDEN,
        TRACKON_GPSON_REQSBAD_APPVISIBLE_MAINVISIBLE,

        //**   GPS OFF
        //***  NET OFF
        //**** REQUIREMENTS MISSING
        // =================================================================
        TRACKON_GPSOFF_NETOFF_REQSBAD_APPHIDDEN,
        TRACKON_GPSOFF_NETOFF_REQSBAD_APPVISIBLE_MAINHIDDEN,
        TRACKON_GPSOFF_NETOFF_REQSBAD_APPVISIBLE_MAINVISIBLE,

        //**** REQUIREMENTS OK
        TRACKON_GPSOFF_NETOFF_REQSOK_APPHIDDEN,
        TRACKON_GPSOFF_NETOFF_REQSOK_APPVISIBLE_MAINHIDDEN,
        TRACKON_GPSOFF_NETOFF_REQSOK_APPVISIBLE_MAINVISIBLE,

        //***  NET ON
        //**** REQUIREMENTS MISSING
        TRACKON_GPSOFF_NETON_REQSBAD_APPHIDDEN,
        TRACKON_GPSOFF_NETON_REQSBAD_APPVISIBLE_MAINHIDDEN,
        TRACKON_GPSOFF_NETON_REQSBAD_APPVISIBLE_MAINVISIBLE,

        //**** REQUIREMENTS OK
        TRACKON_GPSOFF_NETON_REQSOK_APPHIDDEN,
        TRACKON_GPSOFF_NETON_REQSOK_APPVISIBLE_MAINHIDDEN,
        TRACKON_GPSOFF_NETON_REQSOK_APPVISIBLE_MAINVISIBLE,


        //* TRACKING OFF
        //.................................................
        //**  ORDER NOT UNDER WAY
        TRACKOFF_ORDEROFF_APPHIDDEN,
        TRACKOFF_ORDEROFF_APPVISIBLE_MAINHIDDEN,
        TRACKOFF_ORDEROFF_APPVISIBLE_MAINVISIBLE,

        //**   ORDER UNDER WAY
        //***  GPS ON
        //**** REQUIREMENTS MISSING
        TRACKOFF_ORDERNOW_GPSON_REQSBAD_APPHIDDEN,
        TRACKOFF_ORDERNOW_GPSON_REQSBAD_APPVISIBLE_MAINHIDDEN,
        TRACKOFF_ORDERNOW_GPSON_REQSBAD_APPVISIBLE_MAINVISIBLE,

        //**** REQUIREMENTS OK
        TRACKOFF_ORDERNOW_GPSON_REQSOK_APPHIDDEN,
        TRACKOFF_ORDERNOW_GPSON_REQSOK_APPVISIBLE_MAINHIDDEN,
        TRACKOFF_ORDERNOW_GPSON_REQSOK_APPVISIBLE_MAINVISIBLE,

        //***  GPS OFF
        //**** REQUIREMENTS MISSING
        TRACKOFF_ORDERNOW_GPSOFF_REQSBAD_APPHIDDEN,
        TRACKOFF_ORDERNOW_GPSOFF_REQSBAD_APPVISIBLE_MAINHIDDEN,
        TRACKOFF_ORDERNOW_GPSOFF_REQSBAD_APPVISIBLE_MAINVISIBLE,

        //**** REQUIREMENTS OK
        TRACKOFF_ORDERNOW_GPSOFF_REQSOK_APPHIDDEN,
        TRACKOFF_ORDERNOW_GPSOFF_REQSOK_APPVISIBLE_MAINHIDDEN,
        TRACKOFF_ORDERNOW_GPSOFF_REQSOK_APPVISIBLE_MAINVISIBLE;
    }

    /**
     * @param problems here problems passed to {@link Info} by {@link MainLoop} should be passed.
     * @return Must return sum of one {@link ETrackingStatus} and one {@link EAppVisibilityStatus}
     */
    private ETrackingStatus pickTrackingStatus() {

        //* TRACKING ON
        // .................................................
        if (appState.isTrackingOn()) {

            //**   GPS ON
            if (appState.isGpsOn()) {
                if (areRequirementsOk()) {
                    if (!appState.isAppVisible())
                        return ETrackingStatus.TRACKON_GPSON_REQSOK_APPHIDDEN;
                    else if (!appState.isMainActvVisible())
                        return ETrackingStatus.TRACKON_GPSON_REQSOK_APPVISIBLE_MAINHIDDEN;
                    else
                        return ETrackingStatus.TRACKON_GPSON_REQSOK_APPVISIBLE_MAINVISIBLE;

                } else {
                    if (!appState.isAppVisible())
                        return ETrackingStatus.TRACKON_GPSON_REQSBAD_APPHIDDEN;
                    else if (!appState.isMainActvVisible())
                        return ETrackingStatus.TRACKON_GPSON_REQSBAD_APPVISIBLE_MAINHIDDEN;
                    else
                        return ETrackingStatus.TRACKON_GPSON_REQSBAD_APPVISIBLE_MAINVISIBLE;
                }
            }

            //**   GPS OFF
            else {
                //***  NET ON
                if (appState.isNetAvailable()) {
                    if (!areRequirementsOk()) {
                        if (!appState.isAppVisible())
                            return ETrackingStatus.TRACKON_GPSOFF_NETOFF_REQSBAD_APPHIDDEN;
                        else if (!appState.isMainActvVisible())
                            return ETrackingStatus.TRACKON_GPSOFF_NETOFF_REQSBAD_APPVISIBLE_MAINHIDDEN;
                        else
                            return ETrackingStatus.TRACKON_GPSOFF_NETOFF_REQSBAD_APPVISIBLE_MAINVISIBLE;

                    } else {
                        if (!appState.isAppVisible())
                            return ETrackingStatus.TRACKON_GPSOFF_NETOFF_REQSOK_APPHIDDEN;
                        else if (!appState.isMainActvVisible())
                            return ETrackingStatus.TRACKON_GPSOFF_NETOFF_REQSOK_APPVISIBLE_MAINHIDDEN;
                        else
                            return ETrackingStatus.TRACKON_GPSOFF_NETOFF_REQSOK_APPVISIBLE_MAINVISIBLE;
                    }
                }
                //***  NET OFF
                else {
                    if (!areRequirementsOk()) {
                        if (!appState.isAppVisible())
                            return ETrackingStatus.TRACKON_GPSOFF_NETON_REQSBAD_APPHIDDEN;
                        else if (!appState.isMainActvVisible())
                            return ETrackingStatus.TRACKON_GPSOFF_NETON_REQSBAD_APPVISIBLE_MAINHIDDEN;
                        else
                            return ETrackingStatus.TRACKON_GPSOFF_NETON_REQSBAD_APPVISIBLE_MAINVISIBLE;

                    } else {
                        if (!appState.isAppVisible())
                            return ETrackingStatus.TRACKON_GPSOFF_NETON_REQSOK_APPHIDDEN;
                        else if (!appState.isMainActvVisible())
                            return ETrackingStatus.TRACKON_GPSOFF_NETON_REQSOK_APPVISIBLE_MAINHIDDEN;
                        else
                            return ETrackingStatus.TRACKON_GPSOFF_NETON_REQSOK_APPVISIBLE_MAINVISIBLE;
                    }
                }
            }
        }

        //* TRACKING OFF
        //.................................................
        else {
            //**  ORDER NOT UNDER WAY
            if (!appState.isOrderUnderWay()) {
                if (!appState.isAppVisible())
                    return ETrackingStatus.TRACKOFF_ORDEROFF_APPHIDDEN;
                else if (!appState.isMainActvVisible())
                    return ETrackingStatus.TRACKOFF_ORDEROFF_APPVISIBLE_MAINHIDDEN;
                else
                    return ETrackingStatus.TRACKOFF_ORDEROFF_APPVISIBLE_MAINVISIBLE;
            }

            //**   ORDER UNDER WAY
            else {
                //***  GPS ON
                if (appState.isGpsOn()) {
                    if (!areRequirementsOk()) {
                        if (!appState.isAppVisible())
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSON_REQSBAD_APPHIDDEN;
                        else if (!appState.isMainActvVisible())
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSON_REQSBAD_APPVISIBLE_MAINHIDDEN;
                        else
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSON_REQSBAD_APPVISIBLE_MAINVISIBLE;

                    } else {
                        if (!appState.isAppVisible())
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSON_REQSOK_APPHIDDEN;
                        else if (!appState.isMainActvVisible())
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSON_REQSOK_APPVISIBLE_MAINHIDDEN;
                        else
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSON_REQSOK_APPVISIBLE_MAINVISIBLE;
                    }
                }
                //***  GPS OFF
                else {
                    if (!areRequirementsOk()) {
                        if (!appState.isAppVisible())
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSOFF_REQSBAD_APPHIDDEN;
                        else if (!appState.isMainActvVisible())
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSOFF_REQSBAD_APPVISIBLE_MAINHIDDEN;
                        else
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSOFF_REQSBAD_APPVISIBLE_MAINVISIBLE;

                    } else {
                        if (!appState.isAppVisible())
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSOFF_REQSOK_APPHIDDEN;
                        else if (!appState.isMainActvVisible())
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSOFF_REQSOK_APPVISIBLE_MAINHIDDEN;
                        else
                            return ETrackingStatus.TRACKOFF_ORDERNOW_GPSOFF_REQSOK_APPVISIBLE_MAINVISIBLE;
                    }
                }
            }
        }
    }

    private boolean areRequirementsOk() {
        return appState.hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION) &&
                appState.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) &&
                appState.isRodoAccepted();
    }
}

//    private enum EAppVisibilityStatus {
//        APPHIDDEN(100),
//        APPVISIBLE_MAINHIDDEN(200),
//        APPVISIBLE_MAINVISIBLE(300);
//        
//        @Getter int v;
//        private EAppVisibilityStatus(int value) {
//            v = value;
//        }
//    }
//
//    private enum ETrackingStatus {
//        //* TRACKING ON
//        // .................................................
//        //** GPS ON
//        //**** REQUIREMENTS OK
//        TRACKON_GPSON_REQSOK,
//
//        //**** REQUIREMENTS MISSING
//        TRACKON_GPSON_REQSBAD,
//
//        //**   GPS OFF
//        //***  NET OFF
//        //**** REQUIREMENTS MISSING
//        // =================================================================
//        TRACKON_GPSOFF_NETOFF_REQSBAD,
//
//        //**** REQUIREMENTS OK
//        TRACKON_GPSOFF_NETOFF_REQSOK,
//
//        //***  NET ON
//        //**** REQUIREMENTS MISSING
//        TRACKON_GPSOFF_NETON_REQSBAD,
//
//        //**** REQUIREMENTS OK
//        TRACKON_GPSOFF_NETON_REQSOK,
//
//
//        //* TRACKING OFF
//        //.................................................
//        //**  ORDER NOT UNDER WAY
//        TRACKOFF_ORDEROFF,
//
//        //**   ORDER UNDER WAY
//        //***  GPS ON
//        //**** REQUIREMENTS MISSING
//        TRACKOFF_ORDERNOW_GPSON_REQSBAD,
//
//        //**** REQUIREMENTS OK
//        TRACKOFF_ORDERNOW_GPSON_REQSOK,
//
//        //***  GPS OFF
//        //**** REQUIREMENTS MISSING
//        TRACKOFF_ORDERNOW_GPSOFF_REQSBAD,
//
//        //**** REQUIREMENTS OK
//        TRACKOFF_ORDERNOW_GPSOFF_REQSOK;
//    }
//
//    /**
//     * @param problems here problems passed to {@link Info} by {@link MainLoop} should be passed.
//     * @return Must return sum of one {@link ETrackingStatus} and one {@link EAppVisibilityStatus}
//     */
//    private ETrackingStatus pickTrackingStatus() {
//
//        //* TRACKING ON
//        // .................................................
//        if (appState.isTrackingOn()) {
//
//            //**   GPS ON
//            if (appState.isGpsOn()) {
//                if (areRequirementsOk())
//                    return ETrackingStatus.TRACKON_GPSON_REQSOK;
//                else
//                    return ETrackingStatus.TRACKON_GPSON_REQSBAD;
//            }
//
//            //**   GPS OFF
//            else {
//                //***  NET ON
//                if (appState.isNetAvailable()) {
//                    if (!areRequirementsOk())
//                        return ETrackingStatus.TRACKON_GPSOFF_NETOFF_REQSBAD;
//                    else
//                        return ETrackingStatus.TRACKON_GPSOFF_NETOFF_REQSOK;
//                }
//                //***  NET OFF
//                else {
//                    if (!areRequirementsOk())
//                        return ETrackingStatus.TRACKON_GPSOFF_NETON_REQSBAD;
//                    else
//                        return ETrackingStatus.TRACKON_GPSOFF_NETON_REQSOK;
//                }
//            }
//        }
//
//        //* TRACKING OFF
//        //.................................................
//        else {
//            //**  ORDER NOT UNDER WAY
//            if (!appState.isOrderUnderWay()) {
//                return ETrackingStatus.TRACKOFF_ORDEROFF;
//            }
//
//            //**   ORDER UNDER WAY
//            else {
//                //***  GPS ON
//                if (appState.isGpsOn()) {
//                    if (!areRequirementsOk())
//                        return ETrackingStatus.TRACKOFF_ORDERNOW_GPSON_REQSBAD;
//                    else
//                        return ETrackingStatus.TRACKOFF_ORDERNOW_GPSON_REQSOK;
//                }
//                //***  GPS OFF
//                else {
//                    if (!areRequirementsOk())
//                        return ETrackingStatus.TRACKOFF_ORDERNOW_GPSOFF_REQSBAD;
//                    else
//                        return ETrackingStatus.TRACKOFF_ORDERNOW_GPSOFF_REQSOK;
//                }
//            }
//        }
//    }
//
//    @NotNull
//    private EAppVisibilityStatus getAppVisibilityStatus() {
//        if (!appState.isAppVisible())
//            return EAppVisibilityStatus.APPHIDDEN;
//        else if (!appState.isMainActvVisible())
//            return EAppVisibilityStatus.APPVISIBLE_MAINHIDDEN;
//        else
//            return EAppVisibilityStatus.APPVISIBLE_MAINVISIBLE;
//    }