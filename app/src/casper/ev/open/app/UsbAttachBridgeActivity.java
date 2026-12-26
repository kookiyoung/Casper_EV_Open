package casper.ev.open.app;

import android.app.Activity;
import android.content.Intent;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;

/**
 * Headless USB_DEVICE_ATTACHED receiver activity matching only 1d6b:0104 (Galaxy S9 HUD ACM).
 * Triggers HudBridgeService connection immediately and finishes with zero UI/animation so
 * the active Gen5W Home or Wireless Android Auto screen is never obscured.
 */
public class UsbAttachBridgeActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            Intent intent = getIntent();
            if (intent != null && UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(intent.getAction())) {
                UsbDevice dev = (UsbDevice) intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                if (dev != null && HudUsbHost.isTargetPureAcm(dev)) {
                    HudBridgeService.onUsbAttachedFromFilter(this, dev);
                }
            }
        } catch (Throwable ignored) {
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
