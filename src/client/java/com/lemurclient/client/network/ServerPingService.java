
package com.lemurclient.client.network;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public final class ServerPingService {

    private static final int PROTOCOL_VERSION = 774;
    private static final int UPDATE_INTERVAL = 2000;

    private static volatile int ping = -1;
    private static volatile Thread worker;
    private static volatile String lastError = "";

    private ServerPingService() {
    }

    public static int getPing() {
        return ping;
    }

    public static synchronized void start(String address) {
        stop();
        lastError = "";

        if (address == null || address.isBlank()) {
            return;
        }

        Thread thread = new Thread(() -> {
            while (worker == Thread.currentThread()) {
                ping = measure(address);

                try {
                    Thread.sleep(UPDATE_INTERVAL);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "LemurClient-ServerPing");

        thread.setDaemon(true);
        worker = thread;
        thread.start();
    }

    public static synchronized void stop() {
        Thread oldWorker = worker;
        worker = null;
        ping = -1;
        lastError = "";

        if (oldWorker != null) {
            oldWorker.interrupt();
        }
    }

    private static int measure(String address) {
        String stage = "Parsing server address";

        try {
            ServerAddress server = ServerAddress.parse(address);

            try (Socket socket = new Socket()) {
                stage = "Connecting to " + server.host + ":" + server.port;

                socket.connect(
                        new InetSocketAddress(server.host, server.port),
                        3000
                );

                socket.setSoTimeout(3000);

                DataInputStream input =
                        new DataInputStream(socket.getInputStream());

                DataOutputStream output =
                        new DataOutputStream(socket.getOutputStream());

                stage = "Sending handshake";

                writePacket(output, 0, packet -> {
                    writeVarInt(packet, PROTOCOL_VERSION);
                    writeString(packet, server.host);
                    packet.writeShort(server.port);
                    writeVarInt(packet, 1);
                });

                stage = "Sending status request";

                writePacket(output, 0, packet -> {
                });

                stage = "Waiting for status response";

                Packet status = readPacket(input);

                if (status.id != 0) {
                    throw new IOException(
                            "Unexpected status packet ID: " + status.id
                    );
                }

                stage = "Sending ping request";

                long payload = System.nanoTime();
                long started = System.nanoTime();

                writePacket(output, 1, packet -> {
                    packet.writeLong(payload);
                });

                stage = "Waiting for pong response";

                Packet pong = readPacket(input);

                if (pong.id != 1) {
                    throw new IOException(
                            "Unexpected pong packet ID: " + pong.id
                    );
                }

                if (pong.data.readLong() != payload) {
                    throw new IOException("Ping payload did not match");
                }

                lastError = "";

                return (int) (
                        (System.nanoTime() - started) / 1_000_000L
                );
            }

        } catch (Exception exception) {
            String message = stage + ": "
                    + exception.getClass().getSimpleName()
                    + " - " + exception.getMessage();

            if (!message.equals(lastError)) {
                lastError = message;
                System.out.println(
                        "[LemurClient Ping Debug] " + message
                );
            }

            return -1;
        }
    }

    private static Packet readPacket(DataInputStream input)
            throws IOException {

        int length = readVarInt(input);

        if (length < 1 || length > 2_097_152) {
            throw new IOException("Invalid packet length: " + length);
        }

        byte[] bytes = new byte[length];
        input.readFully(bytes);

        DataInputStream packet = new DataInputStream(
                new ByteArrayInputStream(bytes)
        );

        return new Packet(readVarInt(packet), packet);
    }

    private static void writePacket(
            DataOutputStream output,
            int id,
            PacketWriter writer
    ) throws IOException {

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream packet = new DataOutputStream(bytes);

        writeVarInt(packet, id);
        writer.write(packet);

        byte[] data = bytes.toByteArray();

        writeVarInt(output, data.length);
        output.write(data);
        output.flush();
    }

    private static void writeVarInt(
            DataOutputStream output,
            int value
    ) throws IOException {

        while ((value & 0xFFFFFF80) != 0) {
            output.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }

        output.writeByte(value);
    }

    private static int readVarInt(DataInputStream input)
            throws IOException {

        int result = 0;
        int position = 0;
        int current;

        do {
            current = input.readUnsignedByte();
            result |= (current & 0x7F) << position;
            position += 7;

            if (position >= 35) {
                throw new IOException("VarInt too large");
            }
        } while ((current & 0x80) != 0);

        return result;
    }

    private static void writeString(
            DataOutputStream output,
            String value
    ) throws IOException {

        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);

        writeVarInt(output, bytes.length);
        output.write(bytes);
    }

    private interface PacketWriter {
        void write(DataOutputStream output) throws IOException;
    }

    private static final class Packet {
        private final int id;
        private final DataInputStream data;

        private Packet(int id, DataInputStream data) {
            this.id = id;
            this.data = data;
        }
    }

    private static final class ServerAddress {
        private final String host;
        private final int port;

        private ServerAddress(String host, int port) {
            this.host = host;
            this.port = port;
        }

        private static ServerAddress parse(String address) {
            String host = address;
            int port = 25565;

            if (address.startsWith("[")) {
                int closing = address.indexOf(']');

                if (closing < 0) {
                    throw new IllegalArgumentException(
                            "Invalid IPv6 address"
                    );
                }

                host = address.substring(1, closing);

                if (closing + 1 < address.length()) {
                    if (address.charAt(closing + 1) != ':') {
                        throw new IllegalArgumentException(
                                "Invalid IPv6 port"
                        );
                    }

                    port = Integer.parseInt(
                            address.substring(closing + 2)
                    );
                }
            } else {
                int separator = address.lastIndexOf(':');

                if (separator >= 0
                        && address.indexOf(':') == separator) {
                    host = address.substring(0, separator);
                    port = Integer.parseInt(
                            address.substring(separator + 1)
                    );
                }
            }

            if (host.isBlank() || port < 1 || port > 65535) {
                throw new IllegalArgumentException(
                        "Invalid server address"
                );
            }

            return new ServerAddress(host, port);
        }
    }
}
