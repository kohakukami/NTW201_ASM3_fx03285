 import java.io.*;
import java.net.Socket;
public class Client {

	private static final String SERVER_ADDRESS = "localhost"; 
    private static final int SERVER_PORT = 5555;             

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true); // true for auto-flush
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in)))
        {
            String serverResponse;
            boolean loggedIn = false;

            // Login Process
            // Loop the entire login sequence until successful
            while (!loggedIn) {
                // Ask for username
                System.out.print("Username: ");
                String usernameAttempt = consoleReader.readLine();
                //send user name to server
                writer.println("USER " + usernameAttempt);

                // Read server response for USER
                serverResponse = reader.readLine();
                if (serverResponse.startsWith("-ERR Not found user")) {
                	System.out.println("Not found user");
                }
                
                // Check if username was accepted (+OK Password Require)
                if (serverResponse.startsWith("+OK Password Require")) {
                    // ask for password
                    System.out.print("Password: ");
                    String passwordAttempt = consoleReader.readLine();
                    writer.println("PASS " + passwordAttempt);

                    // Read server response for PASS
                    serverResponse = reader.readLine();
                    
                    // Check if password was correct (+OK Login successful)
                    if (serverResponse.startsWith("+OK Login successful")) {
                        loggedIn = true; // Login successful, exit the login loop
                        System.out.println("Login successful");
                    } else if (serverResponse.startsWith("-ERR Password incorrect")) {
                        System.out.println("Password incorrect");
                    }
                }
            }


            // Send to server loop
            if (loggedIn) {
                String messageToSend;
                while (true) {
                    System.out.print("Send to server(Enter \"exit\" to halt program): ");
                    messageToSend = consoleReader.readLine();

                    if (messageToSend.trim().equalsIgnoreCase("exit")) {
                        writer.println("LOGOUT");
                        serverResponse = reader.readLine();
                        if(serverResponse.startsWith("+OK Logout successful")) {
                        	System.out.print("Logout successfully. ClientStopped!");
                        } else {
                        	loggedIn = false;
                        }
                        break; // Exit the message loop
                    }

                    // Send ECHO command
                    writer.println("ECHO " + messageToSend);

                    // Read response from server
                    serverResponse = reader.readLine();
                    String[] parts = serverResponse.split(" ", 2);
                    String echo = parts[1];
                    System.out.println("Reply from server: " + echo);
                }
            }
        } catch (Exception e) {
        	e.printStackTrace();
        }
    }

}
