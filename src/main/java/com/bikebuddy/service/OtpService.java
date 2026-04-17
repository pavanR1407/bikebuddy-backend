package com.bikebuddy.service;

import com.bikebuddy.entity.User;
import com.bikebuddy.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private final Map<String, long[]>  otpStore = new ConcurrentHashMap<>();
    private final Map<String, String>  otpMap   = new ConcurrentHashMap<>();

    public OtpService(UserRepository userRepository, JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.mailSender     = mailSender;
    }

    private String generateOtp() {
        return String.format("%06d", new Random().nextInt(999999));
    }

    // Save user synchronously, send email asynchronously
    public void sendOtp(String name, String phone, String email) {
        User user = userRepository.findByEmail(email).orElse(new User(name, phone, email));
        user.setName(name);
        user.setPhone(phone);
        user.setVerified(false);
        userRepository.save(user);

        String otp    = generateOtp();
        long   expiry = System.currentTimeMillis() + 5 * 60 * 1000;
        otpMap.put(email, otp);
        otpStore.put(email, new long[]{ expiry });

        // Send email on a separate thread so the API responds immediately
        sendEmailAsync(email, otp);
    }

    @Async
    public void sendEmailAsync(String email, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Your BikeBuddy OTP");
            message.setText(
                "Hello,\n\n" +
                "Your BikeBuddy OTP is: " + otp + "\n\n" +
                "Valid for 5 minutes. Do not share it.\n\n" +
                "BikeBuddy Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Email send failed: " + e.getMessage());
        }
    }

    public boolean verifyOtp(String email, String otp) {
        String storedOtp = otpMap.get(email);
        long[] expiryArr = otpStore.get(email);
        if (storedOtp == null || expiryArr == null)    return false;
        if (System.currentTimeMillis() > expiryArr[0]) return false;
        if (!storedOtp.equals(otp))                    return false;

        otpMap.remove(email);
        otpStore.remove(email);

        userRepository.findByEmail(email).ifPresent(user -> {
            user.setVerified(true);
            userRepository.save(user);
        });
        return true;
    }
}
