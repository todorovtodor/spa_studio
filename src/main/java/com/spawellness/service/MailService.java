package com.spawellness.service;

import com.spawellness.model.Appointment;
import com.spawellness.enums.AppointmentStatus;
import com.spawellness.model.SpaStudio;
import com.spawellness.model.Specialist;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private final JavaMailSender mailSender;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendReminderEmail(Appointment appointment) {
        SimpleMailMessage message = new SimpleMailMessage();

        String email = appointment.getCustomer().getEmail();
        String customerName = appointment.getCustomer().getName();
        String serviceName = appointment.getService().getName();
        String dateTime = appointment.getStartDateTime().toString();
        Specialist specialist = appointment.getSpecialist();
        String specialistName = specialist.getName();
        String profession = specialist.getProfession().getName();
        SpaStudio spaStudio = specialist.getSpaStudio();
        String spaStudioName = spaStudio.getName();
        String spaStudioAddress = spaStudio.getAddress();

        message.setTo(email);
        message.setSubject("Напомняне за вашата резервация");
        message.setText("Здравейте, " + customerName + "!\n\n" +
                "Това е напомняне, че имате резервация за " + serviceName.toLowerCase() +
                " на " + dateTime + " в спа център " + spaStudioName + " на адрес " + spaStudioAddress +
                " при " + profession.toLowerCase() + " " + specialistName +
                ".\n\nОчакваме Ви!\n\nSpaServices");
        mailSender.send(message);
    }

    public void sendAppointmentConfirmationEmail(Appointment appointment) {
        if (appointment.getCustomer() == null) {
            return;
        }

        String customerEmail = appointment.getCustomer().getEmail();
        String customerName = appointment.getCustomer().getName();
        String serviceName = appointment.getService().getName().toLowerCase();
        Specialist specialist = appointment.getSpecialist();
        String specialistName = specialist.getName();
        String dateTime = appointment.getStartDateTime().toString();
        SpaStudio spaStudio = specialist.getSpaStudio();
        String spaStudioName = spaStudio.getName();
        String spaStudioAddress = spaStudio.getAddress();
        String profession = specialist.getProfession().getName();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(customerEmail);

        if(appointment.getStatus().equals(AppointmentStatus.APPROVED)) {
            message.setSubject("Потвърждение на резервация");
            message.setText("Здравейте, " + customerName + "!\n\n" +
                    "Вашата резервация за " + serviceName + " на " + dateTime +
                    " в спа център " + spaStudioName + " на адрес " + spaStudioAddress +
                    " беше потвърдена от " + profession.toLowerCase() + " " + specialistName + ".\n\n" +
                    "Очакваме Ви!\n\nSpaServices");
        }
        if(appointment.getStatus().equals(AppointmentStatus.REJECTED)) {
            message.setSubject("Отказана резервация");
            message.setText("Здравейте, " + customerName + "!\n\n" +
                    "Вашата резервация за " + serviceName + " на " + dateTime +
                    " в спа център " + spaStudioName + " на адрес " + spaStudioAddress +
                    " беше отказана от " + profession.toLowerCase() + " " + specialistName + ".\n\n" +
                    "\n\nSpaServices");
        }
        if(appointment.getStatus().equals(AppointmentStatus.CANCELLED)) {
            message.setSubject("Отменена резервация");
            message.setText("Здравейте, " + customerName + "!\n\n" +
                    "Вашата резервация за " + serviceName + " на " + dateTime +
                    " в спа център " + spaStudioName + " на адрес " + spaStudioAddress +
                    " беше отменена.\n\n" +
                    "\n\nSpaServices");
        }

        mailSender.send(message);
    }

    public void sendForgotPasswordEmail(String email, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Възстановяване на парола");
        message.setText("Здравейте,\n\n" +
                "Получихме заявка за възстановяване на парола за вашия акаунт.\n" +
                "Ако това сте вие, моля натиснете следния линк, за да изберете нова парола:\n\n" +
                resetLink + "\n\n" +
                "Ако не сте заявявали смяна на паролата, моля игнорирайте този имейл.\n\n" +
                "Поздрави,\nSpaServices");
        mailSender.send(message);
    }
}
