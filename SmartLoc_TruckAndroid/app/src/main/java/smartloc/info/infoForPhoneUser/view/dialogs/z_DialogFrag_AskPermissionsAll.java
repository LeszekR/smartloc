//package smartloc.info.infoForPhoneUser.view.dialogs;
//
//import android.view.View;
//
//import org.jetbrains.annotations.NotNull;
//
//import smartloc.exceptions.EProdException;
//import smartloc.exceptions.MException;
//import smartloc.info.infoForPhoneUser.controller.problems.EProblem;
//import smartloc.main.controller.main.AppState;
//import smartloc.main.controller.main.Main;
//
//public class z_DialogFrag_AskPermissionsAll extends DialogFrag {
//
//    public z_DialogFrag_AskPermissionsAll(
//            @NotNull Main main,
//            @NotNull AppState appState,
//            @NotNull Dialogs dialogs) {
//
//        super(main, appState, dialogs);
//    }
//
//    @NotNull
//    DialogParams makeDialogParams() {
////        return DialogParams.builder(
////                getString(R.string....))
////                .buttonYes(addButton(
////                        getString(R.string....),
////                        ...)
////                .build();
//        throw MException.get(EProdException.UNIMPLEMENTED_METHOD, "unimplemented");
//    }
//
//    @Override
//    protected void prepViewCustom(@NotNull View view) {
//        // does not need any special setting
//    }
//
//    private void dlgAskPermissionsAll(EProblem[] permissionProblems) {
//        //     THIS.askFixProblems(permissionProblem.dialogTxt, problems[permissionProblem]);
//
//        if (!appState.anyDontAskAgain()) {
//            //            dialogFragment = dialogFragm.newInstance(
////                    getResources().getString(R.string.permissions_explanation_dialog_message),
////                    getResources().getString(R.string.button_quit_smartloc),
////                    getResources().getString(R.string.permissions_explanation_dialog_positive_button_text)
////            );
////            dialogFragment.setPositiveButtonListener(v -> {
////                permissions.grantPermissions(activity, permissions.getMissingPermissions());
////                dialogFragment.dismiss();
////            });
////            dialogFragment.setNegativeButtonListener(v -> exitWithLocationSave(dialogFragment.getActivity()));
////
//////            dialogFragment.setCancelable(false);
////            dialogFragment.show(baseActivity.getSupportFragmentManager(), DIALOG_TAG);
//
//        } else {
////            dialogFragment = dialogFragm.newInstance(
////                    getResources().getString(R.string.disabled_permission_dialog_message),
////                    getResources().getString(R.string.button_quit_smartloc),
////                    getResources().getString(R.string.disabled_permission_positive_button_text)
////            );
////            dialogFragment.setPositiveButtonListener(v -> {
////                dialogFragment.dismiss();
////                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
////                        Uri.fromParts("package", getPackageName(), null));
////                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
////                startActivity(intent);
////            });
////            dialogFragment.setNegativeButtonListener(v -> exitWithLocationSave(dialogFragment.getActivity()));
////
//////            dialogFragment.setCancelable(false);
////            dialogFragment.show(baseActivity.getSupportFragmentManager(), DIALOG_TAG);
//        }
//    }
//
//}