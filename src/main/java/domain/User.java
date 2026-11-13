package domain;

/**
 * A user of the social network, identified by a {@code Long} id.
 */
public class User extends Entity<Long>{
    private String firstName;
    private String lastName;


    /**
     * Creates a user. The id is assigned later by the service.
     *
     * @param firstName the first name of the user
     * @param lastName  the last name of the user
     */
    public User(String firstName, String lastName){
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Returns the first name.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the last name.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }


    /**
     * Sets the first name.
     *
     * @param firstName the new first name
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Sets the last name.
     *
     * @param lastName the new last name
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }


    /**
     * Returns a readable representation of the user.
     *
     * @return the string representation
     */
    @Override
    public String toString(){
        return "First name: " + firstName + " | Last name: " + lastName;
    }
}
