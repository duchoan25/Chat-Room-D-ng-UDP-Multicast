package UDP;

import javax.swing.*;
import java.awt.*;
import java.net.*;

@SuppressWarnings("serial")
public class Client extends JFrame {
    private static final int PORT = 5000;

    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton;
    private String userName;
    private String roomName;
    private InetAddress group;
    private MulticastSocket socket;

    // Constructor chính
    @SuppressWarnings("deprecation")
    public Client(String userName, String roomName, String multicastIP) {
        this.userName = userName;
        this.roomName = roomName;

        setTitle("Chat Client - " + roomName + " (" + userName + ")");
        setSize(500, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---------- HEADER ----------
        JLabel header = new JLabel("Phòng: " + roomName + " | Người dùng: " + userName, SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setOpaque(true);
        header.setBackground(new Color(52, 152, 219));
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(header, BorderLayout.NORTH);

        // ---------- CHAT PANEL (BONG BÓNG) ----------
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(Color.WHITE);

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        // ---------- INPUT AREA ----------
        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        sendButton = createGradientButton("Gửi");

        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // ---------- SỰ KIỆN ----------
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());

        try {
            group = InetAddress.getByName(multicastIP);
            socket = new MulticastSocket(PORT);
            socket.joinGroup(group);

            // Luồng nhận tin
            Thread listener = new Thread(() -> {
                byte[] buf = new byte[2048];
                while (true) {
                    try {
                        DatagramPacket packet = new DatagramPacket(buf, buf.length);
                        socket.receive(packet);

                        String msg = new String(packet.getData(), 0, packet.getLength());
                        addMessage(msg);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        break;
                    }
                }
            });
            listener.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------- HIỂN THỊ BONG BÓNG ----------
    private void addMessage(String msg) {
        SwingUtilities.invokeLater(() -> {
            // Chỉ lấy phần nội dung sau dấu ":" 
            String content = msg.contains(":") ? msg.substring(msg.indexOf(":") + 1).trim() : msg;

            boolean isMine = msg.contains("[" + roomName + "][" + userName + "]");

            // Label tin nhắn
            JLabel msgLabel = new JLabel("<html><body style='width: 200px;'>" + content + "</body></html>");
            msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            msgLabel.setOpaque(true);
            msgLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12)); // padding trong

            // Panel chứa bong bóng
            JPanel msgBubble = new JPanel(new BorderLayout());
            msgBubble.setOpaque(false);

            if (isMine) {
                msgLabel.setBackground(new Color(0, 132, 255)); // xanh Messenger
                msgLabel.setForeground(Color.WHITE);
                msgBubble.add(msgLabel, BorderLayout.EAST);
            } else {
                msgLabel.setBackground(new Color(240, 240, 240)); // xám nhạt
                msgLabel.setForeground(Color.BLACK);
                msgBubble.add(msgLabel, BorderLayout.WEST);
            }

            // 🔹 Bo tròn mà không viền
            msgLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

            // Dùng RoundedPanel thay JLabel nếu muốn bo góc mềm mại
            msgLabel.setUI(new javax.swing.plaf.basic.BasicLabelUI() {
                @Override
                public void paint(Graphics g, JComponent c) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(c.getBackground());
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20); // bo góc 20px
                    super.paint(g, c);
                    g2.dispose();
                }
            });

            chatPanel.add(msgBubble);
            chatPanel.revalidate();
            scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum());
        });
    }

    // ---------- GỬI TIN ----------
    private void sendMessage() {
        try {
            String text = inputField.getText().trim();
            if (text.isEmpty()) return;

            String fullMsg = "[" + roomName + "][" + userName + "]: " + text;
            byte[] buf = fullMsg.getBytes();
            DatagramPacket packet = new DatagramPacket(buf, buf.length, group, PORT);
            socket.send(packet);

            inputField.setText("");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------- FORM LOGIN / REGISTER ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> showLoginForm());
    }

    private static void showLoginForm() {
        JFrame frame = new JFrame("UDP Chat - Đăng nhập");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // Background gradient
        JPanel bg = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0,
                        new Color(155, 89, 182),
                        getWidth(), getHeight(),
                        new Color(52, 152, 219));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bg.setLayout(new GridBagLayout());

        // Card trắng bo tròn
        JPanel card = new JPanel();
        card.setLayout(new GridLayout(0, 1, 10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        card.setPreferredSize(new Dimension(300, 250));

        JLabel title = new JLabel("Đăng nhập", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JTextField usernameField = new JTextField();
        usernameField.setBorder(BorderFactory.createTitledBorder("Username"));

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));

        JButton loginBtn = createGradientButton("Đăng nhập");

        JLabel switchLabel = new JLabel("Chưa có tài khoản? Đăng ký tại đây", SwingConstants.CENTER);
        switchLabel.setForeground(new Color(52, 152, 219));
        switchLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        switchLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                frame.dispose();
                showRegisterForm();
            }
        });

        card.add(title);
        card.add(usernameField);
        card.add(passwordField);
        card.add(loginBtn);
        card.add(switchLabel);

        bg.add(card);
        frame.add(bg);
        frame.setVisible(true);

        // Sự kiện đăng nhập
        loginBtn.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());

            if ((user.equals("admin") && pass.equals("123")) || (user.equals("user") && pass.equals("123"))) {
                frame.dispose();
                showRoomSelection(user);
            } else {
                JOptionPane.showMessageDialog(frame, "Sai username hoặc password!");
            }
        });
    }

    private static void showRegisterForm() {
        JFrame frame = new JFrame("UDP Chat - Đăng ký");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel bg = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0,
                        new Color(155, 89, 182),
                        getWidth(), getHeight(),
                        new Color(52, 152, 219));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        bg.setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setLayout(new GridLayout(0, 1, 10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        card.setPreferredSize(new Dimension(300, 280));

        JLabel title = new JLabel("Đăng ký", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JTextField usernameField = new JTextField();
        usernameField.setBorder(BorderFactory.createTitledBorder("Username"));

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));

        JPasswordField confirmField = new JPasswordField();
        confirmField.setBorder(BorderFactory.createTitledBorder("Xác nhận Password"));

        JButton registerBtn = createGradientButton("Đăng ký");

        JLabel switchLabel = new JLabel("Đã có tài khoản? Đăng nhập tại đây", SwingConstants.CENTER);
        switchLabel.setForeground(new Color(52, 152, 219));
        switchLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        switchLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                frame.dispose();
                showLoginForm();
            }
        });

        card.add(title);
        card.add(usernameField);
        card.add(passwordField);
        card.add(confirmField);
        card.add(registerBtn);
        card.add(switchLabel);

        bg.add(card);
        frame.add(bg);
        frame.setVisible(true);

        // Sự kiện đăng ký
        registerBtn.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());
            String confirm = new String(confirmField.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Không được bỏ trống!");
            } else if (!pass.equals(confirm)) {
                JOptionPane.showMessageDialog(frame, "Mật khẩu không khớp!");
            } else {
                JOptionPane.showMessageDialog(frame, "Đăng ký thành công!");
                frame.dispose();
                showLoginForm();
            }
        });
    }

    private static void showRoomSelection(String user) {
        String[] rooms = {"general", "music", "game", "study"};
        String room = (String) JOptionPane.showInputDialog(
                null,
                "Chọn phòng:",
                "Chọn Room",
                JOptionPane.QUESTION_MESSAGE,
                null,
                rooms,
                rooms[0]
        );

        String ip = "239.1.1.1";
        if ("music".equals(room)) ip = "239.1.1.2";
        else if ("game".equals(room)) ip = "239.1.1.3";
        else if ("study".equals(room)) ip = "239.1.1.4";

        Client client = new Client(user, room, ip);
        client.setVisible(true);
    }

    private static JButton createGradientButton(String text) {
        JButton button = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0,
                        new Color(142, 68, 173),
                        getWidth(), getHeight(),
                        new Color(52, 152, 219));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return button;
    }
}
