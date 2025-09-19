package UDP;

import java.net.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Server {
    private static final int PORT = 5000;

    // Danh sách các room (mỗi room = 1 multicast group)
    private static final String[] ROOMS = {
            "239.1.1.1", // general
            "239.1.1.2", // music
            "239.1.1.3", // game
            "239.1.1.4"  // study
    };

    @SuppressWarnings("deprecation")
	public static void main(String[] args) {
        try {
            @SuppressWarnings("resource")
			MulticastSocket socket = new MulticastSocket(PORT);
            InetAddress[] groups = new InetAddress[ROOMS.length];

            // Join tất cả room
            for (int i = 0; i < ROOMS.length; i++) {
                groups[i] = InetAddress.getByName(ROOMS[i]);
                socket.joinGroup(groups[i]);
                System.out.println("✅ Join room: " + ROOMS[i]);
            }

            System.out.println("📡 Server đang chạy, quản lý " + ROOMS.length + " room...");

            byte[] buf = new byte[2048];

            while (true) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);

                String msg = new String(packet.getData(), 0, packet.getLength());
                String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
                System.out.println("[" + time + "] " + msg);

                // Forward tới tất cả room
                for (InetAddress group : groups) {
                    DatagramPacket forward = new DatagramPacket(
                            msg.getBytes(),
                            msg.length(),
                            group,
                            PORT
                    );
                    socket.send(forward);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
