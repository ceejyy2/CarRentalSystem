import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LogIn {
    private JPanel mainPanel;
    private JTextField txtUserName;
    private JButton btnLogIn;
    private JButton btnCancel;
    private JPasswordField txtPassword;

    public LogIn() {
        btnLogIn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String user = txtUserName.getText().trim();
                String password = new String(txtPassword.getPassword()).trim();

                if (user.equals("")) {
                    JOptionPane.showMessageDialog(null, "Please enter a username!");
                    return;
                }

                if (password.equals("")) {
                    JOptionPane.showMessageDialog(null, "Please enter a password!");
                    return;
                }

                if (user.equalsIgnoreCase("admin")) {
                    if (password.equals("123")) {
                        SwingUtilities.getWindowAncestor(btnLogIn).dispose();
                        Admin.showAdmin();
                    } else {
                        JOptionPane.showMessageDialog(null, "Incorrect password for admin!");
                    }
                } else if (user.equalsIgnoreCase("cashier")) {
                    if (password.equals("123")) {
                        SwingUtilities.getWindowAncestor(btnLogIn).dispose();
                        User.showUser();
                    } else {
                        JOptionPane.showMessageDialog(null, "Incorrect password for cashier!");
                    }
                } else if (user.equalsIgnoreCase("owner")) {
                    if (password.equals("owner")) {
                        SwingUtilities.getWindowAncestor(btnLogIn).dispose();
                        User.showUser();
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Unknown username! Use 'admin' or 'cashier'.");
                }
            }
        });

        btnCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("CAR RENTAL LOGIN");
        LogIn myForm = new LogIn();

        frame.setContentPane(myForm.mainPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(350, 350);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}