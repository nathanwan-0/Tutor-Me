package com.example.tutorme.network;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * MailSender is responsible for sending emails asynchronously using SMTP.
 */
public class MailSender {

    private final String user;
    private final String password;
    private final ExecutorService executorService;

    /**
     * Constructs a MailSender with the specified email credentials.
     *
     * @param user     The email address of the sender.
     * @param password The password or app-specific password of the sender's email.
     */
    public MailSender(String user, String password) {
        this.user = user;
        this.password = password;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Sends an email asynchronously to the specified recipient.
     *
     * @param to          The recipient's email address.
     * @param subject     The subject of the email.
     * @param messageBody The body content of the email, in HTML format.
     */
    public void sendMail(final String to, final String subject, final String messageBody) {
        executorService.execute(() -> {
            Properties props = setupMailProperties();
            Session session = createMailSession(props);

            try {
                Message message = createMessage(session, to, subject, messageBody);
                Transport.send(message);
            } catch (MessagingException e) {
                System.err.println("Failed to send email: " + e.getMessage());
            }
        });
    }

    /**
     * Sets up mail properties for the SMTP server configuration.
     *
     * @return A Properties object with SMTP settings.
     */
    private Properties setupMailProperties() {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        return props;
    }

    /**
     * Creates a mail session with authentication for sending emails.
     *
     * @param props The Properties object containing SMTP settings.
     * @return A Session object with SMTP authentication.
     */
    private Session createMailSession(Properties props) {
        return Session.getInstance(props, new javax.mail.Authenticator() {
            protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
                return new javax.mail.PasswordAuthentication(user, password);
            }
        });
    }

    /**
     * Creates a MIME email message.
     *
     * @param session     The mail session.
     * @param to          The recipient's email address.
     * @param subject     The subject of the email.
     * @param messageBody The body content of the email, in HTML format.
     * @return A Message object representing the email.
     * @throws MessagingException If a messaging error occurs while creating the message.
     */
    private Message createMessage(Session session, String to, String subject, String messageBody) throws MessagingException {
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(user));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);
        message.setContent(messageBody, "text/html");
        return message;
    }
}
