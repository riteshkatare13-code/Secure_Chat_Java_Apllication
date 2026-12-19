import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.net.*;

public class Chat_Client_Encrypt_Version extends JFrame {
    JPanel chatPanel;
    JTextField msgInput;
    DataOutputStream dos;
    DataInputStream dis;

    public Chat_Client_Encrypt_Version() {
        setTitle("WhatsApp - 2026");
        setSize(450, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(11, 20, 26));

        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(new Color(11, 20, 26));
        
        JScrollPane scroll = new JScrollPane(chatPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setBackground(new Color(32, 44, 51));
        footer.setBorder(new EmptyBorder(10, 10, 10, 10));

        msgInput = new JTextField();
        msgInput.setBackground(new Color(42, 57, 66));
        msgInput.setForeground(Color.WHITE);
        msgInput.setCaretColor(Color.WHITE);
        msgInput.setBorder(new EmptyBorder(5, 10, 5, 10));
        msgInput.setFont(new Font("SansSerif", Font.PLAIN, 15));

        JButton send = new JButton("Send");
        send.setFont(new Font("SansSerif", Font.BOLD, 18));
        send.setForeground(new Color(0, 168, 132)); // WhatsApp Green
        send.setBorderPainted(false);
        send.setContentAreaFilled(false);
        send.addActionListener(e -> sendMessage());

        footer.add(msgInput, BorderLayout.CENTER);
        footer.add(send, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        connectToServer();
        setVisible(true);
    }

    private void addMessage(String text, boolean isSent) {
        JPanel row = new JPanel(new FlowLayout(isSent ? FlowLayout.RIGHT : FlowLayout.LEFT));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(1000, 45)); // Prevent vertical stretching

        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSent ? new Color(0, 92, 75) : new Color(32, 44, 51)); // Sent vs Received Colors
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setForeground(Color.WHITE);
        label.setBorder(new EmptyBorder(8, 12, 8, 12));
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));

        row.add(label);
        chatPanel.add(row);
        chatPanel.revalidate();
        
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = ((JScrollPane)getContentPane().getComponent(0)).getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private void connectToServer() {
        new Thread(() -> {
            try {
                Socket s = new Socket("localhost", 3000);
                dis = new DataInputStream(s.getInputStream());
                dos = new DataOutputStream(s.getOutputStream());
                while (true) {
                    String encryptedMsg = dis.readUTF();
                    String decryptedMsg = AESUtil.decrypt(encryptedMsg);
                    SwingUtilities.invokeLater(() -> addMessage(decryptedMsg, false));
                }
            } catch (Exception e) { addMessage("Connection Error", false); }
        }).start();
    }

    private void sendMessage() {
    String msg = msgInput.getText().trim();
    if (!msg.isEmpty() && dos != null) {
        try {
            System.out.println("PLAIN TEXT  : " + msg);

            String encryptedMsg = AESUtil.encrypt(msg);
            System.out.println("ENCRYPTED  : " + encryptedMsg);

            dos.writeUTF(encryptedMsg);
            addMessage(msg, true);
            msgInput.setText("");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
    public static void main(String[] args) { new Chat_Client_Encrypt_Version(); }
}