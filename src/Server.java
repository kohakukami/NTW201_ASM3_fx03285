import java.io.*;
import java.util.*;
import java.net.Socket;
import java.net.ServerSocket;
public class Server {
	
	private final static String CREDENTIAL_FILE = "account.txt";

	public static void main(String[] args) throws Exception {
		Map<String, String> users = loadUsersFromFile(CREDENTIAL_FILE);
		int PORT = 5555;
		
		ServerSocket serverSocket = new ServerSocket(PORT);
		System.out.println("Server listening one port " + PORT + "...");
		
		while(true) {
			//wait for connection from client
			Socket connectionSocket = serverSocket.accept();
			//input stream, connected to the connection socket
			BufferedReader in = new BufferedReader(new InputStreamReader(connectionSocket.getInputStream()));
			//output stream, connected to the client socket
			PrintWriter out = new PrintWriter(connectionSocket.getOutputStream(), true);
			String clientMessage = null;
			String response = null;
			String currentUsername = null;
			boolean loggedIn = false;
			
			while((clientMessage = in.readLine()) != null) {
				System.out.println("Received from client: " + clientMessage);
                String[] parts = clientMessage.split(" ", 2); // Split into command and parameter
                String command = parts[0].toUpperCase();
                String parameter = parts.length > 1 ? parts[1] : null; //if the length of the parameter is 0 then it's null (not parameter)

                switch (command) {
                    case "USER":
                        // Use the 'users' map loaded from the file
                        if (parameter != null && users.containsKey(parameter)) {
                            currentUsername = parameter; // Store username for PASS check
                            loggedIn = false; // Reset login status if USER is sent again
                            response = "+OK Password Require";
                        } else {
                            currentUsername = null;
                            loggedIn = false;
                            response = "-ERR Not found user";
                        }
                        break;

                    case "PASS":
                        if (currentUsername == null) {
                            response = "-ERR USER command required first";
                        // Use the 'users' map loaded from the file
                        } else if (parameter != null && users.containsKey(currentUsername) && users.get(currentUsername).equals(parameter)) {
                            loggedIn = true;
                            response = "+OK Login successful";
                        } else {
                            // Don't reset currentUsername here, allow multiple password attempts
                            loggedIn = false;
                            response = "-ERR Password incorrect";
                        }
                        break;

                    case "ECHO":
                        if (loggedIn) {
                            response = (parameter != null ? "+OK " + parameter : "");
                        } else {
                            response = "-ERR Require login";
                        }
                        break;

                    case "LOGOUT":
                        if (loggedIn) {
                            response = "+OK Logout successful.";
                        } else {
                            response = "-ERR Require login";
                        }
                        break;

                    default:
                        response = "-ERR Unknown command";
                        break;
                }

                out.println(response); // Send the response back to the client
                System.out.println("Sent to client: " + response);

                 // If login failed or user not found, reset state for next command attempt
                if (response.startsWith("-ERR") && (command.equals("USER") || command.equals("PASS"))) {
                   currentUsername = null;
                   loggedIn = false;
                }
			}
			
			System.out.println("No client connected, shutting down");
			in.close();
			out.close();
			connectionSocket.close();
			serverSocket.close();
			return;
		}
		
	}
	
	private static Map<String, String> loadUsersFromFile(String filename) {
        Map<String, String> loadedUsers = new HashMap<>();
        System.out.println("Loading users from " + filename + "...");
        BufferedReader reader = null; // Declare reader outside try to access in finally
        try {
	        reader = new BufferedReader(new FileReader(filename));
	        String line;
	        while ((line = reader.readLine()) != null) {
	        	line = line.trim(); // Remove leading/trailing whitespace
	            if (!line.isEmpty()) { // Ignore empty lines
	            	String[] parts = line.split(" ", 2); // Split by the first whitespace
	            	if (parts.length == 2) {
	            		String username = parts[0].trim();
	                    String password = parts[1].trim();
	                    if (!username.isEmpty() && !password.isEmpty()) {
	                    	loadedUsers.put(username, password);
	                        System.out.println("Loaded user: " + username);
	                    }
	            	}
	            }
	        }
        } catch (Exception e) {
			e.printStackTrace();
		}

        if (loadedUsers.isEmpty()) {
            System.out.println("Warning: No users loaded.");
        } else {
             System.out.println("Successfully loaded " + loadedUsers.size() + " users.");
        }
        return loadedUsers;
    }

}
