/*
 * rtlv4_tcp_andro is a library that uses libusb and librtlsdr to
 * turn your Realtek RTL2832 based DVB dongle into a SDR receiver.
 * It independently implements the rtl-tcp API protocol for native Android usage.
 * Copyright (C) 2022 by Signalware Ltd <driver@sdrtouch.com>
 *
 * This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package leon.rtlv4_tcp_andro.rtlsdr;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Pair;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import leon.rtlv4_tcp_andro.core.SdrTcpArguments;
import leon.rtlv4_tcp_andro.core.devices.SdrDevice;
import leon.rtlv4_tcp_andro.core.devices.SdrDevice.OnStatusListener;
import leon.rtlv4_tcp_andro.tools.Check;
import leon.rtlv4_tcp_andro.tools.Log;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

import leon.rtlv4_tcp_andro.R;

public class BinaryRunnerService extends Service {
    public static final String ACTION_SDR_DEVICE_ATTACHED = "leon.rtlv4_tcp_andro.rtlsdr.SDR_DEVICE_ATTACHED";
    public static final String ACTION_SDR_DEVICE_DETACHED = "leon.rtlv4_tcp_andro.rtlsdr.SDR_DEVICE_DETACHED";
    public static final String EXTRA_DEVICE_NAME = "deviceName";
    public static final String EXTRA_SUPPORTED_TCP_CMDS = "supportedTcpCommands";

	private static final String TAG = "leon.rtlv4_tcp_andro";
	private final static int ONGOING_NOTIFICATION_ID = 438903919; // random id
    private static final String NOTIFICATION_CHANNEL_ID = "rtl_sdr_driver";

	private PowerManager.WakeLock wl = null;

	private final IBinder mBinder = new LocalBinder();
	private boolean isRunning = false;
	private SdrDevice thisSdrDevice = null;
	private final Set<StatusCallback> statusCallbacks = new HashSet<>();
	private final Queue<Pair<SdrDevice, SdrTcpArguments>> workQueue = new LinkedList<>();

	@Override
	public IBinder onBind(Intent arg0) {
		return mBinder;
	}

	@Override
	public int onStartCommand(Intent intent, int flags, int startId) {
		startWithDevice();
		return START_STICKY;
	}

    @Override
    public void onDestroy() {
        try {
            if (wl != null) {
                wl.release();
                wl = null;
            }
        } catch (Throwable ignored) {}
        super.onDestroy();
    }

	private void addWork(SdrDevice sdrDevice, SdrTcpArguments arguments) {
		synchronized (workQueue) {
			Log.appendLine("Queueing");
			workQueue.add(new Pair<>(sdrDevice, arguments));
		}
	}

	private void startWithDevice() {
		Pair<SdrDevice, SdrTcpArguments> pair;
		synchronized (workQueue) {
			pair = workQueue.poll();
		}
		if (pair == null) {
			announceNotRunning();
			statusCallbacks.clear();
			stopSelf();
		} else {
			if (isRunning) Log.appendLine("Restarting");
			thisSdrDevice = pair.first;
			SdrTcpArguments sdrTcpArguments = pair.second;
			Log.appendLine("Arguments " + sdrTcpArguments);

			Check.isNotNull(thisSdrDevice);
			Check.isNotNull(sdrTcpArguments);
			announceRunning(thisSdrDevice);
            startForeground();
			thisSdrDevice.addOnStatusListener(onStatusListener);
			thisSdrDevice.openAsync(sdrTcpArguments);
		}
	}

	private void startForeground() {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel notificationChannel = new NotificationChannel(
                    NOTIFICATION_CHANNEL_ID, "Device driver notifications",
                    NotificationManager.IMPORTANCE_LOW
            );

            // Configure the notification channel.
            notificationChannel.setDescription("When rtl-sdr driver is active");
            notificationChannel.enableVibration(false);
            notificationManager.createNotificationChannel(notificationChannel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
				.setAutoCancel(false)
				.setOngoing(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(getText(R.string.app_name))
                .setContentText("RTL-SDR driver running");

        startForeground(ONGOING_NOTIFICATION_ID, builder.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
	}

	private final OnStatusListener onStatusListener = new OnStatusListener() {
		@Override
		public void onOpen(SdrDevice sdrDevice) {
			Log.appendLine("The rtl-tcp implementation is running and is ready to accept clients");
			acquireWakeLock();
		}

		@Override
		public void onClosed(Throwable e) {
			if (e == null) {
				Log.appendLine("Successfully closed service");
			} else {
				Log.appendLine("Closed service due to exception " + e.getClass().getSimpleName() + ": " + e.getMessage());
			}

			Intent bIntent = new Intent(ACTION_SDR_DEVICE_DETACHED);
			bIntent.putExtra(EXTRA_DEVICE_NAME, thisSdrDevice.getName());
			sendBroadcast(bIntent);

			stopForeground(true);
			thisSdrDevice = null;

			try {
				if (wl != null) {
					wl.release();
                    wl = null;
					Log.appendLine("Wake lock released");
				}
			} catch (Throwable ignored) {}

			startWithDevice();
		}
	};

	private void acquireWakeLock() {
		try {
            if (wl != null) {
                wl.release();
            }
			wl = ((PowerManager)getSystemService(
					Context.POWER_SERVICE)).newWakeLock(
							PowerManager.PARTIAL_WAKE_LOCK,
							TAG+":sdr_driver_lock");
            wl.setReferenceCounted(false);
			wl.acquire();
			Log.appendLine("Acquired wake lock. Keeping CPU awake while streaming.");
		} catch (Throwable e) {e.printStackTrace();}
	}

	public void closeService() {
		if (isRunning) {
			Log.appendLine("Closing device");
			thisSdrDevice.close();
		}
	}

	public boolean isRunning() {
		return isRunning;
	}

	private void announceRunning(SdrDevice sdrDevice) {
		Log.appendLine("Starting service with device %s", sdrDevice.getName());
		isRunning = true;
		synchronized (statusCallbacks) {
			for (StatusCallback callback : statusCallbacks) callback.onServerRunning();
		}
	}

	private void announceNotRunning() {
		Log.appendLine("Closing service");
		isRunning = false;
		synchronized (statusCallbacks) {
			for (StatusCallback callback : statusCallbacks) callback.onServerNotRunning();
		}
	}

	public class LocalBinder extends Binder {
		public BinaryRunnerService getService() {
			return BinaryRunnerService.this;
		}

		public void registerCallback(StatusCallback callback) {
			synchronized (statusCallbacks) {
				statusCallbacks.add(callback);
				if (isRunning) callback.onServerRunning();
				else callback.onServerNotRunning();
			}
		}

		public void startWithDevice(SdrDevice sdrDevice, SdrTcpArguments sdrTcpArguments) {
			Check.isNotNull(sdrDevice);
			Check.isNotNull(sdrTcpArguments);
			addWork(sdrDevice, sdrTcpArguments);
			if (!isRunning) {
				Intent intent = new Intent(getApplicationContext(), BinaryRunnerService.class);
                ContextCompat.startForegroundService(getApplicationContext(), intent);
			} else {
				closeService();
			}
		}
	}

	public interface StatusCallback {
		void onServerRunning();
		void onServerNotRunning();
	}
}
