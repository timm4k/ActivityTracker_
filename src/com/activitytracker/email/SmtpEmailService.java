package com.activitytracker.email;

import com.activitytracker.exception.ValidationException;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import java.io.UnsupportedEncodingException;
import java.util.Properties;

public final class SmtpEmailService implements EmailService {

  private final Session session;
  private final String fromAddress;
  private final String fromName;

  public SmtpEmailService(String host, int port, String username, String password,
      boolean startTls, String fromName) {
    if (host == null || host.isBlank()) {
      throw new ValidationException("SMTP host is required");
    }
    if (username == null || username.isBlank()) {
      throw new ValidationException("SMTP username is required");
    }
    if (password == null || password.isBlank()) {
      throw new ValidationException("SMTP password is required");
    }

    this.fromAddress = username;
    this.fromName = fromName == null || fromName.isBlank() ? "ActivityTracker" : fromName;

    Properties props = new Properties();
    props.put("mail.smtp.host", host);
    props.put("mail.smtp.port", String.valueOf(port));
    props.put("mail.smtp.auth", "true");

    if (startTls) {
      props.put("mail.smtp.starttls.enable", "true");
    }

    this.session = Session.getInstance(props, new Authenticator() {
      @Override
      protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(username, password);
      }
    });
  }

  @Override
  public void send(String to, String subject, String body) {
    try {
      Message message = new MimeMessage(session);
      message.setFrom(new InternetAddress(fromAddress, fromName));
      message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
      message.setSubject(subject);
      message.setText(body);

      Transport.send(message);

    } catch (MessagingException | UnsupportedEncodingException ex) {
      throw new ValidationException("Failed to send email: " + ex.getMessage(), ex);
    }
  }

  @Override
  public void sendHtml(String to, String subject, String html, String textFallback) {
    try {
      Message message = new MimeMessage(session);
      message.setFrom(new InternetAddress(fromAddress, fromName));
      message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
      message.setSubject(subject);

      MimeBodyPart htmlPart = new MimeBodyPart();
      htmlPart.setContent(html, "text/html; charset=UTF-8");

      MimeBodyPart textPart = new MimeBodyPart();
      textPart.setText(textFallback == null ? "" : textFallback, "UTF-8");

      Multipart multipart = new MimeMultipart("alternative");
      multipart.addBodyPart(textPart);
      multipart.addBodyPart(htmlPart);

      message.setContent(multipart);

      Transport.send(message);

    } catch (MessagingException | UnsupportedEncodingException ex) {
      throw new ValidationException("Failed to send HTML email: " + ex.getMessage(), ex);
    }
  }
}