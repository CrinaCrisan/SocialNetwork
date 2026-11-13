package repository.file;

import domain.Friendship;
import domain.User;
import repository.RepositoryException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * Static conversions between a line of a text file and a domain entity.
 * They are passed as method references to {@link FileRepository}.
 * <ul>
 *   <li>user line: {@code id;firstName;lastName}</li>
 *   <li>friendship line: {@code idUser1;idUser2;date} (date in ISO format)</li>
 * </ul>
 */
public class LineConverters {
    private LineConverters(){}


    /**
     * Converts a line into a user.
     *
     * @param line a line of the users file
     * @return the user described by the line
     * @throws RepositoryException   if the line has a wrong number of fields
     * @throws NumberFormatException if the id is not a number
     */
    public static User userFromLine(String line){
        //-1 keeps the empty fields from the end: "1;Ana;" -> 3 parts
        String [] parts = line.split(";", -1);
        if(parts.length!= 3){
            throw new RepositoryException("Expected 3 fields but found "+parts.length);
        }
        User user = new User(parts[1].trim(), parts[2].trim());
        user.setId(Long.parseLong(parts[0].trim()));
        return user;
    }


    /**
     * Converts a user into a line.
     *
     * @param user the user to convert
     * @return the line {@code id;firstName;lastName}
     */
    public static String userToLine(User user){
        return user.getId() + ";" + user.getFirstName() + ";"+ user.getLastName();
    }

    /**
     * Converts a line into a friendship.
     *
     * @param line a line of the friendships file
     * @return the friendship described by the line
     * @throws RepositoryException    if the line has a wrong number of fields
     * @throws NumberFormatException  if an id is not a number
     * @throws DateTimeParseException if the date has a wrong format
     */
    public static Friendship friendshipFromLine(String line){
        String [] parts = line.split(";", -1);
        if(parts.length!= 3){
            throw new RepositoryException("Expected 3 fields but found "+parts.length);
        }
        return new Friendship(Long.parseLong(parts[0].trim()),
            Long.parseLong(parts[1].trim()), LocalDateTime.parse(parts[2].trim()));
    }


    /**
     * Converts a friendship into a line.
     *
     * @param friendship the friendship to convert
     * @return the line {@code idUser1;idUser2;date}
     */
    public static String friendshipToLine(Friendship friendship){
        return friendship.getIdUser1() + ";" + friendship.getIdUser2() + ";"+ friendship.getDate();
    }

}
