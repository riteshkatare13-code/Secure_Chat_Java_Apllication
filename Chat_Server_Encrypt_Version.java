import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.net.*;

public class Chat_Server_Encrypt_Version extends JFrame {
    JPanel chatPanel;
    JTextField msgInput;
    DataOutputStream dos;
    DataInputStream dis;
    ServerSocket ss;
    Socket s;

    public Chat_Server_Encrypt_Version() {
        setTitle("WhatsApp Server - 2026 Admin");
        setSize(450, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(11, 20, 26)); // WhatsApp Dark BG

        // 1. Chat History Panel
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(new Color(11, 20, 26));
        
        JScrollPane scroll = new JScrollPane(chatPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // 2. Bottom Input Bar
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
        send.setForeground(new Color(37, 211, 102)); // WhatsApp UFO Green
        send.setBorderPainted(false);
        send.setContentAreaFilled(false);
        send.addActionListener(e -> sendMessage());

        footer.add(msgInput, BorderLayout.CENTER);
        footer.add(send, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
        startServer();
    }

    private void addMessage(String text, boolean isSent) {
        JPanel row = new JPanel(new FlowLayout(isSent ? FlowLayout.RIGHT : FlowLayout.LEFT));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(1000, 45));

        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Green for "You" (Sent), Grey for "Client" (Received)
                g2.setColor(isSent ? new Color(0, 92, 75) : new Color(32, 44, 51));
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
        
        // Auto-scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = ((JScrollPane)getContentPane().getComponent(0)).getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private void startServer() {
        new Thread(() -> {
            try {
                ss = new ServerSocket(3000);
                SwingUtilities.invokeLater(() -> addMessage("System: Waiting for client...", false));
                s = ss.accept();
                dis = new DataInputStream(s.getInputStream());
                dos = new DataOutputStream(s.getOutputStream());
                SwingUtilities.invokeLater(() -> addMessage("System: Client Connected!", false));

                while (true) {
                    String encryptedMsg = dis.readUTF();
                    String decryptedMsg = AESUtil.decrypt(encryptedMsg);
                    SwingUtilities.invokeLater(() -> addMessage(decryptedMsg, false));
                }
            } catch (Exception e) { 
                SwingUtilities.invokeLater(() -> addMessage("System: Connection Lost", false));
            }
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

    public static void main(String[] args) { new Chat_Server_Encrypt_Version(); }
}