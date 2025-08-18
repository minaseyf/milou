package com.milou.ui;

import com.milou.model.User;
import com.milou.service.*;

import java.util.*;

public class ConsoleUI {
    private final Scanner scn = new Scanner(System.in);
    private final AuthService auth = new AuthService();
    private final MailService mail = new MailService();

    public void run() {
        HibernateUtil.init();
        try {
            System.out.println("Welcome To Milou Email Service!");
            while (true) {
                System.out.print("[L]ogin, [S]ign up: ");
                String input = readLine();
                if (equalsAny(input, "l", "login")) {
                    User u = doLogin();
                    afterLogin(u);
                } else if (equalsAny(input, "s", "sign up", "signup")) {
                    doSignup();
                    System.out.println("Your new account is created. \nGo ahead and login!\n");
                } else {
                    System.out.println("Invalid choice. Please choose from the options given!");
                }
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private User doLogin() {
        while (true) {
            try {
                System.out.print("Email: \n");
                String email = readLine();
                System.out.print("Password: \n");
                String pass = readLine();
                User u = auth.login(email, pass);
                System.out.println("\nWelcome back, " + u.getName() + "!\n");
                showUnread(u);
                return u;
            } catch (AppException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private void doSignup() {
        while (true) {
            try {
                System.out.print("Name:\n");
                String name = readLine();
                System.out.print("Email:\n");
                String email = readLine();
                System.out.print("Password:\n");
                String pass = readLine();
                auth.signup(name, email, pass);
                return;
            } catch (AppException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private void afterLogin(User u) {
        while (true) {
            System.out.print("[S]end, [V]iew, [R]eply, [F]orward: \n");
            String cmd = readLine();
            try {
                if (equalsAny(cmd, "s", "send")) {
                    doSend(u);
                } else if (equalsAny(cmd, "v", "view")) {
                    doView(u);
                } else if (equalsAny(cmd, "r", "reply")) {
                    doReply(u);
                } else if (equalsAny(cmd, "f", "forward")) {
                    doForward(u);
                } else {
                    System.out.println("Invalid choice. Please choose from the options given!");
                }
            } catch (AppException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private void doSend(User u) {
        System.out.print("Recipient(s): \n");
        List<String> recips = parseEmails(readLine());
        System.out.print("Subject: \n");
        String subject = readLine();
        System.out.print("Body:\n");
        String body = readParagraph();
        String code = mail.send(u, recips, subject, body);
        System.out.println("Successfully sent your email.\nCode: " + code);
    }

    private void doView(User u) {
        System.out.print("[A]ll emails, [U]nread emails, [S]ent emails, Read by [C]ode: \n");
        String sub = readLine();
        if (equalsAny(sub, "a", "all")) {
            System.out.println("All Emails:");
            mail.listAll(u).forEach(System.out::println);
        } else if (equalsAny(sub, "u", "unread")) {
            System.out.println("Unread Emails:");
            mail.listUnread(u).forEach(System.out::println);
        } else if (equalsAny(sub, "s", "sent")) {
            System.out.println("Sent Emails:");
            mail.listSent(u).forEach(System.out::println);
        } else if (equalsAny(sub, "c", "code")) {
            System.out.print("Code: \n");
            String code = readLine();
            String out = mail.readByCode(u, code);
            System.out.println(out);
        }
    }

    private void doReply(User u) {
        System.out.print("Code: \n");
        String code = readLine();
        System.out.print("Body: \n");
        String body = readParagraph();
        String out = mail.reply(u, code, body);
        System.out.println(out);
    }

    private void doForward(User u) {
        System.out.print("Code: \n");
        String code = readLine();
        System.out.print("Recipient(s):  \n");
        List<String> recips = parseEmails(readLine());
        String out = mail.forward(u, code, recips);
        System.out.println(out);
    }

    private void showUnread(User u) {
        List<String> unread = mail.listUnread(u);
        System.out.println("Unread Emails:\n");
        if (!unread.isEmpty()) {
            System.out.println(unread.size() + " unread emails:");
            unread.forEach(System.out::println);
        }
    }

    private boolean equalsAny(String s, String... opts) {
        String x = s == null ? "" : s.trim().toLowerCase();
        for (String o : opts)
            if (x.equals(o))
                return true;
        return false;
    }

    private List<String> parseEmails(String line) {
        String[] parts = line.split(",");
        List<String> res = new ArrayList<>();
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty())
                res.add(t);
        }
        return res;
    }

    private String readLine() {
        return scn.nextLine();
    }

    private String readParagraph() {
        return scn.nextLine();
    }
}
