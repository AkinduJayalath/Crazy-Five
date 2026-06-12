package utils;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class EmailUtil {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String FROM_EMAIL = "Senuchamalka21@gmail.com";
    private static final String FROM_PASSWORD = "pxhc pezt blms yymw";

    public static boolean sendEmail(String to, String subject, String body) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);
            System.out.println("Email sent successfully to: " + to);
            return true;
        } catch (MessagingException e) {
            System.out.println("Email failed to: " + to);
            e.printStackTrace();
            return false;
        }
    }

    // Task 8: Order confirmation to client
    public static void sendOrderConfirmationEmail(String clientEmail, String clientName, int orderId, double total) {
        String subject = "Order Confirmation - GreenLoop";
        String body = "Dear " + clientName + ",\n\nThank you for your order!\n\n" +
                "Order ID: " + orderId + "\nTotal: Rs. " + total + "\n\nBest regards,\nGreenLoop Team";
        sendEmail(clientEmail, subject, body);
    }

    // Task 8: Order dispatched to client
    public static void sendOrderDispatchedEmail(String clientEmail, String clientName, int orderId) {
        String subject = "Order Dispatched - GreenLoop";
        String body = "Dear " + clientName + ",\n\nYour order #" + orderId + " has been dispatched!\n\nBest regards,\nGreenLoop Team";
        sendEmail(clientEmail, subject, body);
    }

    // Task 9: New assignment to delivery agent
    public static void sendNewAssignmentEmail(String agentEmail, String agentName, int orderId, String address, String phone) {
        String subject = "New Delivery Assignment - GreenLoop";
        String body = "Dear " + agentName + ",\n\nYou have been assigned a new delivery.\n\n" +
                "Order ID: " + orderId + "\nAddress: " + address + "\nPhone: " + phone +
                "\n\nBest regards,\nGreenLoop Team";
        sendEmail(agentEmail, subject, body);
    }
}