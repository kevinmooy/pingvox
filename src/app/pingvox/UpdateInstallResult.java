package app.pingvox;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.widget.Toast;

public final class UpdateInstallResult extends BroadcastReceiver {
    static final String ACTION="app.pingvox.UPDATE_INSTALL_RESULT";
    static Intent confirmation;
    @Override public void onReceive(Context context,Intent result) {
        if (!ACTION.equals(result.getAction())) return;
        int status=result.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);
        if(status==PackageInstaller.STATUS_PENDING_USER_ACTION) {
            confirmation=result.getParcelableExtra(Intent.EXTRA_INTENT,Intent.class);
            Toast.makeText(context,InterfaceText.label(context.getSharedPreferences("prefs",0).getString("language","en"),"Konfirmasi instalasi Android"),Toast.LENGTH_LONG).show();
            if(MainActivity.resumedUpdateActivity!=null) MainActivity.resumedUpdateActivity.continueUpdateConfirmation();
        } else {
            confirmation=null;
            MainActivity.updateInstallFinished();
            if(status!=PackageInstaller.STATUS_SUCCESS && status!=PackageInstaller.STATUS_FAILURE_ABORTED)
                Toast.makeText(context,InterfaceText.label(context.getSharedPreferences("prefs",0).getString("language","en"),"Android tidak dapat memasang update."),Toast.LENGTH_LONG).show();
        }
    }
}
