package com.setgreen.services.mail;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.setgreen.config.AppProperties;

/**
 * Sends the invitation and password reset emails. SMTP is configured with the standard
 * {@code spring.mail.*} properties. When no mail server is configured (local development) the
 * email is written to the log instead.
 */
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final AppProperties properties;

    public MailService(ObjectProvider<JavaMailSender> mailSender, AppProperties properties) {
        this.mailSender = mailSender;
        this.properties = properties;
    }

    /**
     * Emails an invitation link that signs the user in once with a one-time password.
     *
     * @throws MailException if the email could not be sent
     */
    public void sendInvite(String email, String oneTimePassword) {
        String link = frontendUrl() + "verify/login?u=" + encode(email) + "&p=" + encode(oneTimePassword);
        send(email, "Invite to schedule games",
                "You have been invited to join the SET-Green soccer scheduling system.\n"
                        + "Follow this link to finish the sign up process: " + link);
    }

    /** Emails a password reset link. */
    public void sendPasswordReset(String email, String token) {
        String link = frontendUrl() + "resetPassword?pwd=" + encode(token);
        send(email, "Soccer Scheduling Forgotten Password",
                "A request to change your password has been received. If you did not send this request, "
                        + "you may safely ignore this email.\n\nClick this link to reset your password:\n" + link);
    }

    private void send(String to, String subject, String text) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null || (sender instanceof JavaMailSenderImpl impl && !StringUtils.hasText(impl.getHost()))) {
            log.warn("No mail server configured (spring.mail.host). Email to {} not sent. Subject: {}\n{}",
                    to, subject, text);
            return;
        }
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(properties.mailFrom());
        msg.setTo(to);
        msg.setSubject(subject);
        msg.setText(text);
        sender.send(msg);
    }

    private String frontendUrl() {
        String url = properties.frontendUrl();
        return url.endsWith("/") ? url : url + "/";
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
