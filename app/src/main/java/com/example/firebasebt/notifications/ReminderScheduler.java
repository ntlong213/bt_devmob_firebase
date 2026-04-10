package com.example.firebasebt.notifications;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.firebasebt.FirebaseCinemaApp;
import com.example.firebasebt.MyTicketsActivity;
import com.example.firebasebt.R;

public final class ReminderScheduler {

    private ReminderScheduler() {
    }

    /**
     * Hiển thị thông báo đặt vé thành công ngay lập tức
     */
    public static void showInstantNotification(Context context, String movieTitle, String theaterName) {
        Intent intent = new Intent(context, MyTicketsActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, FirebaseCinemaApp.CHANNEL_PUSH)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Đặt vé thành công!")
                .setContentText("Bạn đã đặt vé phim " + movieTitle + " tại " + theaterName + ". Nhấn để xem vé.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(context).notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    /**
     * Hẹn giờ nhắc nhở trước khi phim chiếu
     */
    public static void schedule(Context context, String ticketId, String movieTitle,
                                String theaterName, long showtimeMillis) {
        // Nhắc trước 30 phút
        long remindAt = showtimeMillis - (30L * 60L * 1000L);
        
        // Nếu đã qua thời gian nhắc, hoặc chỉ còn dưới 1 phút nữa là chiếu, 
        // thì nhắc sau 5 giây để test
        if (remindAt < System.currentTimeMillis()) {
            remindAt = System.currentTimeMillis() + 5_000L;
        }

        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(ReminderReceiver.EXTRA_TICKET_ID, ticketId);
        intent.putExtra(ReminderReceiver.EXTRA_MOVIE_TITLE, movieTitle);
        intent.putExtra(ReminderReceiver.EXTRA_THEATER_NAME, theaterName);

        int requestCode = Math.abs(ticketId.hashCode());
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, remindAt, pendingIntent);
        }
    }
}
