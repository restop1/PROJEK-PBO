package perpustakaanpro;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class EmailNotifier {
    
    private static final String SMTP_HOST = "smtp.gmail.com"; // Ganti dengan SMTP provider Anda
    private static final String SMTP_PORT = "587";
    private static final String EMAIL_FROM = "your-email@gmail.com"; // Ganti dengan email Anda
    private static final String EMAIL_PASSWORD = "your-password"; // Ganti dengan password atau app password
    
    public static void sendNotification(String toEmail, String subject, String message) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL_FROM, EMAIL_PASSWORD);
            }
        });
        
        try {
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(EMAIL_FROM));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            msg.setSubject(subject);
            msg.setText(message);
            
            Transport.send(msg);
            System.out.println("Email sent successfully to " + toEmail);
        } catch (MessagingException e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }
    
    public static void sendPeminjamanNotification(String email, String namaAnggota, String judulBuku, String tanggalKembali) {
        String subject = "Peminjaman Buku - Pinjam.in Library";
        String message = "Halo " + namaAnggota + ",\n\n" +
                        "Anda telah meminjam buku: " + judulBuku + "\n" +
                        "Tanggal pengembalian: " + tanggalKembali + "\n\n" +
                        "Harap kembalikan tepat waktu.\n\n" +
                        "Salam,\nPinjam.in Library";
        sendNotification(email, subject, message);
    }
    
    public static void sendPengembalianReminder(String email, String namaAnggota, String judulBuku, int hariTersisa) {
        String subject = "Pengingat Pengembalian Buku - Pinjam.in Library";
        String message = "Halo " + namaAnggota + ",\n\n" +
                        "Buku yang Anda pinjam: " + judulBuku + "\n" +
                        "Tersisa " + hariTersisa + " hari lagi untuk pengembalian.\n\n" +
                        "Salam,\nPinjam.in Library";
        sendNotification(email, subject, message);
    }
}