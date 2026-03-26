import java.io.*;
import java.util.List;

public class UserManager {
    private static final String CLIENT_FILE = "clients.txt";
    private static final String FREELANCER_FILE = "freelancers.txt";
    private static final String DELIMITER = "|";

    public Client signupClient(String username, String password, String name) {
        String id = "client" + System.currentTimeMillis();
        Client client = new Client(id, username, password, name);
        saveUserToFile(client, CLIENT_FILE);
        return client;
    }

    public Freelancer signupFreelancer(String username, String password, String name, String skills) {
        String id = "freelancer" + System.currentTimeMillis();
        Freelancer freelancer = new Freelancer(id, username, password, name, skills);
        freelancer.saveFreelancerData();
        return freelancer;
    }

    private void saveUserToFile(User user, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            writer.write(user.getId() + DELIMITER + user.getUsername() + DELIMITER + user.getPassword() + DELIMITER
                    + user.getName());
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public User login(String username, String password) {
        User user = loadUserFromFile(username, password, CLIENT_FILE);
        if (user == null) {
            user = loadUserFromFile(username, password, FREELANCER_FILE);
        }
        return user;
    }

    public List<User> getAllUsers() {
        List<User> allUsers = new java.util.ArrayList<>();
        allUsers.addAll(loadAllUsersFromFile(CLIENT_FILE));
        allUsers.addAll(loadAllUsersFromFile(FREELANCER_FILE));
        return allUsers;
    }

    private List<User> loadAllUsersFromFile(String fileName) {
        List<User> userList = new java.util.ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] userInfo = line.split("\\" + DELIMITER);
                if (fileName.equals(CLIENT_FILE) && userInfo.length >= 4) {
                    userList.add(new Client(userInfo[0], userInfo[1], userInfo[2], userInfo[3]));
                } else if (fileName.equals(FREELANCER_FILE) && userInfo.length >= 4) {
                    String skills = (userInfo.length >= 5) ? userInfo[4] : "";
                    userList.add(new Freelancer(userInfo[0], userInfo[1], userInfo[2], userInfo[3], skills));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return userList;
    }

    private User loadUserFromFile(String username, String password, String fileName) {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] userInfo = line.split("\\" + DELIMITER);
                if (userInfo.length >= 4 && userInfo[1].equals(username) && userInfo[2].equals(password)) {
                    if (fileName.equals(CLIENT_FILE)) {
                        return new Client(userInfo[0], userInfo[1], userInfo[2], userInfo[3]);
                    } else if (fileName.equals(FREELANCER_FILE)) {
                        String skills = (userInfo.length >= 5) ? userInfo[4] : "";
                        return new Freelancer(userInfo[0], userInfo[1], userInfo[2], userInfo[3], skills);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}


