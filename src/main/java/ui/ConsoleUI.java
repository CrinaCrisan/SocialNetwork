package ui;

import domain.Friendship;
import domain.User;
import domain.UserCriteria;
import domain.validators.ValidationException;
import repository.RepositoryException;
import service.NetworkService;
import service.ServiceException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Predicate;

/**
 * Console user interface for the social network.
 */
public class ConsoleUI {
    private final NetworkService service;
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Creates the interface.
     *
     * @param service the service used to run the operations
     */
    public ConsoleUI(NetworkService service) {
        this.service = service;
    }

    /**
     * Runs the main loop: shows the menu, reads an option and executes it,
     * until the user chooses exit. Errors are caught and printed.
     */
    public void run(){
        while(true){
            printMenu();
            String option = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
            try{
                switch (option){
                    case "0" :  {return;}
                    case "1" : addUser(); break;
                    case "2" : deleteUser(); break;
                    case "3" : addFriendship(); break;
                    case "4" : removeFriendship(); break;
                    case "5" : printUsers(); break;
                    case "6" : printFriendships(); break;
                    case "7" : {
                        System.out.println("Communities: " + service.numberOfCommunities());
                        break;
                    }
                    case "8" : printMostSociableCommunity();  break;
                    case "9" : printFriends(); break;
                    case "10" : searchUsersWithFriends(); break;
                    case "11" : searchByLastNameOrFewFriends(); break;
                    case "12": updateUser(); break;
                    case "13": updateFriendship(); break;
                    default : System.out.println("Invalid option");
                }
            }catch (ValidationException e){
                System.out.println("Invalid data: " + e.getMessage());
            }catch (ServiceException e){
                System.out.println("Error: " + e.getMessage());
            }catch (RepositoryException e){
                System.out.println("Error repo: " + e.getMessage());
            }catch(NumberFormatException e){
                System.out.println("Write a number");
            }

        }
    }

    /** Prints the menu options. */
    public void printMenu(){
        System.out.println("1. Add user");
        System.out.println("2. Remove user");
        System.out.println("3. Add friendship");
        System.out.println("4. Remove friendship");
        System.out.println("5. Print users");
        System.out.println("6. Print friendships");
        System.out.println("7. Number of communities");
        System.out.println("8. The most sociable community");
        System.out.println("9. Friends of a user");
        System.out.println("10. Search users with friends by first name prefix");
        System.out.println("11. Search users by last name or with less than N friends");
        System.out.println("12. Update user");
        System.out.println("13. Update friendship");
        System.out.println("0. Exit");
        System.out.print("Option: ");
    }

    /** Reads a first and last name and adds a new user. */
    public void addUser(){
        System.out.print("First Name: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Last Name: ");
        String lastName = scanner.nextLine().trim();
        User u = service.addUser(firstName, lastName);
        System.out.println("Added: " + u);
    }


    /** Reads an id and removes the user with that id. */
    public void deleteUser(){
        Long id = readNumber("Id: ");
        User u = service.removeUser(id);
        System.out.println("Removed: " + u);
    }

    /** Reads two ids and creates a friendship between them. */
    public void addFriendship(){
        Long id1 = readNumber("Id1: ");
        Long id2 = readNumber("Id2: ");
        service.addFriendship(id1, id2);
        System.out.println("They are friends now");
    }

    /** Reads two ids and removes the friendship between them. */
    public void removeFriendship(){
        Long id1 = readNumber("Id1: ");
        Long id2 = readNumber("Id2: ");
        service.removeFriendship(id1, id2);
        System.out.println("They aren't friends now");
    }


    /** Prints all users. */
    public void printUsers(){
        System.out.println("Users:");
        service.getUsers().forEach(u ->
                System.out.println("(id: " +u.getId() + ") " + u.getFirstName() + " " + u.getLastName()));
    }

    /** Prints all friendships. */
    public void printFriendships(){
        System.out.println("Friendships:");
        service.getFriendships().forEach(System.out::println);
    }

    /** Prints the users of the most sociable community. */
    public void printMostSociableCommunity(){
        System.out.println("Most sociable Community: ");
        service.mostSociableCommunity().forEach(System.out::println);
    }

    /**
     * Prints a message and reads a number from the console.
     *
     * @param message the text shown to the user
     * @return the number that was read
     * @throws NumberFormatException if the input is not a number
     */
    private Long readNumber(String message){
        System.out.print(message);
        return Long.parseLong(scanner.nextLine().trim());
    }

    /** Reads an id and prints the friends of that user. */
    private void printFriends() {
        Long id = readNumber("Id: ");
        System.out.println("Friends:");
        service.getFriends(id).forEach(System.out::println);
    }


    /**
     * Reads a prefix and prints the users whose first name starts with it
     * and who have at least one friend. Two criteria are combined with
     * {@code and} and {@link Predicate#not(Predicate)}.
     */
    private void searchUsersWithFriends() {
        System.out.print("Prefix: ");
        String prefix = scanner.nextLine().trim();
        List<Friendship> friendships = service.getFriendships();
        Predicate<User> criteria = UserCriteria.firstNameBeginsWith(prefix)
                .and(Predicate.not(UserCriteria.withoutFriends(friendships)));
        System.out.println("Users found: ");
        service.findUsers(criteria).forEach(System.out::println);
    }

    /**
     * Reads a last name and a number N and prints the users that have that
     * last name or less than N friends. Two criteria are combined with
     * {@code or} and {@code negate}.
     *
     * @throws NumberFormatException if N is not a number
     */
    private void searchByLastNameOrFewFriends() {
        System.out.print("Last name: ");
        String lastName = scanner.nextLine().trim();
        int number = readNumber("N: ").intValue();
        List<Friendship> friendships = service.getFriendships();
        Predicate<User> criteria = UserCriteria.hasLastName(lastName)
                .or(UserCriteria.hasAtLeastFriends(friendships, number).negate());
        System.out.println("Users found: ");
        service.findUsers(criteria).forEach(System.out::println);
    }

    /** Reads an id and the new names, then updates the user with that id. */
    public void updateUser(){
        Long id = readNumber("Id: ");
        System.out.print("New first name: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("New last name: ");
        String lastName = scanner.nextLine().trim();
        User u = service.updateUser(id, firstName, lastName);
        System.out.println("Updated: "+u);
    }


    public void updateFriendship(){
        Long id1 = readNumber("Id1: ");
        Long id2 = readNumber("Id2: ");
        System.out.print("New date (yyyy-MM-ddTHH:mm:ss): ");
        LocalDateTime date = LocalDateTime.parse(scanner.nextLine().trim());
        Friendship f = service.updateFriendship(id1, id2, date);
        System.out.println("Updated: "+f);
    }
}
